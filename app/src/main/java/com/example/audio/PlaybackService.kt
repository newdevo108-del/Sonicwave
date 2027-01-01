package com.example.audio

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.drawable.Icon
import android.media.MediaMetadata
import android.media.MediaMetadataRetriever
import android.media.session.MediaSession
import android.media.session.PlaybackState
import android.net.Uri
import android.os.Build
import android.os.IBinder
import android.os.SystemClock
import com.example.MainActivity
import com.example.R
import com.example.data.model.Song

/**
 * Foreground MediaPlayback Service powered by a native Android MediaSession + Notification.MediaStyle.
 * Renders the full Android System Media Control card (just like Quick Settings & Lock Screen):
 * - Album artwork background (with clean dark music-note fallback)
 * - Active Bluetooth / Headphone output pill (automatic from SystemUI)
 * - Interactive wavy progress seekbar (ACTION_SEEK_TO + duration + playback speed)
 * - Previous, Play/Pause, Next controls
 * - Custom -5s Rewind and +5s Forward buttons in the right action slots (and expanded view)
 */
class PlaybackService : Service() {

    private var mediaSession: MediaSession? = null
    private var cachedArtKey: String? = null
    private var cachedArtBitmap: Bitmap? = null
    private var cachedMetadataKey: String? = null
    private var fallbackArtBitmap: Bitmap? = null

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        initMediaSession()
    }

    private fun initMediaSession() {
        val session = MediaSession(this, "SonicWaveMediaSession").apply {
            setCallback(object : MediaSession.Callback() {
                override fun onPlay() {
                    val controller = getPlayerController() ?: return
                    if (!controller.state.value.isPlaying) {
                        controller.togglePlayPause()
                    }
                    pushCurrentControllerState()
                }

                override fun onPause() {
                    getPlayerController()?.pause(updateNotification = false)
                    pushCurrentControllerState()
                }

                override fun onSkipToNext() {
                    getPlayerController()?.skipNext(autoPlay = true)
                    pushCurrentControllerState()
                }

                override fun onSkipToPrevious() {
                    getPlayerController()?.skipPrevious()
                    pushCurrentControllerState()
                }

                override fun onSeekTo(pos: Long) {
                    getPlayerController()?.seekTo(pos, syncNotification = false)
                    pushCurrentControllerState()
                }

                override fun onRewind() {
                    getPlayerController()?.seekBy(-SEEK_STEP_MS, syncNotification = false)
                    pushCurrentControllerState()
                }

                override fun onFastForward() {
                    getPlayerController()?.seekBy(SEEK_STEP_MS, syncNotification = false)
                    pushCurrentControllerState()
                }

                override fun onCustomAction(action: String, extras: android.os.Bundle?) {
                    when (action) {
                        CUSTOM_ACTION_REWIND_5 -> {
                            getPlayerController()?.seekBy(-SEEK_STEP_MS, syncNotification = false)
                            pushCurrentControllerState()
                        }
                        CUSTOM_ACTION_FORWARD_5 -> {
                            getPlayerController()?.seekBy(SEEK_STEP_MS, syncNotification = false)
                            pushCurrentControllerState()
                        }
                    }
                }

                override fun onStop() {
                    getPlayerController()?.pause(updateNotification = false)
                    stopForeground(STOP_FOREGROUND_REMOVE)
                    stopSelf()
                }
            })

            val openIntent = Intent(this@PlaybackService, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val openPending = PendingIntent.getActivity(
                this@PlaybackService,
                0,
                openIntent,
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            )
            setSessionActivity(openPending)
            isActive = true
        }
        mediaSession = session
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val action = intent?.action
        val controller = getPlayerController()

        when (action) {
            ACTION_PLAY_PAUSE -> controller?.togglePlayPause()
            ACTION_NEXT -> controller?.skipNext(autoPlay = true)
            ACTION_PREV -> controller?.skipPrevious()
            ACTION_REWIND_5 -> controller?.seekBy(-SEEK_STEP_MS, syncNotification = false)
            ACTION_FORWARD_5 -> controller?.seekBy(SEEK_STEP_MS, syncNotification = false)
            ACTION_STOP -> {
                controller?.pause(updateNotification = false)
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
                return START_NOT_STICKY
            }
        }

        val state = controller?.state?.value
        val activeSong = state?.currentSong

        val title = intent?.getStringExtra(EXTRA_TITLE)?.takeIf { action == ACTION_UPDATE }
            ?: activeSong?.title
            ?: "SonicWave"
        val artist = intent?.getStringExtra(EXTRA_ARTIST)?.takeIf { action == ACTION_UPDATE }
            ?: activeSong?.artist
            ?: "Ready to play"
        val album = intent?.getStringExtra(EXTRA_ALBUM)?.takeIf { action == ACTION_UPDATE }
            ?: activeSong?.album
            ?: "SonicWave"
        val isPlaying = if (action == ACTION_UPDATE && intent != null) {
            intent.getBooleanExtra(EXTRA_PLAYING, state?.isPlaying == true)
        } else {
            state?.isPlaying == true
        }
        val positionMs = if (action == ACTION_UPDATE && intent?.hasExtra(EXTRA_POSITION_MS) == true) {
            intent.getLongExtra(EXTRA_POSITION_MS, state?.positionMs ?: 0L)
        } else {
            state?.positionMs ?: 0L
        }
        val durationMs = if (action == ACTION_UPDATE && intent?.hasExtra(EXTRA_DURATION_MS) == true) {
            intent.getLongExtra(EXTRA_DURATION_MS, state?.durationMs ?: 0L)
        } else {
            state?.durationMs ?: activeSong?.durationMs ?: 0L
        }
        val speed = if (action == ACTION_UPDATE && intent?.hasExtra(EXTRA_SPEED) == true) {
            intent.getFloatExtra(EXTRA_SPEED, state?.activeSpeed ?: 1f)
        } else {
            state?.activeSpeed ?: 1f
        }

        val artwork = resolveArtwork(activeSong)
        updateMediaSession(
            title = title,
            artist = artist,
            album = album,
            isPlaying = isPlaying,
            positionMs = positionMs,
            durationMs = durationMs,
            speed = speed,
            artwork = artwork,
            artKey = activeSong?.let { "${it.id}|${it.albumArtUri}|${it.filePath}|${it.fallbackArtRes}" } ?: "default"
        )

        val notification = buildMediaNotification(title, artist, isPlaying, artwork)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
        return START_NOT_STICKY
    }

    private fun pushCurrentControllerState() {
        val state = getPlayerController()?.state?.value ?: return
        val song = state.currentSong ?: return
        val artwork = resolveArtwork(song)
        updateMediaSession(
            title = song.title,
            artist = song.artist,
            album = song.album,
            isPlaying = state.isPlaying,
            positionMs = state.positionMs,
            durationMs = state.durationMs.coerceAtLeast(song.durationMs),
            speed = state.activeSpeed,
            artwork = artwork,
            artKey = "${song.id}|${song.albumArtUri}|${song.filePath}|${song.fallbackArtRes}"
        )
        val notification = buildMediaNotification(song.title, song.artist, state.isPlaying, artwork)
        val manager = getSystemService(NotificationManager::class.java)
        manager?.notify(NOTIFICATION_ID, notification)
    }

    private fun updateMediaSession(
        title: String,
        artist: String,
        album: String,
        isPlaying: Boolean,
        positionMs: Long,
        durationMs: Long,
        speed: Float,
        artwork: Bitmap,
        artKey: String
    ) {
        val session = mediaSession ?: return
        val metaKey = "$artKey|$title|$artist|$album|$durationMs"
        if (cachedMetadataKey != metaKey) {
            cachedMetadataKey = metaKey
            val metadata = MediaMetadata.Builder()
                .putString(MediaMetadata.METADATA_KEY_TITLE, title)
                .putString(MediaMetadata.METADATA_KEY_ARTIST, artist)
                .putString(MediaMetadata.METADATA_KEY_ALBUM, album)
                .putLong(MediaMetadata.METADATA_KEY_DURATION, durationMs.coerceAtLeast(0L))
                .putBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART, artwork)
                .putBitmap(MediaMetadata.METADATA_KEY_ART, artwork)
                .build()
            session.setMetadata(metadata)
        }

        val actions = PlaybackState.ACTION_PLAY or
            PlaybackState.ACTION_PAUSE or
            PlaybackState.ACTION_PLAY_PAUSE or
            PlaybackState.ACTION_SKIP_TO_NEXT or
            PlaybackState.ACTION_SKIP_TO_PREVIOUS or
            PlaybackState.ACTION_SEEK_TO or
            PlaybackState.ACTION_REWIND or
            PlaybackState.ACTION_FAST_FORWARD or
            PlaybackState.ACTION_STOP

        val rewind5Action = PlaybackState.CustomAction.Builder(
            CUSTOM_ACTION_REWIND_5,
            "Rewind 5s",
            R.drawable.ic_replay_5
        ).build()

        val forward5Action = PlaybackState.CustomAction.Builder(
            CUSTOM_ACTION_FORWARD_5,
            "Forward 5s",
            R.drawable.ic_forward_5
        ).build()

        val pbState = PlaybackState.Builder()
            .setActions(actions)
            .addCustomAction(rewind5Action)
            .addCustomAction(forward5Action)
            .setState(
                if (isPlaying) PlaybackState.STATE_PLAYING else PlaybackState.STATE_PAUSED,
                positionMs.coerceAtLeast(0L),
                if (isPlaying) speed.coerceIn(0.25f, 3.0f) else 0f,
                SystemClock.elapsedRealtime()
            )
            .build()

        session.setPlaybackState(pbState)
        session.isActive = true
    }

    private fun buildMediaNotification(
        title: String,
        artist: String,
        isPlaying: Boolean,
        artwork: Bitmap
    ): Notification {
        val openAppIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val openPending = PendingIntent.getActivity(
            this,
            0,
            openAppIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val rewindAction = Notification.Action.Builder(
            Icon.createWithResource(this, R.drawable.ic_replay_5),
            "Rewind 5s",
            actionPendingIntent(ACTION_REWIND_5, 4)
        ).build()

        val prevAction = Notification.Action.Builder(
            Icon.createWithResource(this, R.drawable.ic_media_prev),
            "Previous",
            actionPendingIntent(ACTION_PREV, 1)
        ).build()

        val playPauseAction = Notification.Action.Builder(
            Icon.createWithResource(
                this,
                if (isPlaying) R.drawable.ic_media_pause else R.drawable.ic_media_play
            ),
            if (isPlaying) "Pause" else "Play",
            actionPendingIntent(ACTION_PLAY_PAUSE, 2)
        ).build()

        val nextAction = Notification.Action.Builder(
            Icon.createWithResource(this, R.drawable.ic_media_next),
            "Next",
            actionPendingIntent(ACTION_NEXT, 3)
        ).build()

        val forwardAction = Notification.Action.Builder(
            Icon.createWithResource(this, R.drawable.ic_forward_5),
            "Forward 5s",
            actionPendingIntent(ACTION_FORWARD_5, 5)
        ).build()

        val mediaStyle = Notification.MediaStyle()
            .setShowActionsInCompactView(1, 2, 3)
        mediaSession?.sessionToken?.let { mediaStyle.setMediaSession(it) }

        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(this, CHANNEL_ID)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this)
        }

        return builder
            .setSmallIcon(R.drawable.ic_notification_music)
            .setLargeIcon(artwork)
            .setContentTitle(title)
            .setContentText(artist)
            .setContentIntent(openPending)
            .setOngoing(isPlaying)
            .setOnlyAlertOnce(true)
            .setVisibility(Notification.VISIBILITY_PUBLIC)
            .setCategory(Notification.CATEGORY_TRANSPORT)
            .setStyle(mediaStyle)
            .addAction(rewindAction)
            .addAction(prevAction)
            .addAction(playPauseAction)
            .addAction(nextAction)
            .addAction(forwardAction)
            .build()
    }

    private fun resolveArtwork(song: Song?): Bitmap {
        val key = song?.let { "${it.id}|${it.albumArtUri}|${it.filePath}|${it.fallbackArtRes}" } ?: "default"
        if (key == cachedArtKey && cachedArtBitmap != null) {
            return cachedArtBitmap!!
        }

        val loaded: Bitmap? = song?.let { s ->
            // 1. Custom or MediaStore album art URI
            s.albumArtUri?.let { uriStr ->
                decodeScaledUri(Uri.parse(uriStr))
            }
                // 2. Bundled drawable artwork (avoids invoking native retriever on demo tracks)
                ?: s.fallbackArtRes?.let { resId ->
                    decodeScaledResource(resId)
                }
                // 3. Embedded artwork inside local audio file (only when container actually has a cover tag)
                ?: s.filePath?.let { path ->
                    decodeEmbeddedArt(path)
                }
        }

        val result = loaded ?: getFallbackArtBitmap()
        cachedArtKey = key
        cachedArtBitmap = result
        return result
    }

    private fun decodeScaledUri(uri: Uri): Bitmap? {
        return runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            contentResolver.openInputStream(uri)?.use { input ->
                BitmapFactory.decodeStream(input, null, bounds)
            }
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
            val opts = BitmapFactory.Options().apply {
                inSampleSize = computeSampleSize(bounds.outWidth, bounds.outHeight, MAX_ART_PX)
            }
            contentResolver.openInputStream(uri)?.use { input ->
                BitmapFactory.decodeStream(input, null, opts)
            }
        }.getOrNull()
    }

    private fun decodeEmbeddedArt(filePath: String): Bitmap? {
        val file = java.io.File(filePath)
        if (!file.exists() || !file.canRead() || file.length() < 128L) return null
        if (!hasEmbeddedArtworkTag(file)) return null

        val retriever = MediaMetadataRetriever()
        return runCatching {
            retriever.setDataSource(filePath)
            val bytes = retriever.embeddedPicture ?: return null
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
            val opts = BitmapFactory.Options().apply {
                inSampleSize = computeSampleSize(bounds.outWidth, bounds.outHeight, MAX_ART_PX)
            }
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, opts)
        }.getOrNull().also {
            runCatching { retriever.release() }
        }
    }

    /**
     * Lightweight header check to avoid triggering noisy native E/MediaMetadataRetrieverJNI
     * errors when calling getEmbeddedPicture() on WAVs or tracks without embedded cover art.
     */
    private fun hasEmbeddedArtworkTag(file: java.io.File): Boolean {
        val ext = file.extension.lowercase()
        if (ext in UNSUPPORTED_ART_EXTENSIONS) return false
        return runCatching {
            java.io.FileInputStream(file).use { input ->
                when (ext) {
                    "mp3" -> {
                        val hdr = ByteArray(10)
                        if (input.read(hdr) != 10) return@use false
                        if (hdr[0] != 'I'.code.toByte() || hdr[1] != 'D'.code.toByte() || hdr[2] != '3'.code.toByte()) {
                            return@use false
                        }
                        val majorVersion = hdr[3].toInt() and 0xFF
                        // Syncsafe ID3v2 tag size
                        val tagSize = ((hdr[6].toInt() and 0x7F) shl 21) or
                            ((hdr[7].toInt() and 0x7F) shl 14) or
                            ((hdr[8].toInt() and 0x7F) shl 7) or
                            (hdr[9].toInt() and 0x7F)
                        val scanLen = minOf(tagSize, 128 * 1024).coerceAtLeast(0)
                        if (scanLen < 4) return@use false
                        val tagBytes = ByteArray(scanLen)
                        val read = input.read(tagBytes)
                        if (read < 4) return@use false
                        val needle = if (majorVersion == 2) "PIC".toByteArray(Charsets.US_ASCII)
                        else "APIC".toByteArray(Charsets.US_ASCII)
                        containsBytes(tagBytes, read, needle)
                    }
                    "m4a", "mp4", "aac" -> {
                        val buf = ByteArray(minOf(file.length(), 128L * 1024L).toInt())
                        val read = input.read(buf)
                        read >= 4 && containsBytes(buf, read, "covr".toByteArray(Charsets.US_ASCII))
                    }
                    "flac" -> {
                        val hdr = ByteArray(4)
                        if (input.read(hdr) != 4 ||
                            String(hdr, Charsets.US_ASCII) != "fLaC"
                        ) return@use false
                        // Walk FLAC metadata blocks looking for type 6 (PICTURE)
                        var last = false
                        var blocks = 0
                        while (!last && blocks < 16) {
                            val bh = ByteArray(4)
                            if (input.read(bh) != 4) break
                            val typeByte = bh[0].toInt() and 0xFF
                            last = (typeByte and 0x80) != 0
                            val blockType = typeByte and 0x7F
                            if (blockType == 6) return@use true
                            val len = ((bh[1].toInt() and 0xFF) shl 16) or
                                ((bh[2].toInt() and 0xFF) shl 8) or
                                (bh[3].toInt() and 0xFF)
                            if (len <= 0 || input.skip(len.toLong()) < len.toLong()) break
                            blocks++
                        }
                        false
                    }
                    "ogg", "opus" -> {
                        val buf = ByteArray(minOf(file.length(), 64L * 1024L).toInt())
                        val read = input.read(buf)
                        read >= 22 && containsBytes(buf, read, "METADATA_BLOCK_PICTURE".toByteArray(Charsets.US_ASCII))
                    }
                    else -> false
                }
            }
        }.getOrDefault(false)
    }

    private fun containsBytes(haystack: ByteArray, length: Int, needle: ByteArray): Boolean {
        val limit = length - needle.size
        if (limit < 0) return false
        outer@ for (i in 0..limit) {
            for (j in needle.indices) {
                if (haystack[i + j] != needle[j]) continue@outer
            }
            return true
        }
        return false
    }

    private fun decodeScaledResource(resId: Int): Bitmap? {
        return runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeResource(resources, resId, bounds)
            val opts = BitmapFactory.Options().apply {
                inSampleSize = computeSampleSize(bounds.outWidth, bounds.outHeight, MAX_ART_PX)
            }
            BitmapFactory.decodeResource(resources, resId, opts)
        }.getOrNull()
    }

    private fun computeSampleSize(width: Int, height: Int, maxDim: Int): Int {
        var sample = 1
        while (width / sample > maxDim * 2 || height / sample > maxDim * 2) {
            sample *= 2
        }
        return sample
    }

    private fun getFallbackArtBitmap(): Bitmap {
        fallbackArtBitmap?.let { return it }
        val size = 384
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        canvas.drawColor(Color.parseColor("#2A2D34"))
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#545B66")
            style = Paint.Style.FILL
        }
        // Clean centered music note silhouette
        val notePath = Path().apply {
            addCircle(size * 0.42f, size * 0.66f, size * 0.11f, Path.Direction.CW)
            addRect(size * 0.49f, size * 0.22f, size * 0.56f, size * 0.66f, Path.Direction.CW)
            addRect(size * 0.49f, size * 0.22f, size * 0.72f, size * 0.31f, Path.Direction.CW)
        }
        canvas.drawPath(notePath, paint)
        fallbackArtBitmap = bmp
        return bmp
    }

    private fun getPlayerController(): MusicPlayerController? {
        return (application as? com.example.SonicWaveApplication)?.container?.playerController
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        mediaSession?.isActive = false
        mediaSession?.release()
        mediaSession = null
        stopForeground(STOP_FOREGROUND_REMOVE)
        super.onDestroy()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "SonicWave Playback",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Media playback controls with 5s rewind and forward"
                setShowBadge(false)
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager?.createNotificationChannel(channel)
        }
    }

    private fun actionPendingIntent(action: String, reqCode: Int): PendingIntent {
        val intent = Intent(this, PlaybackService::class.java).apply { this.action = action }
        return PendingIntent.getService(
            this,
            reqCode,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
    }

    companion object {
        private const val CHANNEL_ID = "sonicwave_media_channel"
        private const val NOTIFICATION_ID = 1001
        private const val MAX_ART_PX = 512
        private val UNSUPPORTED_ART_EXTENSIONS = setOf("wav", "pcm", "raw", "amr", "mid", "midi", "3gp")
        const val SEEK_STEP_MS = 5_000L

        const val CUSTOM_ACTION_REWIND_5 = "com.aistudio.sonicwave.CUSTOM_REWIND_5"
        const val CUSTOM_ACTION_FORWARD_5 = "com.aistudio.sonicwave.CUSTOM_FORWARD_5"

        const val ACTION_UPDATE = "com.aistudio.sonicwave.ACTION_UPDATE"
        const val ACTION_PLAY_PAUSE = "com.aistudio.sonicwave.ACTION_PLAY_PAUSE"
        const val ACTION_NEXT = "com.aistudio.sonicwave.ACTION_NEXT"
        const val ACTION_PREV = "com.aistudio.sonicwave.ACTION_PREV"
        const val ACTION_REWIND_5 = "com.aistudio.sonicwave.ACTION_REWIND_5"
        const val ACTION_FORWARD_5 = "com.aistudio.sonicwave.ACTION_FORWARD_5"
        const val ACTION_STOP = "com.aistudio.sonicwave.ACTION_STOP"

        const val EXTRA_TITLE = "extra_title"
        const val EXTRA_ARTIST = "extra_artist"
        const val EXTRA_ALBUM = "extra_album"
        const val EXTRA_PLAYING = "extra_playing"
        const val EXTRA_POSITION_MS = "extra_position_ms"
        const val EXTRA_DURATION_MS = "extra_duration_ms"
        const val EXTRA_SPEED = "extra_speed"

        fun updateNotification(
            context: Context,
            title: String,
            artist: String,
            isPlaying: Boolean,
            album: String = "SonicWave",
            positionMs: Long = 0L,
            durationMs: Long = 0L,
            speed: Float = 1f
        ) {
            runCatching {
                val intent = Intent(context, PlaybackService::class.java).apply {
                    action = ACTION_UPDATE
                    putExtra(EXTRA_TITLE, title)
                    putExtra(EXTRA_ARTIST, artist)
                    putExtra(EXTRA_ALBUM, album)
                    putExtra(EXTRA_PLAYING, isPlaying)
                    putExtra(EXTRA_POSITION_MS, positionMs)
                    putExtra(EXTRA_DURATION_MS, durationMs)
                    putExtra(EXTRA_SPEED, speed)
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    context.startForegroundService(intent)
                } else {
                    context.startService(intent)
                }
            }
        }

        fun stopService(context: Context) {
            runCatching {
                context.stopService(Intent(context, PlaybackService::class.java))
            }
        }
    }
}
