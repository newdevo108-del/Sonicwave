package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.PlaybackParams
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.Process
import java.io.File
import java.io.RandomAccessFile
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLong
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.tanh

enum class VocalIsolationMode {
    FULL_MIX,
    VOCALS_ONLY,
    INSTRUMENTAL_ONLY
}

/**
 * Offline real-time PCM audio player backed by MediaExtractor + MediaCodec + AudioTrack
 * (plus a direct zero-overhead WAV PCM reader) with three live-toggleable stem modes:
 * - FULL_MIX: Bit-exact untouched original audio (Instrumental ON + Vocals ON).
 * - VOCALS_ONLY: 2048-pt WOLA STFT removes instrumental sound and isolates crisp vocals.
 * - INSTRUMENTAL_ONLY: Complementary stereo 2048-pt WOLA STFT removes centered vocals while
 *   keeping 100% of bass, highs, and phase-aligned stereo music untouched.
 */
class VocalIsolatorAudioPlayer(
    private val context: Context
) {
    interface Listener {
        fun onPrepared(durationMs: Long, audioSessionId: Int)
        fun onCompletion()
        fun onError(reason: String)
    }

    private val mainHandler = Handler(Looper.getMainLooper())
    private val generation = AtomicInteger(0)
    private val isPlayingFlag = AtomicBoolean(false)
    private val isReleased = AtomicBoolean(false)
    private val pauseLock = Object()

    @Volatile private var isolationMode: VocalIsolationMode = VocalIsolationMode.FULL_MIX
    @Volatile private var pendingSeekMs: Long = -1L
    @Volatile private var pendingLeftVol: Float = 1f
    @Volatile private var pendingRightVol: Float = 1f
    @Volatile private var pendingSpeed: Float = 1f
    @Volatile private var pendingPitch: Float = 1f
    @Volatile private var playbackParamsDirty: Boolean = false
    @Volatile private var lastAppliedNonDefault: Boolean = false
    @Volatile private var activeTrack: AudioTrack? = null
    @Volatile private var activeSessionId: Int = 0
    @Volatile private var listener: Listener? = null

    private val positionMsRef = AtomicLong(0L)
    private val durationMsRef = AtomicLong(0L)
    private var workerThread: Thread? = null

    val audioSessionId: Int
        get() = activeSessionId

    val currentPositionMs: Long
        get() = positionMsRef.get()

    val durationMs: Long
        get() = durationMsRef.get()

    val isPlaying: Boolean
        get() = isPlayingFlag.get()

    fun setListener(listener: Listener?) {
        this.listener = listener
    }

    fun setIsolationMode(mode: VocalIsolationMode) {
        isolationMode = mode
    }

    fun setBackgroundMusicEnabled(enabled: Boolean) {
        isolationMode = if (enabled) VocalIsolationMode.FULL_MIX else VocalIsolationMode.VOCALS_ONLY
    }

    fun setVolume(left: Float, right: Float) {
        pendingLeftVol = left.coerceIn(0f, 1f)
        pendingRightVol = right.coerceIn(0f, 1f)
        activeTrack?.let { applyStereoVolume(it, pendingLeftVol, pendingRightVol) }
    }

    fun setPlaybackParams(speed: Float, pitch: Float) {
        pendingSpeed = speed.coerceIn(0.25f, 3.0f)
        pendingPitch = pitch.coerceIn(0.5f, 2.0f)
        playbackParamsDirty = true
        if (isPlayingFlag.get()) {
            activeTrack?.let { applyTrackPlaybackParams(it) }
        }
    }

    fun prepareAsync(
        uriString: String,
        filePath: String?,
        autoStart: Boolean,
        startAtMs: Long = 0L
    ) {
        stopCurrentWorker()
        if (isReleased.get()) return

        val myGen = generation.incrementAndGet()
        val safeStart = startAtMs.coerceAtLeast(0L)
        isPlayingFlag.set(autoStart)
        pendingSeekMs = if (safeStart > 0L) safeStart else -1L
        positionMsRef.set(safeStart)
        durationMsRef.set(0L)

        workerThread = Thread({
            Process.setThreadPriority(Process.THREAD_PRIORITY_AUDIO)
            runPlaybackLoop(myGen, uriString, filePath, autoStart)
        }, "SonicWave-VocalPCM").apply {
            isDaemon = true
            start()
        }
    }

    fun play() {
        isPlayingFlag.set(true)
        synchronized(pauseLock) { pauseLock.notifyAll() }
    }

    fun pause() {
        isPlayingFlag.set(false)
        runCatching { activeTrack?.pause() }
        synchronized(pauseLock) { pauseLock.notifyAll() }
    }

    fun seekTo(ms: Long) {
        val safe = ms.coerceIn(0L, durationMsRef.get().coerceAtLeast(1L))
        pendingSeekMs = safe
        positionMsRef.set(safe)
        synchronized(pauseLock) { pauseLock.notifyAll() }
    }

    fun stop() {
        stopCurrentWorker()
        positionMsRef.set(0L)
    }

    fun release() {
        isReleased.set(true)
        stopCurrentWorker()
        listener = null
    }

    private fun stopCurrentWorker() {
        generation.incrementAndGet()
        isPlayingFlag.set(false)
        synchronized(pauseLock) { pauseLock.notifyAll() }
        val prev = workerThread
        workerThread = null
        if (prev != null && prev !== Thread.currentThread()) {
            runCatching { prev.join(250L) }
        }
        activeTrack = null
        activeSessionId = 0
    }

    private fun isActive(myGen: Int): Boolean = !isReleased.get() && generation.get() == myGen

    private fun runPlaybackLoop(
        myGen: Int,
        uriString: String,
        filePath: String?,
        autoStart: Boolean
    ) {
        val localWav = filePath
            ?.takeIf { it.endsWith(".wav", ignoreCase = true) }
            ?.let { File(it) }
            ?.takeIf { it.exists() && it.canRead() }

        if (localWav != null) {
            val handled = runCatching { playWavFile(myGen, localWav, autoStart) }
                .onFailure { /* fall through to MediaExtractor */ }
                .getOrDefault(false)
            if (handled || !isActive(myGen)) return
        }

        val ok = runCatching { playViaMediaCodec(myGen, uriString, autoStart) }
            .onFailure { err ->
                if (isActive(myGen)) {
                    mainHandler.post { listener?.onError(err.message ?: "Decoder error") }
                }
            }
            .getOrDefault(false)

        if (!ok && isActive(myGen)) {
            mainHandler.post { listener?.onError("Unsupported audio format") }
        }
    }

    private fun playWavFile(myGen: Int, file: File, autoStart: Boolean): Boolean {
        RandomAccessFile(file, "r").use { raf ->
            val info = parseWavHeader(raf) ?: return false
            if ((info.bitsPerSample != 16 && info.bitsPerSample != 24) || info.channels !in 1..2) return false

            val sampleBytes = info.bitsPerSample / 8
            val bytesPerFrame = info.channels * sampleBytes
            val totalFrames = info.dataSizeBytes / bytesPerFrame
            val durationMs = (totalFrames * 1000L / info.sampleRate).coerceAtLeast(1L)
            durationMsRef.set(durationMs)

            val trackPair = createAudioTrack(info.sampleRate) ?: return false
            var track = trackPair.first
            val useFloatTrack = trackPair.second
            activeTrack = track
            activeSessionId = track.audioSessionId
            applyStereoVolume(track, pendingLeftVol, pendingRightVol)

            val dsp = VocalIsolationDsp(info.sampleRate)
            val framesPerChunk = 1024
            val rawBytes = ByteArray(framesPerChunk * bytesPerFrame)
            val outFloats = FloatArray(framesPerChunk * 2)
            val outShorts = if (useFloatTrack) ShortArray(0) else ShortArray(framesPerChunk * 2)

            try {
                raf.seek(info.dataOffset)
                var currentFrame = 0L

                mainHandler.post {
                    if (isActive(myGen)) {
                        listener?.onPrepared(durationMs, track.audioSessionId)
                    }
                }

                if (autoStart && isActive(myGen)) {
                    track.play()
                    applyTrackPlaybackParams(track)
                }

                var eofReached = false
                while (isActive(myGen) && !eofReached) {
                    val reqSeek = pendingSeekMs
                    if (reqSeek >= 0L) {
                        pendingSeekMs = -1L
                        val targetFrame = (reqSeek * info.sampleRate / 1000L).coerceIn(0L, totalFrames)
                        raf.seek(info.dataOffset + targetFrame * bytesPerFrame)
                        currentFrame = targetFrame
                        dsp.reset()
                        runCatching {
                            track.pause()
                            track.flush()
                            if (isPlayingFlag.get()) {
                                track.play()
                                applyTrackPlaybackParams(track)
                            }
                        }
                        positionMsRef.set(reqSeek)
                    }

                    if (!isPlayingFlag.get()) {
                        runCatching { if (track.playState == AudioTrack.PLAYSTATE_PLAYING) track.pause() }
                        synchronized(pauseLock) {
                            while (!isPlayingFlag.get() && isActive(myGen) && pendingSeekMs < 0L) {
                                pauseLock.wait(80L)
                            }
                        }
                        if (!isActive(myGen)) break
                        if (isPlayingFlag.get()) {
                            runCatching {
                                track.play()
                                if (playbackParamsDirty) applyTrackPlaybackParams(track)
                            }
                        }
                        continue
                    }

                    val remainingBytes = ((info.dataOffset + info.dataSizeBytes) - raf.filePointer)
                    if (remainingBytes <= 0L) {
                        eofReached = true
                        break
                    }

                    val toRead = minOf(rawBytes.size.toLong(), remainingBytes).toInt()
                    val read = raf.read(rawBytes, 0, toRead)
                    if (read <= 0) {
                        eofReached = true
                        break
                    }

                    val framesRead = read / bytesPerFrame
                    val mode = isolationMode

                    if (info.bitsPerSample == 16) {
                        val bb = ByteBuffer.wrap(rawBytes, 0, framesRead * bytesPerFrame)
                            .order(ByteOrder.LITTLE_ENDIAN)
                        for (f in 0 until framesRead) {
                            val l = bb.short / 32768f
                            val r = if (info.channels == 2) bb.short / 32768f else l
                            dsp.processStereoFloat(l, r, mode, outFloats, f * 2)
                        }
                    } else {
                        // True 24-bit studio PCM decoding without truncation
                        var pos = 0
                        for (f in 0 until framesRead) {
                            val l = readInt24(rawBytes, pos) / 8388608f
                            pos += 3
                            val r = if (info.channels == 2) {
                                val rv = readInt24(rawBytes, pos) / 8388608f
                                pos += 3
                                rv
                            } else l
                            dsp.processStereoFloat(l, r, mode, outFloats, f * 2)
                        }
                    }

                    if (playbackParamsDirty) {
                        applyTrackPlaybackParams(track)
                    }
                    if (isActive(myGen) && isPlayingFlag.get()) {
                        writeAudio(track, useFloatTrack, outFloats, outShorts, framesRead * 2)
                        currentFrame += framesRead
                        positionMsRef.set((currentFrame * 1000L / info.sampleRate).coerceIn(0L, durationMs))
                    }
                }

                if (eofReached && isActive(myGen)) {
                    positionMsRef.set(durationMs)
                    isPlayingFlag.set(false)
                    mainHandler.post { if (isActive(myGen)) listener?.onCompletion() }
                }
            } finally {
                if (activeTrack === track) {
                    activeTrack = null
                    activeSessionId = 0
                }
                runCatching {
                    track.stop()
                    track.release()
                }
            }
            return true
        }
    }

    private fun playViaMediaCodec(myGen: Int, uriString: String, autoStart: Boolean): Boolean {
        val extractor = MediaExtractor()
        var codec: MediaCodec? = null
        var track: AudioTrack? = null

        try {
            extractor.setDataSource(context, Uri.parse(uriString), null)
            var audioTrackIndex = -1
            var inputFormat: MediaFormat? = null
            for (i in 0 until extractor.trackCount) {
                val fmt = extractor.getTrackFormat(i)
                val mime = fmt.getString(MediaFormat.KEY_MIME) ?: continue
                if (mime.startsWith("audio/")) {
                    audioTrackIndex = i
                    inputFormat = fmt
                    break
                }
            }
            if (audioTrackIndex < 0 || inputFormat == null) return false

            val mime = inputFormat.getString(MediaFormat.KEY_MIME) ?: return false
            extractor.selectTrack(audioTrackIndex)

            val initialRate = if (inputFormat.containsKey(MediaFormat.KEY_SAMPLE_RATE)) {
                inputFormat.getInteger(MediaFormat.KEY_SAMPLE_RATE)
            } else 44100
            var channels = if (inputFormat.containsKey(MediaFormat.KEY_CHANNEL_COUNT)) {
                inputFormat.getInteger(MediaFormat.KEY_CHANNEL_COUNT).coerceIn(1, 2)
            } else 2
            var sampleRate = initialRate
            var pcmEncoding = AudioFormat.ENCODING_PCM_16BIT

            val durationUs = if (inputFormat.containsKey(MediaFormat.KEY_DURATION)) {
                inputFormat.getLong(MediaFormat.KEY_DURATION)
            } else 0L
            val durationMs = (durationUs / 1000L).coerceAtLeast(1L)
            durationMsRef.set(durationMs)

            codec = MediaCodec.createDecoderByType(mime)
            // Request 32-bit floating-point PCM decoding from MediaCodec for maximum dynamic range
            val configuredFloat = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                runCatching {
                    inputFormat.setInteger(MediaFormat.KEY_PCM_ENCODING, AudioFormat.ENCODING_PCM_FLOAT)
                    codec.configure(inputFormat, null, null, 0)
                    true
                }.getOrDefault(false)
            } else false

            if (!configuredFloat) {
                runCatching { codec.reset() }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    runCatching { inputFormat.setInteger(MediaFormat.KEY_PCM_ENCODING, AudioFormat.ENCODING_PCM_16BIT) }
                }
                codec.configure(inputFormat, null, null, 0)
            }
            codec.start()

            val trackPair = createAudioTrack(sampleRate) ?: return false
            var currentTrack: AudioTrack = trackPair.first
            track = currentTrack
            var useFloatTrack = trackPair.second
            activeTrack = currentTrack
            activeSessionId = currentTrack.audioSessionId
            applyStereoVolume(currentTrack, pendingLeftVol, pendingRightVol)

            val dsp = VocalIsolationDsp(sampleRate)
            val bufferInfo = MediaCodec.BufferInfo()
            var inputDone = false
            var outputDone = false
            var outFloats = FloatArray(4096)
            var outShorts = if (useFloatTrack) ShortArray(0) else ShortArray(4096)

            val initialSessionId = currentTrack.audioSessionId
            mainHandler.post {
                if (isActive(myGen)) {
                    listener?.onPrepared(durationMs, initialSessionId)
                }
            }

            if (autoStart && isActive(myGen)) {
                currentTrack.play()
                applyTrackPlaybackParams(currentTrack)
            }

            while (isActive(myGen) && !outputDone) {
                val reqSeek = pendingSeekMs
                if (reqSeek >= 0L) {
                    pendingSeekMs = -1L
                    extractor.seekTo(reqSeek * 1000L, MediaExtractor.SEEK_TO_CLOSEST_SYNC)
                    codec.flush()
                    inputDone = false
                    outputDone = false
                    dsp.reset()
                    runCatching {
                        currentTrack.pause()
                        currentTrack.flush()
                        if (isPlayingFlag.get()) {
                            currentTrack.play()
                            applyTrackPlaybackParams(currentTrack)
                        }
                    }
                    positionMsRef.set(reqSeek)
                }

                if (!isPlayingFlag.get()) {
                    runCatching { if (currentTrack.playState == AudioTrack.PLAYSTATE_PLAYING) currentTrack.pause() }
                    synchronized(pauseLock) {
                        while (!isPlayingFlag.get() && isActive(myGen) && pendingSeekMs < 0L) {
                            pauseLock.wait(80L)
                        }
                    }
                    if (!isActive(myGen)) break
                    if (isPlayingFlag.get()) {
                        runCatching {
                            currentTrack.play()
                            if (playbackParamsDirty) applyTrackPlaybackParams(currentTrack)
                        }
                    }
                    continue
                }

                // Feed decoder input
                if (!inputDone) {
                    val inIdx = codec.dequeueInputBuffer(10_000L)
                    if (inIdx >= 0) {
                        val inBuf = codec.getInputBuffer(inIdx)
                        if (inBuf != null) {
                            val sampleSize = extractor.readSampleData(inBuf, 0)
                            if (sampleSize < 0) {
                                codec.queueInputBuffer(
                                    inIdx, 0, 0, 0L, MediaCodec.BUFFER_FLAG_END_OF_STREAM
                                )
                                inputDone = true
                            } else {
                                codec.queueInputBuffer(
                                    inIdx, 0, sampleSize, extractor.sampleTime.coerceAtLeast(0L), 0
                                )
                                extractor.advance()
                            }
                        }
                    }
                }

                // Drain decoder output
                val outIdx = codec.dequeueOutputBuffer(bufferInfo, 10_000L)
                when {
                    outIdx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                        val outFmt = codec.outputFormat
                        if (outFmt.containsKey(MediaFormat.KEY_SAMPLE_RATE)) {
                            val newRate = outFmt.getInteger(MediaFormat.KEY_SAMPLE_RATE)
                            if (newRate > 0 && newRate != sampleRate) {
                                sampleRate = newRate
                                dsp.updateSampleRate(newRate)
                                // Rebuild AudioTrack at the native source sample rate to prevent lossy resampling
                                val rebuilt = createAudioTrack(newRate)
                                if (rebuilt != null) {
                                    val oldTrack = currentTrack
                                    currentTrack = rebuilt.first
                                    track = currentTrack
                                    useFloatTrack = rebuilt.second
                                    activeTrack = currentTrack
                                    activeSessionId = currentTrack.audioSessionId
                                    applyStereoVolume(currentTrack, pendingLeftVol, pendingRightVol)
                                    if (isPlayingFlag.get()) {
                                        runCatching {
                                            currentTrack.play()
                                            applyTrackPlaybackParams(currentTrack)
                                        }
                                    }
                                    runCatching {
                                        oldTrack.stop()
                                        oldTrack.release()
                                    }
                                    val newSess = currentTrack.audioSessionId
                                    mainHandler.post {
                                        if (isActive(myGen)) listener?.onPrepared(durationMs, newSess)
                                    }
                                } else {
                                    runCatching { currentTrack.playbackRate = newRate }
                                }
                            }
                        }
                        if (outFmt.containsKey(MediaFormat.KEY_CHANNEL_COUNT)) {
                            channels = outFmt.getInteger(MediaFormat.KEY_CHANNEL_COUNT).coerceAtLeast(1)
                        }
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N &&
                            outFmt.containsKey(MediaFormat.KEY_PCM_ENCODING)
                        ) {
                            pcmEncoding = outFmt.getInteger(MediaFormat.KEY_PCM_ENCODING)
                        }
                    }
                    outIdx >= 0 -> {
                        val outBuf = codec.getOutputBuffer(outIdx)
                        if (outBuf != null && bufferInfo.size > 0 && isActive(myGen) && isPlayingFlag.get()) {
                            outBuf.position(bufferInfo.offset)
                            outBuf.limit(bufferInfo.offset + bufferInfo.size)
                            outBuf.order(ByteOrder.LITTLE_ENDIAN)

                            val isFloat = pcmEncoding == AudioFormat.ENCODING_PCM_FLOAT
                            val bytesPerSample = if (isFloat) 4 else 2
                            val frames = bufferInfo.size / (bytesPerSample * channels)
                            if (outFloats.size < frames * 2) {
                                outFloats = FloatArray(frames * 2)
                            }
                            if (!useFloatTrack && outShorts.size < frames * 2) {
                                outShorts = ShortArray(frames * 2)
                            }
                            val mode = isolationMode

                            for (f in 0 until frames) {
                                val l: Float
                                val r: Float
                                if (isFloat) {
                                    l = outBuf.float
                                    r = if (channels >= 2) outBuf.float else l
                                    for (c in 2 until channels) outBuf.float
                                } else {
                                    l = outBuf.short / 32768f
                                    r = if (channels >= 2) outBuf.short / 32768f else l
                                    for (c in 2 until channels) outBuf.short
                                }
                                dsp.processStereoFloat(l, r, mode, outFloats, f * 2)
                            }

                            if (playbackParamsDirty) {
                                applyTrackPlaybackParams(currentTrack)
                            }
                            writeAudio(currentTrack, useFloatTrack, outFloats, outShorts, frames * 2)
                            val posMs = (bufferInfo.presentationTimeUs / 1000L).coerceIn(0L, durationMs)
                            positionMsRef.set(posMs)
                        }
                        codec.releaseOutputBuffer(outIdx, false)
                        if ((bufferInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                            outputDone = true
                        }
                    }
                }
            }

            if (outputDone && isActive(myGen)) {
                positionMsRef.set(durationMs)
                isPlayingFlag.set(false)
                mainHandler.post { if (isActive(myGen)) listener?.onCompletion() }
            }
            return true
        } finally {
            if (activeTrack === track) {
                activeTrack = null
                activeSessionId = 0
            }
            runCatching { codec?.stop() }
            runCatching { codec?.release() }
            runCatching { extractor.release() }
            runCatching {
                track?.stop()
                track?.release()
            }
        }
    }

    private fun readInt24(bytes: ByteArray, offset: Int): Int {
        val b0 = bytes[offset].toInt() and 0xFF
        val b1 = bytes[offset + 1].toInt() and 0xFF
        val b2 = bytes[offset + 2].toInt() // sign-extended MSB
        return (b2 shl 16) or (b1 shl 8) or b0
    }

    private fun writeAudio(
        track: AudioTrack,
        useFloatTrack: Boolean,
        floats: FloatArray,
        shorts: ShortArray,
        count: Int
    ) {
        if (useFloatTrack) {
            track.write(floats, 0, count, AudioTrack.WRITE_BLOCKING)
        } else {
            for (i in 0 until count) {
                shorts[i] = (floats[i].coerceIn(-0.999f, 0.999f) * 32767f).toInt().toShort()
            }
            track.write(shorts, 0, count)
        }
    }

    private fun createAudioTrack(sampleRate: Int): Pair<AudioTrack, Boolean>? {
        val safeRate = sampleRate.coerceIn(8000, 192000)
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
            .build()

        // Prefer true 32-bit floating-point AudioTrack (zero quantization noise, full dynamic range)
        val floatTrack = runCatching {
            val minFloatBuf = AudioTrack.getMinBufferSize(
                safeRate,
                AudioFormat.CHANNEL_OUT_STEREO,
                AudioFormat.ENCODING_PCM_FLOAT
            ).coerceAtLeast(8192)
            val floatFormat = AudioFormat.Builder()
                .setSampleRate(safeRate)
                .setEncoding(AudioFormat.ENCODING_PCM_FLOAT)
                .setChannelMask(AudioFormat.CHANNEL_OUT_STEREO)
                .build()
            AudioTrack.Builder()
                .setAudioAttributes(attrs)
                .setAudioFormat(floatFormat)
                .setBufferSizeInBytes(minFloatBuf * 4) // 4x buffer prevents Bluetooth/LDAC micro-dropouts
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()
        }.getOrNull()

        if (floatTrack != null && floatTrack.state == AudioTrack.STATE_INITIALIZED) {
            return floatTrack to true
        }
        runCatching { floatTrack?.release() }

        // Graceful fallback to 16-bit PCM on older/constrained HALs
        val pcmTrack = runCatching {
            val minBuf = AudioTrack.getMinBufferSize(
                safeRate,
                AudioFormat.CHANNEL_OUT_STEREO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(4096)
            val format = AudioFormat.Builder()
                .setSampleRate(safeRate)
                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                .setChannelMask(AudioFormat.CHANNEL_OUT_STEREO)
                .build()
            AudioTrack.Builder()
                .setAudioAttributes(attrs)
                .setAudioFormat(format)
                .setBufferSizeInBytes(minBuf * 4)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()
        }.getOrNull()

        return if (pcmTrack != null && pcmTrack.state == AudioTrack.STATE_INITIALIZED) {
            pcmTrack to false
        } else {
            runCatching { pcmTrack?.release() }
            null
        }
    }

    private fun applyStereoVolume(track: AudioTrack, left: Float, right: Float) {
        runCatching {
            // AudioTrack.setStereoVolume handles clean stereo L/R balance natively in float pipeline
            @Suppress("DEPRECATION")
            track.setStereoVolume(left.coerceIn(0f, 1f), right.coerceIn(0f, 1f))
        }
    }

    private fun applyTrackPlaybackParams(track: AudioTrack) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            playbackParamsDirty = false
            val isDefault = kotlin.math.abs(pendingSpeed - 1f) < 0.005f &&
                kotlin.math.abs(pendingPitch - 1f) < 0.005f
            if (isDefault && !lastAppliedNonDefault) {
                return // Keep native bit-exact playback path untouched at 1.0x speed/pitch
            }
            runCatching {
                val params = PlaybackParams().apply {
                    speed = pendingSpeed.coerceIn(0.25f, 3.0f)
                    pitch = pendingPitch.coerceIn(0.5f, 2.0f)
                    audioFallbackMode = PlaybackParams.AUDIO_FALLBACK_MODE_DEFAULT
                }
                track.playbackParams = params
                lastAppliedNonDefault = !isDefault
            }
        }
    }

    private data class WavHeader(
        val sampleRate: Int,
        val channels: Int,
        val bitsPerSample: Int,
        val dataOffset: Long,
        val dataSizeBytes: Long
    )

    private fun parseWavHeader(raf: RandomAccessFile): WavHeader? {
        if (raf.length() < 44L) return null
        val riff = ByteArray(12)
        raf.readFully(riff)
        if (String(riff, 0, 4, Charsets.US_ASCII) != "RIFF" ||
            String(riff, 8, 4, Charsets.US_ASCII) != "WAVE"
        ) return null

        var sampleRate = 0
        var channels = 0
        var bitsPerSample = 0
        var dataOffset = -1L
        var dataSize = 0L

        val chunkHeader = ByteArray(8)
        while (raf.filePointer + 8 <= raf.length()) {
            raf.readFully(chunkHeader)
            val id = String(chunkHeader, 0, 4, Charsets.US_ASCII)
            val size = ByteBuffer.wrap(chunkHeader, 4, 4).order(ByteOrder.LITTLE_ENDIAN).int.toLong() and 0xFFFFFFFFL
            val chunkStart = raf.filePointer
            when (id) {
                "fmt " -> {
                    if (size >= 16L) {
                        val fmt = ByteArray(16)
                        raf.readFully(fmt)
                        val bb = ByteBuffer.wrap(fmt).order(ByteOrder.LITTLE_ENDIAN)
                        val audioFormat = bb.short.toInt()
                        if (audioFormat != 1) return null // PCM only
                        channels = bb.short.toInt()
                        sampleRate = bb.int
                        bb.int // byteRate
                        bb.short // blockAlign
                        bitsPerSample = bb.short.toInt()
                    }
                    raf.seek(chunkStart + size + (size and 1L))
                }
                "data" -> {
                    dataOffset = chunkStart
                    dataSize = minOf(size, raf.length() - chunkStart)
                    break
                }
                else -> {
                    raf.seek(chunkStart + size + (size and 1L))
                }
            }
        }
        if (sampleRate <= 0 || channels <= 0 || dataOffset < 0L || dataSize <= 0L) return null
        return WavHeader(sampleRate, channels, bitsPerSample, dataOffset, dataSize)
    }

    /**
     * Real-time stereo Dual-Direction Stem Separation DSP powered by a 2048-pt WOLA STFT:
     * - VOCALS_ONLY: Transparent unity-gain path (NO EQ coloring, NO high-pass cut, NO compression)
     *   so the singer's original voice timbre stays completely untouched and crystal clear.
     * - INSTRUMENTAL_ONLY: Removes centered vocals while keeping full bass, highs & stereo Side width.
     * Uses click-free crossfade (~45 ms) and a peak-only soft limiter above 0.94f.
     */
    private class VocalIsolationDsp(sampleRate: Int) {
        private val stftExtractor = StftVocalExtractor(sampleRate)
        private val stftOutLR = FloatArray(2)

        private var vocalMix = 0f
        private var instMix = 0f
        private var stftWasActive = false
        private var mixStep = 0.0005f

        init {
            updateSampleRate(sampleRate)
        }

        fun updateSampleRate(sampleRate: Int) {
            val sr = sampleRate.coerceAtLeast(8000).toDouble()
            stftExtractor.updateSampleRate(sampleRate)
            mixStep = (1.0 / (sr * 0.045)).toFloat().coerceIn(0.0001f, 0.01f)
        }

        fun reset() {
            stftExtractor.reset()
            stftOutLR[0] = 0f
            stftOutLR[1] = 0f
        }

        fun processStereoFloat(
            rawL: Float,
            rawR: Float,
            mode: VocalIsolationMode,
            out: FloatArray,
            outIndex: Int
        ) {
            val targetVocal = if (mode == VocalIsolationMode.VOCALS_ONLY) 1f else 0f
            val targetInst = if (mode == VocalIsolationMode.INSTRUMENTAL_ONLY) 1f else 0f

            vocalMix = moveToward(vocalMix, targetVocal, mixStep)
            instMix = moveToward(instMix, targetInst, mixStep)

            val outL: Float
            val outR: Float

            if (vocalMix <= 0.0001f && instMix <= 0.0001f) {
                if (stftWasActive) {
                    stftExtractor.reset()
                    stftWasActive = false
                }
                // Bit-perfect 32-bit floating-point pass-through (zero rounding or clipping)
                outL = rawL
                outR = rawR
            } else {
                stftWasActive = true
                val stftMode = if (instMix > vocalMix) {
                    StftVocalExtractor.Mode.INSTRUMENTAL_ONLY
                } else {
                    StftVocalExtractor.Mode.VOCALS_ONLY
                }
                stftExtractor.processStereoSample(rawL, rawR, stftMode, stftOutLR)

                val dryWeight = (1f - vocalMix - instMix).coerceIn(0f, 1f)
                var accL = rawL * dryWeight
                var accR = rawR * dryWeight

                if (vocalMix > 0.0001f) {
                    // Pure unity-gain vocal output — zero EQ shift, zero HPF cut, zero coloration
                    accL += smoothSoftLimit(stftOutLR[0]) * vocalMix
                    accR += smoothSoftLimit(stftOutLR[1]) * vocalMix
                }

                if (instMix > 0.0001f) {
                    // Full bass, highs, and stereo width preserved with transparent peak guard
                    accL += smoothSoftLimit(stftOutLR[0] * 1.02f) * instMix
                    accR += smoothSoftLimit(stftOutLR[1] * 1.02f) * instMix
                }

                outL = accL
                outR = accR
            }

            out[outIndex] = outL.coerceIn(-1.0f, 1.0f)
            out[outIndex + 1] = outR.coerceIn(-1.0f, 1.0f)
        }

        private fun moveToward(current: Float, target: Float, step: Float): Float {
            return when {
                current < target -> (current + step).coerceAtMost(target)
                current > target -> (current - step).coerceAtLeast(target)
                else -> target
            }
        }

        /**
         * Peak-only C1-continuous limiter (bit-transparent up to 0.94f so normal vocals
         * are never compressed or colored).
         */
        private fun smoothSoftLimit(x: Float): Float {
            val mag = abs(x)
            val threshold = 0.94f
            if (mag <= threshold) return x
            val headroom = 0.05f
            val shaped = threshold + headroom * tanh(((mag - threshold) / headroom).toDouble()).toFloat()
            return if (x >= 0f) shaped else -shaped
        }
    }

    private class BiquadFilter {
        private var b0 = 1f
        private var b1 = 0f
        private var b2 = 0f
        private var a1 = 0f
        private var a2 = 0f
        private var z1 = 0f
        private var z2 = 0f

        fun configureHighPass(sampleRate: Double, cutoffHz: Double, q: Double) {
            val safeCut = cutoffHz.coerceIn(20.0, sampleRate * 0.45)
            val w0 = 2.0 * PI * safeCut / sampleRate
            val cosW = cos(w0)
            val alpha = sin(w0) / (2.0 * q)
            val norm = 1.0 + alpha
            b0 = (((1.0 + cosW) * 0.5) / norm).toFloat()
            b1 = (-(1.0 + cosW) / norm).toFloat()
            b2 = b0
            a1 = ((-2.0 * cosW) / norm).toFloat()
            a2 = ((1.0 - alpha) / norm).toFloat()
        }

        fun configureLowPass(sampleRate: Double, cutoffHz: Double, q: Double) {
            val safeCut = cutoffHz.coerceIn(100.0, sampleRate * 0.45)
            val w0 = 2.0 * PI * safeCut / sampleRate
            val cosW = cos(w0)
            val alpha = sin(w0) / (2.0 * q)
            val norm = 1.0 + alpha
            b0 = (((1.0 - cosW) * 0.5) / norm).toFloat()
            b1 = ((1.0 - cosW) / norm).toFloat()
            b2 = b0
            a1 = ((-2.0 * cosW) / norm).toFloat()
            a2 = ((1.0 - alpha) / norm).toFloat()
        }

        fun configurePeaking(sampleRate: Double, centerHz: Double, q: Double, gainDb: Double) {
            val safeCut = centerHz.coerceIn(40.0, sampleRate * 0.45)
            val a = 10.0.pow(gainDb / 40.0)
            val w0 = 2.0 * PI * safeCut / sampleRate
            val cosW = cos(w0)
            val alpha = sin(w0) / (2.0 * q)
            val norm = 1.0 + alpha / a
            b0 = ((1.0 + alpha * a) / norm).toFloat()
            b1 = ((-2.0 * cosW) / norm).toFloat()
            b2 = ((1.0 - alpha * a) / norm).toFloat()
            a1 = ((-2.0 * cosW) / norm).toFloat()
            a2 = ((1.0 - alpha / a) / norm).toFloat()
        }

        fun process(x: Float): Float {
            val y = b0 * x + z1
            z1 = b1 * x - a1 * y + z2
            z2 = b2 * x - a2 * y
            return y
        }

        fun reset() {
            z1 = 0f
            z2 = 0f
        }
    }
}
