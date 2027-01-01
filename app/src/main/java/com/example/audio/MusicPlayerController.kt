package com.example.audio

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioAttributes
import android.media.AudioDeviceCallback
import android.media.AudioDeviceInfo
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.PlaybackParams
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import androidx.core.content.FileProvider
import com.example.data.model.AudioEffectsState
import com.example.data.model.AudioOutputRoute
import com.example.data.model.Song
import com.example.data.model.SpeedPitchState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File

data class OutputDeviceDetails(
    val route: AudioOutputRoute = AudioOutputRoute.SPEAKER,
    val deviceName: String = "Speaker",
    val maxSampleRateHz: Int = 48000
)

data class PlayerState(
    val queue: List<Song> = emptyList(),
    val currentIndex: Int = -1,
    val isPlaying: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val shuffleEnabled: Boolean = false,
    val sleepTimerRemainingSec: Int? = null,
    val activeSpeed: Float = 1.0f,
    val activePitch: Float = 1.0f,
    val instrumentalEnabled: Boolean = true,
    val vocalsEnabled: Boolean = true,
    val isolationMode: VocalIsolationMode = VocalIsolationMode.FULL_MIX,
    val usingStudioStems: Boolean = false,
    val outputDetails: OutputDeviceDetails = OutputDeviceDetails(),
    val dspEngineLabel: String = "32-bit Hi-Fi DSP"
) {
    val currentSong: Song?
        get() = queue.getOrNull(currentIndex)
    val audioOutputLabel: String
        get() = outputDetails.route.displayName
}

class MusicPlayerController(
    private val context: Context,
    private val effectsEngine: AudioEffectsEngine
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val mainHandler = Handler(Looper.getMainLooper())
    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private val pcmPlayer = VocalIsolatorAudioPlayer(context)
    private var usingPcmEngine = true
    private var mediaPlayer: MediaPlayer? = null
    private var currentPreparedSong: Song? = null
    private var progressJob: Job? = null
    private var sleepTimerJob: Job? = null
    private var audioFocusRequest: AudioFocusRequest? = null
    private var duckedByFocus = false
    private var resumeAfterFocusLoss = false

    private var latestEffectsState = AudioEffectsState()
    private var latestSpeedPitchState = SpeedPitchState()
    private var isolationMode: VocalIsolationMode = VocalIsolationMode.FULL_MIX

    private val _state = MutableStateFlow(PlayerState(outputDetails = detectOutputDevice()))
    val state: StateFlow<PlayerState> = _state.asStateFlow()

    // Live zero-permission listener for Bluetooth, Wired Headset, and USB DAC plug/unplug events
    private val audioDeviceCallback = object : AudioDeviceCallback() {
        override fun onAudioDevicesAdded(addedDevices: Array<out AudioDeviceInfo>?) {
            onOutputRouteChanged()
        }

        override fun onAudioDevicesRemoved(removedDevices: Array<out AudioDeviceInfo>?) {
            onOutputRouteChanged()
        }
    }

    private val noisyReceiver = object : BroadcastReceiver() {
        override fun onReceive(ctx: Context?, intent: Intent?) {
            if (intent?.action == AudioManager.ACTION_AUDIO_BECOMING_NOISY) {
                if (_state.value.isPlaying) pause()
            }
            onOutputRouteChanged()
        }
    }

    private val focusListener = AudioManager.OnAudioFocusChangeListener { change ->
        when (change) {
            AudioManager.AUDIOFOCUS_GAIN -> {
                duckedByFocus = false
                applyCurrentVolumeAndBalance()
                if (resumeAfterFocusLoss) {
                    resumeAfterFocusLoss = false
                    togglePlayPause()
                }
            }
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK -> {
                duckedByFocus = true
                applyCurrentVolumeAndBalance()
            }
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT -> {
                resumeAfterFocusLoss = _state.value.isPlaying
                if (_state.value.isPlaying) pause()
            }
            AudioManager.AUDIOFOCUS_LOSS -> {
                resumeAfterFocusLoss = false
                if (_state.value.isPlaying) pause()
            }
        }
    }

    init {
        runCatching {
            audioManager.registerAudioDeviceCallback(audioDeviceCallback, mainHandler)
        }
        runCatching {
            val filter = IntentFilter().apply {
                addAction(AudioManager.ACTION_AUDIO_BECOMING_NOISY)
                addAction(Intent.ACTION_HEADSET_PLUG)
            }
            context.registerReceiver(noisyReceiver, filter)
        }
    }

    private fun onOutputRouteChanged() {
        val details = detectOutputDevice()
        _state.update { it.copy(outputDetails = details) }
        effectsEngine.applyState(effectiveEffectsState(), details.route)
    }

    private fun detectOutputDevice(): OutputDeviceDetails {
        val devices = runCatching { audioManager.getDevices(AudioManager.GET_DEVICES_OUTPUTS) }.getOrNull()
            ?: return OutputDeviceDetails()

        // Priority: USB DAC > Bluetooth A2DP/LE Audio > Wired Headset/Headphones > Speaker
        val usb = devices.firstOrNull {
            it.type == AudioDeviceInfo.TYPE_USB_DEVICE || it.type == AudioDeviceInfo.TYPE_USB_HEADSET
        }
        val bt = devices.firstOrNull {
            it.type == AudioDeviceInfo.TYPE_BLUETOOTH_A2DP ||
                (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && it.type == AudioDeviceInfo.TYPE_BLE_HEADSET)
        }
        val wired = devices.firstOrNull {
            it.type == AudioDeviceInfo.TYPE_WIRED_HEADPHONES || it.type == AudioDeviceInfo.TYPE_WIRED_HEADSET
        }

        val (route, dev) = when {
            usb != null -> AudioOutputRoute.USB_DAC to usb
            bt != null -> AudioOutputRoute.BLUETOOTH to bt
            wired != null -> AudioOutputRoute.WIRED_HEADSET to wired
            else -> AudioOutputRoute.SPEAKER to devices.firstOrNull { it.type == AudioDeviceInfo.TYPE_BUILTIN_SPEAKER }
        }

        val maxRate = dev?.sampleRates?.maxOrNull()?.takeIf { it > 0 } ?: 48000
        val name = dev?.productName?.toString()?.takeIf { it.isNotBlank() } ?: route.displayName
        return OutputDeviceDetails(route = route, deviceName = name, maxSampleRateHz = maxRate)
    }

    private fun requestAudioFocus(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val attrs = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .build()
            val req = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
                .setAudioAttributes(attrs)
                .setAcceptsDelayedFocusGain(true)
                .setOnAudioFocusChangeListener(focusListener)
                .build()
            audioFocusRequest = req
            audioManager.requestAudioFocus(req) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
        } else {
            @Suppress("DEPRECATION")
            audioManager.requestAudioFocus(
                focusListener,
                AudioManager.STREAM_MUSIC,
                AudioManager.AUDIOFOCUS_GAIN
            ) == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
        }
    }

    fun syncSongs(songs: List<Song>) {
        val current = _state.value
        if (songs.isEmpty()) {
            _state.update { it.copy(queue = emptyList(), currentIndex = -1, isPlaying = false) }
            return
        }
        val activeSongId = current.currentSong?.id
        if (current.queue.isEmpty()) {
            _state.update {
                it.copy(
                    queue = songs,
                    currentIndex = 0,
                    durationMs = songs.first().durationMs,
                    outputDetails = detectOutputDevice()
                )
            }
            prepareSong(songs.first(), autoStart = false)
        } else {
            val refreshedQueue = current.queue.mapNotNull { q -> songs.find { it.id == q.id } }
            val mergedQueue = if (refreshedQueue.isEmpty()) songs else refreshedQueue
            val newIdx = mergedQueue.indexOfFirst { it.id == activeSongId }.coerceAtLeast(0)
            _state.update { it.copy(queue = mergedQueue, currentIndex = newIdx) }
        }
    }

    fun playSong(song: Song, fromQueue: List<Song>? = null) {
        val targetQueue = if (!fromQueue.isNullOrEmpty()) fromQueue else _state.value.queue
        val idx = targetQueue.indexOfFirst { it.id == song.id }.let { if (it >= 0) it else 0 }
        _state.update {
            it.copy(
                queue = targetQueue,
                currentIndex = idx,
                positionMs = 0L,
                durationMs = song.durationMs,
                outputDetails = detectOutputDevice()
            )
        }
        prepareSong(song, autoStart = true)
    }

    private fun resolveSourceForMode(song: Song, mode: VocalIsolationMode): Triple<String, String?, VocalIsolationMode> {
        return when (mode) {
            VocalIsolationMode.VOCALS_ONLY -> {
                val vPath = song.vocalsFilePath?.takeIf { File(it).exists() }
                if (vPath != null) {
                    // Play exact studio-clean vocals stem directly (zero STFT artifacts needed!)
                    Triple(Uri.fromFile(File(vPath)).toString(), vPath, VocalIsolationMode.FULL_MIX)
                } else {
                    Triple(song.uriString, song.filePath, VocalIsolationMode.VOCALS_ONLY)
                }
            }
            VocalIsolationMode.INSTRUMENTAL_ONLY -> {
                val iPath = song.instrumentalFilePath?.takeIf { File(it).exists() }
                if (iPath != null) {
                    // Play exact studio-clean instrumental stem directly (zero vocal bleed!)
                    Triple(Uri.fromFile(File(iPath)).toString(), iPath, VocalIsolationMode.FULL_MIX)
                } else {
                    Triple(song.uriString, song.filePath, VocalIsolationMode.INSTRUMENTAL_ONLY)
                }
            }
            VocalIsolationMode.FULL_MIX -> Triple(song.uriString, song.filePath, VocalIsolationMode.FULL_MIX)
        }
    }

    private fun prepareSong(song: Song, autoStart: Boolean, startAtMs: Long = 0L) {
        if (autoStart) requestAudioFocus()
        currentPreparedSong = song
        val (speed, pitch) = latestSpeedPitchState.effectiveFor(song.id)
        val (targetUri, targetPath, dspMode) = resolveSourceForMode(song, isolationMode)
        val hasStudioStems = song.vocalsFilePath != null && song.instrumentalFilePath != null

        // Primary engine: real-time PCM player supporting stem playback & dual-direction STFT separation
        usingPcmEngine = true
        runCatching { mediaPlayer?.reset() }
        pcmPlayer.setIsolationMode(dspMode)
        pcmPlayer.setPlaybackParams(speed, pitch)
        applyCurrentVolumeAndBalance()
        pcmPlayer.setListener(object : VocalIsolatorAudioPlayer.Listener {
            override fun onPrepared(durationMs: Long, audioSessionId: Int) {
                if (currentPreparedSong?.id != song.id || !usingPcmEngine) return
                val details = detectOutputDevice()
                effectsEngine.attachToSession(audioSessionId, effectiveEffectsState(), details.route)
                applyCurrentVolumeAndBalance()
                val dspLabel = if (effectsEngine.isTrue10BandDspActive) "32-bit Float Hi-Fi" else "Hardware EQ"
                val finalDur = durationMs.takeIf { it > 0L } ?: song.durationMs
                val clampedStart = startAtMs.coerceIn(0L, finalDur)
                _state.update {
                    it.copy(
                        durationMs = finalDur,
                        positionMs = clampedStart,
                        isPlaying = autoStart,
                        activeSpeed = speed,
                        activePitch = pitch,
                        instrumentalEnabled = isolationMode != VocalIsolationMode.VOCALS_ONLY,
                        vocalsEnabled = isolationMode != VocalIsolationMode.INSTRUMENTAL_ONLY,
                        isolationMode = isolationMode,
                        usingStudioStems = hasStudioStems,
                        outputDetails = details,
                        dspEngineLabel = dspLabel
                    )
                }
                if (autoStart) {
                    pcmPlayer.setPlaybackParams(speed, pitch)
                    startProgressTicker()
                    syncNotification(song, true, positionMs = clampedStart, durationMs = finalDur, speed = speed)
                }
            }

            override fun onCompletion() {
                if (currentPreparedSong?.id == song.id && usingPcmEngine) {
                    skipNext(autoPlay = true)
                }
            }

            override fun onError(reason: String) {
                if (currentPreparedSong?.id == song.id && usingPcmEngine) {
                    prepareWithFallbackMediaPlayer(song, autoStart)
                }
            }
        })
        pcmPlayer.prepareAsync(targetUri, targetPath, autoStart, startAtMs = startAtMs)
    }

    private fun prepareWithFallbackMediaPlayer(song: Song, autoStart: Boolean) {
        usingPcmEngine = false
        pcmPlayer.stop()
        runCatching {
            mediaPlayer?.reset()
            if (mediaPlayer == null) {
                mediaPlayer = MediaPlayer().apply {
                    setWakeMode(context, PowerManager.PARTIAL_WAKE_LOCK)
                    setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                }
            }
            val player = mediaPlayer ?: return
            player.setDataSource(context, Uri.parse(song.uriString))
            player.setOnPreparedListener { mp ->
                val details = detectOutputDevice()
                effectsEngine.attachToSession(mp.audioSessionId, latestEffectsState, details.route)
                applyVolumeAndBalance(mp, latestEffectsState)
                val (speed, pitch) = latestSpeedPitchState.effectiveFor(song.id)
                val dspLabel = if (effectsEngine.isTrue10BandDspActive) "32-bit 10-Band DSP" else "Hardware EQ"
                val dur = mp.duration.toLong().takeIf { it > 0 } ?: song.durationMs
                _state.update {
                    it.copy(
                        durationMs = dur,
                        positionMs = 0L,
                        isPlaying = autoStart,
                        activeSpeed = speed,
                        activePitch = pitch,
                        outputDetails = details,
                        dspEngineLabel = dspLabel
                    )
                }
                if (autoStart) {
                    applyPlaybackParams(mp, speed, pitch, shouldPlay = true)
                    mp.start()
                    startProgressTicker()
                    syncNotification(song, true, positionMs = 0L, durationMs = dur, speed = speed)
                }
            }
            player.setOnCompletionListener { skipNext(autoPlay = true) }
            player.setOnErrorListener { _, _, _ ->
                _state.update { it.copy(isPlaying = false) }
                true
            }
            player.prepareAsync()
        }.onFailure {
            _state.update { it.copy(isPlaying = false) }
        }
    }

    fun togglePlayPause() {
        val current = _state.value
        val song = current.currentSong ?: return
        if (current.isPlaying) {
            pause()
            return
        }
        requestAudioFocus()
        if (usingPcmEngine) {
            if (pcmPlayer.durationMs <= 0L) {
                prepareSong(song, autoStart = true)
                return
            }
            val details = detectOutputDevice()
            if (pcmPlayer.audioSessionId != 0) {
                effectsEngine.attachToSession(pcmPlayer.audioSessionId, effectiveEffectsState(), details.route)
            }
            applyCurrentVolumeAndBalance()
            pcmPlayer.setPlaybackParams(current.activeSpeed, current.activePitch)
            pcmPlayer.play()
            _state.update {
                it.copy(
                    isPlaying = true,
                    outputDetails = details,
                    dspEngineLabel = if (effectsEngine.isTrue10BandDspActive) "32-bit 10-Band DSP" else "Hardware EQ"
                )
            }
            startProgressTicker()
            syncNotification(song, true, positionMs = current.positionMs, durationMs = current.durationMs, speed = current.activeSpeed)
        } else {
            val player = mediaPlayer
            if (player == null) {
                prepareSong(song, autoStart = true)
                return
            }
            runCatching {
                val details = detectOutputDevice()
                effectsEngine.attachToSession(player.audioSessionId, latestEffectsState, details.route)
                applyVolumeAndBalance(player, latestEffectsState)
                applyPlaybackParams(player, current.activeSpeed, current.activePitch, shouldPlay = true)
                player.start()
                _state.update {
                    it.copy(
                        isPlaying = true,
                        outputDetails = details,
                        dspEngineLabel = if (effectsEngine.isTrue10BandDspActive) "32-bit 10-Band DSP" else "Hardware EQ"
                    )
                }
                startProgressTicker()
                syncNotification(song, true, positionMs = current.positionMs, durationMs = current.durationMs, speed = current.activeSpeed)
            }.onFailure {
                prepareSong(song, autoStart = true)
            }
        }
    }

    fun pause(updateNotification: Boolean = true) {
        if (usingPcmEngine) {
            pcmPlayer.pause()
        } else {
            runCatching { mediaPlayer?.pause() }
        }
        progressJob?.cancel()
        val pos = if (usingPcmEngine) pcmPlayer.currentPositionMs else _state.value.positionMs
        _state.update { it.copy(isPlaying = false, positionMs = pos) }
        if (updateNotification) {
            _state.value.currentSong?.let { song ->
                syncNotification(song, false, positionMs = pos, durationMs = _state.value.durationMs, speed = _state.value.activeSpeed)
            }
        }
    }

    fun seekTo(positionMs: Long, syncNotification: Boolean = true) {
        val current = _state.value
        val maxDur = current.durationMs.coerceAtLeast(1L)
        val safeMs = positionMs.coerceIn(0L, maxDur)
        if (usingPcmEngine) {
            pcmPlayer.seekTo(safeMs)
        } else {
            runCatching { mediaPlayer?.seekTo(safeMs.toInt()) }
        }
        _state.update { it.copy(positionMs = safeMs) }
        if (syncNotification) {
            current.currentSong?.let { song ->
                syncNotification(song, current.isPlaying, positionMs = safeMs, durationMs = maxDur, speed = current.activeSpeed)
            }
        }
    }

    fun seekBy(deltaMs: Long, syncNotification: Boolean = true) {
        val current = _state.value
        val basePos = if (usingPcmEngine) pcmPlayer.currentPositionMs else current.positionMs
        seekTo(basePos + deltaMs, syncNotification = syncNotification)
    }

    private fun syncNotification(
        song: Song,
        isPlaying: Boolean,
        positionMs: Long,
        durationMs: Long,
        speed: Float
    ) {
        PlaybackService.updateNotification(
            context = context,
            title = song.title,
            artist = song.artist,
            isPlaying = isPlaying,
            album = song.album,
            positionMs = positionMs.coerceAtLeast(0L),
            durationMs = durationMs.coerceAtLeast(song.durationMs),
            speed = speed
        )
    }

    fun skipNext(autoPlay: Boolean = _state.value.isPlaying) {
        val current = _state.value
        if (current.queue.isEmpty()) return
        val nextIndex = if (current.shuffleEnabled && current.queue.size > 1) {
            val candidates = current.queue.indices.filter { it != current.currentIndex }
            candidates.random()
        } else {
            (current.currentIndex + 1) % current.queue.size
        }
        val nextSong = current.queue[nextIndex]
        _state.update { it.copy(currentIndex = nextIndex, positionMs = 0L, durationMs = nextSong.durationMs) }
        prepareSong(nextSong, autoStart = autoPlay)
    }

    fun skipPrevious() {
        val current = _state.value
        if (current.queue.isEmpty()) return
        if (current.positionMs > 3000L) {
            seekTo(0L)
            return
        }
        val prevIndex = if (current.currentIndex - 1 < 0) current.queue.lastIndex else current.currentIndex - 1
        val prevSong = current.queue[prevIndex]
        _state.update { it.copy(currentIndex = prevIndex, positionMs = 0L, durationMs = prevSong.durationMs) }
        prepareSong(prevSong, autoStart = current.isPlaying)
    }

    fun moveQueueItem(fromIndex: Int, toIndex: Int) {
        val current = _state.value
        if (fromIndex !in current.queue.indices || toIndex !in current.queue.indices) return
        val activeId = current.currentSong?.id
        val mutable = current.queue.toMutableList()
        val item = mutable.removeAt(fromIndex)
        mutable.add(toIndex, item)
        val newActiveIdx = mutable.indexOfFirst { it.id == activeId }.coerceAtLeast(0)
        _state.update { it.copy(queue = mutable, currentIndex = newActiveIdx) }
    }

    fun setShuffleEnabled(enabled: Boolean) {
        _state.update { it.copy(shuffleEnabled = enabled) }
    }

    private fun effectiveEffectsState(): AudioEffectsState {
        return if (isolationMode == VocalIsolationMode.VOCALS_ONLY) {
            // Bit-faithful flat unity path when listening to vocals — zero EQ/bass/reverb coloration
            latestEffectsState.copy(
                eqEnabled = false,
                bassBoostEnabled = false,
                virtualizerEnabled = false,
                reverbPreset = com.example.data.model.ReverbPreset.NONE,
                amplifierEnabled = false,
                autoRouteOptimizationEnabled = false
            )
        } else {
            latestEffectsState
        }
    }

    fun setVocalIsolationMode(mode: VocalIsolationMode) {
        val prevMode = isolationMode
        isolationMode = mode
        val current = _state.value
        val activeSong = current.currentSong
        val hasStudioStems = activeSong?.vocalsFilePath != null && activeSong.instrumentalFilePath != null

        _state.update {
            it.copy(
                isolationMode = mode,
                instrumentalEnabled = mode != VocalIsolationMode.VOCALS_ONLY,
                vocalsEnabled = mode != VocalIsolationMode.INSTRUMENTAL_ONLY,
                usingStudioStems = hasStudioStems
            )
        }

        effectsEngine.applyState(effectiveEffectsState(), current.outputDetails.route)

        if (activeSong != null && hasStudioStems && prevMode != mode) {
            // Seamlessly swap to the exact studio-clean stem file at the current playback position
            val resumePos = if (usingPcmEngine) pcmPlayer.currentPositionMs else current.positionMs
            prepareSong(activeSong, autoStart = current.isPlaying, startAtMs = resumePos)
        } else {
            pcmPlayer.setIsolationMode(mode)
        }
    }

    fun setInstrumentalEnabled(enabled: Boolean) {
        // When Instrumental is OFF -> remove instrumental sound (Vocals Only)
        setVocalIsolationMode(if (enabled) VocalIsolationMode.FULL_MIX else VocalIsolationMode.VOCALS_ONLY)
    }

    fun setVocalsEnabled(enabled: Boolean) {
        // When Vocals is OFF -> remove vocals sound (Instrumental Only)
        setVocalIsolationMode(if (enabled) VocalIsolationMode.FULL_MIX else VocalIsolationMode.INSTRUMENTAL_ONLY)
    }

    fun applyEffectsState(effects: AudioEffectsState) {
        latestEffectsState = effects
        effectsEngine.applyState(effectiveEffectsState(), _state.value.outputDetails.route)
        applyCurrentVolumeAndBalance()
    }

    fun applySpeedPitchState(speedPitch: SpeedPitchState) {
        latestSpeedPitchState = speedPitch
        val current = _state.value
        val song = current.currentSong
        val (speed, pitch) = speedPitch.effectiveFor(song?.id)
        _state.update { it.copy(activeSpeed = speed, activePitch = pitch) }
        if (usingPcmEngine) {
            pcmPlayer.setPlaybackParams(speed, pitch)
        } else {
            mediaPlayer?.let { applyPlaybackParams(it, speed, pitch, shouldPlay = current.isPlaying) }
        }
        if (song != null && current.isPlaying) {
            syncNotification(song, true, positionMs = current.positionMs, durationMs = current.durationMs, speed = speed)
        }
    }

    private fun applyCurrentVolumeAndBalance() {
        val effects = latestEffectsState
        val base = if (effects.isMuted) 0f else effects.appVolume.coerceIn(0f, 1f)
        val duckFactor = if (duckedByFocus) 0.25f else 1.0f
        val left = (if (effects.balanceEnabled) base * effects.leftBalance.coerceIn(0f, 1f) else base) * duckFactor
        val right = (if (effects.balanceEnabled) base * effects.rightBalance.coerceIn(0f, 1f) else base) * duckFactor
        if (usingPcmEngine) {
            pcmPlayer.setVolume(left, right)
        } else {
            runCatching { mediaPlayer?.setVolume(left, right) }
        }
    }

    private fun applyVolumeAndBalance(player: MediaPlayer, effects: AudioEffectsState) {
        val base = if (effects.isMuted) 0f else effects.appVolume.coerceIn(0f, 1f)
        val duckFactor = if (duckedByFocus) 0.25f else 1.0f
        val left = (if (effects.balanceEnabled) base * effects.leftBalance.coerceIn(0f, 1f) else base) * duckFactor
        val right = (if (effects.balanceEnabled) base * effects.rightBalance.coerceIn(0f, 1f) else base) * duckFactor
        runCatching { player.setVolume(left, right) }
    }

    private fun applyPlaybackParams(player: MediaPlayer, speed: Float, pitch: Float, shouldPlay: Boolean) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && shouldPlay) {
            runCatching {
                val safeSpeed = speed.coerceIn(0.25f, 3.0f)
                val safePitch = pitch.coerceIn(0.5f, 2.0f)
                val params = PlaybackParams().apply {
                    this.speed = safeSpeed
                    this.pitch = safePitch
                    this.audioFallbackMode = PlaybackParams.AUDIO_FALLBACK_MODE_DEFAULT
                }
                player.playbackParams = params
            }
        }
    }

    fun startSleepTimer(minutes: Int) {
        sleepTimerJob?.cancel()
        if (minutes <= 0) {
            _state.update { it.copy(sleepTimerRemainingSec = null) }
            return
        }
        val totalSeconds = minutes * 60
        _state.update { it.copy(sleepTimerRemainingSec = totalSeconds) }
        sleepTimerJob = scope.launch {
            var remaining = totalSeconds
            while (remaining > 0) {
                delay(1000L)
                remaining -= 1
                _state.update { it.copy(sleepTimerRemainingSec = remaining) }
            }
            pause()
            _state.update { it.copy(sleepTimerRemainingSec = null) }
        }
    }

    private fun startProgressTicker() {
        progressJob?.cancel()
        progressJob = scope.launch {
            while (true) {
                if (usingPcmEngine) {
                    if (pcmPlayer.isPlaying) {
                        _state.update { it.copy(positionMs = pcmPlayer.currentPositionMs) }
                    }
                } else {
                    val player = mediaPlayer
                    if (player != null && runCatching { player.isPlaying }.getOrDefault(false)) {
                        val pos = runCatching { player.currentPosition.toLong() }.getOrDefault(0L)
                        _state.update { it.copy(positionMs = pos) }
                    }
                }
                delay(250L)
            }
        }
    }

    fun shareSong(song: Song) {
        runCatching {
            val shareUri: Uri = if (song.isDemoTrack) {
                val file = song.filePath?.let { File(it) } ?: return
                FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            } else {
                Uri.parse(song.uriString)
            }
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "audio/*"
                putExtra(Intent.EXTRA_STREAM, shareUri)
                putExtra(Intent.EXTRA_TEXT, "${song.title} — ${song.artist}")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(Intent.createChooser(intent, "Share Audio").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            })
        }
    }

    fun release() {
        runCatching { audioManager.unregisterAudioDeviceCallback(audioDeviceCallback) }
        runCatching { context.unregisterReceiver(noisyReceiver) }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            audioFocusRequest?.let { runCatching { audioManager.abandonAudioFocusRequest(it) } }
        }
        progressJob?.cancel()
        sleepTimerJob?.cancel()
        effectsEngine.release()
        pcmPlayer.release()
        runCatching { mediaPlayer?.release() }
        mediaPlayer = null
    }
}
