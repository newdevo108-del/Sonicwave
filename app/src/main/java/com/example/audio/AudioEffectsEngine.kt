package com.example.audio

import android.content.ContentValues
import android.content.Context
import android.media.RingtoneManager
import android.media.audiofx.BassBoost
import android.media.audiofx.DynamicsProcessing
import android.media.audiofx.Equalizer
import android.media.audiofx.LoudnessEnhancer
import android.media.audiofx.PresetReverb
import android.media.audiofx.Virtualizer
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.provider.Settings
import com.example.data.model.AudioEffectsState
import com.example.data.model.AudioOutputRoute
import com.example.data.model.EqConstants
import com.example.data.model.Song
import java.io.File
import kotlin.math.abs

/**
 * Route-aware audiophile Android audio effects engine:
 * - API 28+: 32-bit float DynamicsProcessing with true 10-band EQ (31Hz..16kHz),
 *   dynamic auto-headroom preamp compensation, and stereo-linked true-peak Limiter.
 * - Dynamically tunes headroom & limiter ceiling for Bluetooth A2DP/LDAC/AAC codecs
 *   (-1.2 dBFS inter-sample guard), Wired Headsets & USB DACs (-0.8 dBFS clean path),
 *   and Phone Speakers (-0.5 dBFS + gentle sub-bass excursion protection).
 */
class AudioEffectsEngine {

    private var sessionId: Int = 0
    private var activeRoute: AudioOutputRoute = AudioOutputRoute.SPEAKER
    private var dynamicsProcessing: DynamicsProcessing? = null
    private var legacyEqualizer: Equalizer? = null
    private var bassBoost: BassBoost? = null
    private var virtualizer: Virtualizer? = null
    private var presetReverb: PresetReverb? = null
    private var loudnessEnhancer: LoudnessEnhancer? = null

    val isTrue10BandDspActive: Boolean
        get() = dynamicsProcessing != null

    fun attachToSession(newSessionId: Int, state: AudioEffectsState, route: AudioOutputRoute) {
        if (newSessionId == 0) return
        activeRoute = route
        if (newSessionId != sessionId) {
            release()
            sessionId = newSessionId

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                dynamicsProcessing = runCatching {
                    val config = DynamicsProcessing.Config.Builder(
                        DynamicsProcessing.VARIANT_FAVOR_FREQUENCY_RESOLUTION,
                        2, // stereo
                        false, 0,
                        false, 0,
                        true, 10, // true 10-band post-EQ
                        true      // transparent anti-clip output limiter
                    ).build()
                    DynamicsProcessing(0, sessionId, config).apply {
                        enabled = true
                    }
                }.getOrNull()
            }

            if (dynamicsProcessing == null) {
                legacyEqualizer = runCatching { Equalizer(0, sessionId) }.getOrNull()
            }

            bassBoost = runCatching { BassBoost(0, sessionId) }.getOrNull()
            virtualizer = runCatching { Virtualizer(0, sessionId) }.getOrNull()
            presetReverb = runCatching { PresetReverb(0, sessionId) }.getOrNull()
            loudnessEnhancer = runCatching { LoudnessEnhancer(sessionId) }.getOrNull()
        }
        applyState(state, route)
    }

    fun applyState(state: AudioEffectsState, route: AudioOutputRoute = activeRoute) {
        activeRoute = route
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && dynamicsProcessing != null) {
            applyDynamicsProcessing(state, route)
        } else {
            applyLegacyEqualizer(state, route)
        }
        applyBassBoost(state, route)
        applyVirtualizer(state, route)
        applyReverb(state)
        applyAmplifier(state, route)
    }

    private fun applyDynamicsProcessing(state: AudioEffectsState, route: AudioOutputRoute) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return
        val dp = dynamicsProcessing ?: return
        runCatching {
            val routeOpt = state.autoRouteOptimizationEnabled
            dp.enabled = state.eqEnabled || state.antiClipLimiterEnabled || routeOpt

            val postEq = DynamicsProcessing.Eq(true, state.eqEnabled || routeOpt, 10)
            val freqs = EqConstants.BAND_FREQUENCIES_HZ
            var maxBoostDb = 0f

            for (i in 0 until 10) {
                val cutoffHz = if (i < 9) {
                    kotlin.math.sqrt(freqs[i].toDouble() * freqs[i + 1].toDouble()).toFloat()
                } else {
                    20000f
                }
                val baseGain = if (state.eqEnabled) {
                    state.bandLevelsDb.getOrElse(i) { 0f }.coerceIn(-12f, 12f)
                } else 0f

                // Subtle acoustic compensation when Auto Headphone/Bluetooth Tuning is enabled:
                // - Speaker: gently roll back ultra-sub (31Hz/62Hz) to prevent micro-speaker rattle
                // - Bluetooth HD: tiny +0.6dB airy sparkle at 16kHz compensates lossy SBC/AAC roll-off
                // - Wired Headset & USB DAC: keep bit-faithful linear response
                val routeAdj = if (!routeOpt) 0f else when (route) {
                    AudioOutputRoute.SPEAKER -> when (i) {
                        0 -> -2.5f // prevents micro-speaker rattle
                        1 -> -1.2f
                        7 -> 0.6f  // crisp vocal/instrument clarity on small speakers
                        else -> 0f
                    }
                    AudioOutputRoute.BLUETOOTH -> when (i) {
                        0 -> 0.8f  // deep tight sub weight for TWS/over-ear drivers
                        1 -> 0.4f
                        3 -> -0.3f // clears subtle lower-mid boxiness
                        9 -> 0.7f  // restores airy detail lost in SBC/AAC compression
                        else -> 0f
                    }
                    AudioOutputRoute.WIRED_HEADSET -> 0f
                    AudioOutputRoute.USB_DAC -> 0f
                }

                val finalGain = (baseGain + routeAdj).coerceIn(-12f, 12f)
                if (finalGain > maxBoostDb) maxBoostDb = finalGain
                postEq.setBand(i, DynamicsProcessing.EqBand(true, cutoffHz, finalGain))
            }
            dp.setPostEqAllChannelsTo(postEq)

            // Extra 0.8 dB inter-sample headroom specifically for Bluetooth lossy codecs
            val eqHeadroom = if ((state.eqEnabled || routeOpt) && maxBoostDb > 0.8f) {
                -(maxBoostDb * 0.60f).coerceAtMost(6.0f)
            } else 0f
            val bassHeadroom = if (state.bassBoostEnabled && state.bassBoostStrength > 0.15f) {
                -(state.bassBoostStrength * 2.0f)
            } else 0f
            val btHeadroom = if (routeOpt && route == AudioOutputRoute.BLUETOOTH) -0.8f else 0f
            val inputGainDb = if (state.antiClipLimiterEnabled) {
                (eqHeadroom + bassHeadroom + btHeadroom).coerceIn(-9.0f, 0f)
            } else 0f
            dp.setInputGainAllChannelsTo(inputGainDb)

            // Musical stereo-linked true-peak limiter (gentle 6:1 ratio prevents pumping):
            val thresholdDb = if (routeOpt) route.limiterThresholdDb else -0.5f
            val limiter = DynamicsProcessing.Limiter(
                true,
                state.antiClipLimiterEnabled,
                0,     // stereo-linked group preserves exact L/R soundstage
                1.5f,  // catches transients cleanly without harshness
                85.0f, // smooth transparent release
                6.0f,  // musical mastering-style ratio
                thresholdDb,
                0.0f
            )
            dp.setLimiterAllChannelsTo(limiter)
        }
    }

    private fun applyLegacyEqualizer(state: AudioEffectsState, route: AudioOutputRoute) {
        val eq = legacyEqualizer ?: return
        runCatching {
            eq.enabled = state.eqEnabled
            if (!state.eqEnabled) return@runCatching
            val numBands = eq.numberOfBands.toInt()
            val range = eq.bandLevelRange
            val minMb = range[0].toFloat()
            val maxMb = range[1].toFloat()

            for (band in 0 until numBands) {
                val centerFreqHz = eq.getCenterFreq(band.toShort()) / 1000f
                val interpolatedDb = interpolateUiBands(centerFreqHz, state.bandLevelsDb)
                val speakerAdj = if (state.autoRouteOptimizationEnabled &&
                    route == AudioOutputRoute.SPEAKER && centerFreqHz < 80f
                ) -1.5f else 0f
                val normalized = ((interpolatedDb + speakerAdj) / 12f).coerceIn(-1f, 1f)
                val targetMb = if (normalized >= 0f) {
                    (normalized * maxMb).toInt().toShort()
                } else {
                    (abs(normalized) * minMb).toInt().toShort()
                }
                eq.setBandLevel(band.toShort(), targetMb)
            }
        }
    }

    private fun interpolateUiBands(freqHz: Float, uiBandsDb: List<Float>): Float {
        if (uiBandsDb.size != 10) return 0f
        val freqs = EqConstants.BAND_FREQUENCIES_HZ
        if (freqHz <= freqs.first()) return uiBandsDb.first()
        if (freqHz >= freqs.last()) return uiBandsDb.last()
        for (i in 0 until freqs.lastIndex) {
            val f0 = freqs[i].toFloat()
            val f1 = freqs[i + 1].toFloat()
            if (freqHz in f0..f1) {
                val ratio = (freqHz - f0) / (f1 - f0)
                return uiBandsDb[i] + (uiBandsDb[i + 1] - uiBandsDb[i]) * ratio
            }
        }
        return 0f
    }

    private fun applyBassBoost(state: AudioEffectsState, route: AudioOutputRoute) {
        val bb = bassBoost ?: return
        runCatching {
            val raw = state.bassBoostStrength.coerceIn(0f, 1f)
            val musicalCurve = (raw * 0.85f + raw * raw * 0.15f).coerceIn(0f, 1f)
            // Tighter ceiling on phone speakers to avoid rattle; full deep punch on headphones & BT
            val ceiling = if (state.autoRouteOptimizationEnabled && route == AudioOutputRoute.SPEAKER) 650f else 920f
            val strength = (musicalCurve * ceiling).toInt().toShort()
            bb.enabled = state.bassBoostEnabled && raw > 0.01f
            if (bb.strengthSupported) {
                bb.setStrength(if (bb.enabled) strength else 0)
            }
        }
    }

    private fun applyVirtualizer(state: AudioEffectsState, route: AudioOutputRoute) {
        val virt = virtualizer ?: return
        runCatching {
            val raw = state.virtualizerStrength.coerceIn(0f, 1f)
            // Headphones/BT handle stereo widening smoothly; gentle limit keeps vocals centered & fatigue-free
            val ceiling = if (!state.autoRouteOptimizationEnabled) 850f else when (route) {
                AudioOutputRoute.BLUETOOTH, AudioOutputRoute.WIRED_HEADSET -> 720f
                AudioOutputRoute.USB_DAC -> 680f
                AudioOutputRoute.SPEAKER -> 500f
            }
            val strength = (raw * ceiling).toInt().toShort()
            virt.enabled = state.virtualizerEnabled && raw > 0.01f
            if (virt.strengthSupported) {
                virt.setStrength(if (virt.enabled) strength else 0)
            }
        }
    }

    private fun applyReverb(state: AudioEffectsState) {
        val rev = presetReverb ?: return
        runCatching {
            if (state.reverbPreset.fxValue == PresetReverb.PRESET_NONE) {
                rev.enabled = false
            } else {
                rev.preset = state.reverbPreset.fxValue
                rev.enabled = true
            }
        }
    }

    private fun applyAmplifier(state: AudioEffectsState, route: AudioOutputRoute) {
        val amp = loudnessEnhancer ?: return
        runCatching {
            val raw = state.amplifierStrength.coerceIn(0f, 1f)
            amp.enabled = state.amplifierEnabled && raw > 0.01f
            // Slightly gentler max boost on Bluetooth to keep codec compression transparent & distortion-free
            val maxGainMb = when {
                !state.antiClipLimiterEnabled -> 1400f
                state.autoRouteOptimizationEnabled && route == AudioOutputRoute.BLUETOOTH -> 850f
                else -> 1000f
            }
            val gainMb = if (amp.enabled) (raw * maxGainMb).toInt() else 0
            amp.setTargetGain(gainMb)
        }
    }

    fun release() {
        runCatching { dynamicsProcessing?.release() }
        runCatching { legacyEqualizer?.release() }
        runCatching { bassBoost?.release() }
        runCatching { virtualizer?.release() }
        runCatching { presetReverb?.release() }
        runCatching { loudnessEnhancer?.release() }
        dynamicsProcessing = null
        legacyEqualizer = null
        bassBoost = null
        virtualizer = null
        presetReverb = null
        loudnessEnhancer = null
        sessionId = 0
    }

    companion object {
        fun canWriteSettings(context: Context): Boolean {
            return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                Settings.System.canWrite(context)
            } else true
        }

        fun setAsRingtone(context: Context, song: Song): Result<String> {
            if (!canWriteSettings(context)) {
                return Result.failure(IllegalStateException("Permission required to modify system settings"))
            }
            return runCatching {
                val targetUri: Uri = if (!song.isDemoTrack) {
                    Uri.parse(song.uriString)
                } else {
                    val file = song.filePath?.let { File(it) }
                        ?: error("Audio file not available")
                    val values = ContentValues().apply {
                        put(MediaStore.MediaColumns.DISPLAY_NAME, "${song.title}.wav")
                        put(MediaStore.MediaColumns.MIME_TYPE, "audio/wav")
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                            put(MediaStore.MediaColumns.RELATIVE_PATH, "Ringtones/SonicWave")
                        }
                        put(MediaStore.Audio.Media.IS_RINGTONE, true)
                    }
                    val resolver = context.contentResolver
                    val inserted = resolver.insert(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, values)
                        ?: error("Could not register ringtone entry")
                    resolver.openOutputStream(inserted)?.use { out ->
                        file.inputStream().use { input -> input.copyTo(out) }
                    }
                    inserted
                }
                RingtoneManager.setActualDefaultRingtoneUri(
                    context,
                    RingtoneManager.TYPE_RINGTONE,
                    targetUri
                )
                "\"${song.title}\" set as ringtone"
            }
        }
    }
}
