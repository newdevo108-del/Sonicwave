package com.example.data.repository

import android.content.Context
import android.net.Uri
import com.example.R
import com.example.data.model.Song
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.math.tanh
import kotlin.random.Random

/**
 * Generates CD-quality 44.1 kHz, 16-bit Stereo PCM WAV tracks with wide harmonic bandwidth
 * (35 Hz sub-bass up to 16 kHz airy shimmer), stereo chorus detuning, gentle analog soft-knee
 * saturation (tanh), and TPDF dithering so all 10 EQ bands (31Hz..16kHz), Bass Boost,
 * Virtualizer, Reverb, and L/R Balance sound genuinely crisp and studio-clean.
 */
class DemoAudioSynthesizer(private val context: Context) {

    private data class TrackSpec(
        val id: Long,
        val fileName: String,
        val title: String,
        val artist: String,
        val album: String,
        val artRes: Int,
        val durationSec: Int,
        val chordProgressionHz: List<DoubleArray>,
        val bassRootHz: Double,
        val melodyHz: DoubleArray
    )

    private val specs = listOf(
        TrackSpec(
            id = -1001L,
            fileName = "midnight_horizon_hq44.wav",
            title = "Midnight Horizon",
            artist = "Aarav & Mira",
            album = "Twilight Sessions",
            artRes = R.drawable.img_album_midnight_1798529248210,
            durationSec = 24,
            chordProgressionHz = listOf(
                doubleArrayOf(220.00, 261.63, 329.63, 392.00), // Am7
                doubleArrayOf(174.61, 220.00, 261.63, 329.63), // Fmaj7
                doubleArrayOf(196.00, 246.94, 293.66, 392.00), // Gadd9
                doubleArrayOf(164.81, 196.00, 246.94, 329.63)  // Em7
            ),
            bassRootHz = 55.0,
            melodyHz = doubleArrayOf(659.25, 783.99, 880.00, 783.99, 659.25, 587.33, 523.25, 659.25)
        ),
        TrackSpec(
            id = -1002L,
            fileName = "neon_echoes_hq44.wav",
            title = "Neon Echoes",
            artist = "Synth Harbor",
            album = "Emerald Pulse",
            artRes = R.drawable.img_album_neon_echo_1798529247176,
            durationSec = 20,
            chordProgressionHz = listOf(
                doubleArrayOf(130.81, 261.63, 311.13, 392.00), // Cm
                doubleArrayOf(103.83, 207.65, 261.63, 311.13), // Ab
                doubleArrayOf(116.54, 233.08, 293.66, 349.23), // Bb
                doubleArrayOf(98.00, 196.00, 233.08, 293.66)   // Gm
            ),
            bassRootHz = 65.41,
            melodyHz = doubleArrayOf(523.25, 622.25, 783.99, 932.33, 783.99, 622.25, 698.46, 523.25)
        ),
        TrackSpec(
            id = -1003L,
            fileName = "warm_tubes_hq44.wav",
            title = "Warm Vacuum Tubes",
            artist = "Studio Collective",
            album = "Analog Sessions",
            artRes = R.drawable.img_album_acoustic_1798529247874,
            durationSec = 22,
            chordProgressionHz = listOf(
                doubleArrayOf(146.83, 293.66, 369.99, 440.00), // D
                doubleArrayOf(123.47, 246.94, 293.66, 369.99), // Bm
                doubleArrayOf(98.00, 196.00, 246.94, 293.66),  // G
                doubleArrayOf(110.00, 220.00, 277.18, 329.63)  // A
            ),
            bassRootHz = 73.42,
            melodyHz = doubleArrayOf(587.33, 739.99, 880.00, 739.99, 659.25, 587.33, 493.88, 659.25)
        )
    )

    suspend fun ensureDemoTracks(): List<Song> = withContext(Dispatchers.IO) {
        val dir = File(context.filesDir, "demo_tracks").apply { mkdirs() }
        val activeNames = specs.map { it.fileName }.toMutableSet()
        val stemFullName = "tu_hi_bata_full.m4a"
        val stemVocalsName = "tu_hi_bata_vocals.m4a"
        val stemInstName = "tu_hi_bata_instrumental.m4a"
        activeNames.add(stemFullName)
        activeNames.add(stemVocalsName)
        activeNames.add(stemInstName)

        // Remove older unused demo files if present
        dir.listFiles()?.forEach { f ->
            if (f.name !in activeNames) runCatching { f.delete() }
        }

        val songs = mutableListOf<Song>()

        // Copy bundled studio-stem example song ("Tu Hi Bata — Ardaas, Raahi")
        val fullFile = File(dir, stemFullName)
        val vocalsFile = File(dir, stemVocalsName)
        val instFile = File(dir, stemInstName)
        val stemsReady = runCatching {
            copyAssetIfMissing("stems/$stemFullName", fullFile)
            copyAssetIfMissing("stems/$stemVocalsName", vocalsFile)
            copyAssetIfMissing("stems/$stemInstName", instFile)
            fullFile.exists() && fullFile.length() > 1024L
        }.getOrDefault(false)

        if (stemsReady) {
            songs.add(
                Song(
                    id = -1004L,
                    title = "Tu Hi Bata",
                    artist = "Ardaas, Raahi",
                    album = "Tu Hi Bata (Stems)",
                    folderName = "Studio Stems",
                    folderPath = dir.absolutePath,
                    uriString = Uri.fromFile(fullFile).toString(),
                    durationMs = 140_000L,
                    albumArtUri = null,
                    fallbackArtRes = R.drawable.img_album_midnight_1798529248210,
                    isDemoTrack = true,
                    dateAdded = 0L,
                    sizeBytes = fullFile.length(),
                    filePath = fullFile.absolutePath,
                    vocalsFilePath = vocalsFile.takeIf { it.exists() }?.absolutePath,
                    instrumentalFilePath = instFile.takeIf { it.exists() }?.absolutePath
                )
            )
        }

        specs.forEach { spec ->
            val file = File(dir, spec.fileName)
            if (!file.exists() || file.length() < 44L) {
                writeHiFiStereoWav(file, spec)
            }
            songs.add(
                Song(
                    id = spec.id,
                    title = spec.title,
                    artist = spec.artist,
                    album = spec.album,
                    folderName = "Bundled Hi-Fi",
                    folderPath = dir.absolutePath,
                    uriString = Uri.fromFile(file).toString(),
                    durationMs = spec.durationSec * 1000L,
                    albumArtUri = null,
                    fallbackArtRes = spec.artRes,
                    isDemoTrack = true,
                    dateAdded = 0L,
                    sizeBytes = file.length(),
                    filePath = file.absolutePath
                )
            )
        }
        songs
    }

    private fun copyAssetIfMissing(assetPath: String, destFile: File) {
        if (destFile.exists() && destFile.length() > 1024L) return
        context.assets.open(assetPath).use { input ->
            FileOutputStream(destFile).use { output ->
                input.copyTo(output)
            }
        }
    }

    private fun writeHiFiStereoWav(file: File, spec: TrackSpec) {
        val sampleRate = 44100 // CD-grade full 20 Hz - 20 kHz bandwidth
        val channels = 2
        val bitsPerSample = 16
        val totalSamples = sampleRate * spec.durationSec
        val dataSize = totalSamples * channels * (bitsPerSample / 8)
        val byteRate = sampleRate * channels * (bitsPerSample / 8)
        val blockAlign = channels * (bitsPerSample / 8)

        val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN).apply {
            put("RIFF".toByteArray(Charsets.US_ASCII))
            putInt(36 + dataSize)
            put("WAVE".toByteArray(Charsets.US_ASCII))
            put("fmt ".toByteArray(Charsets.US_ASCII))
            putInt(16)
            putShort(1.toShort())
            putShort(channels.toShort())
            putInt(sampleRate)
            putInt(byteRate)
            putShort(blockAlign.toShort())
            putShort(bitsPerSample.toShort())
            put("data".toByteArray(Charsets.US_ASCII))
            putInt(dataSize)
        }

        val chunkSamples = 4096
        val pcmBuffer = ByteBuffer.allocate(chunkSamples * channels * 2).order(ByteOrder.LITTLE_ENDIAN)
        val chordSamples = totalSamples / spec.chordProgressionHz.size
        val noteSamples = sampleRate / 2 // 120 BPM eighth-note sparkle arpeggio
        val rng = Random(spec.id)

        FileOutputStream(file).use { out ->
            out.write(header.array())
            var sampleIdx = 0
            while (sampleIdx < totalSamples) {
                pcmBuffer.clear()
                val end = minOf(sampleIdx + chunkSamples, totalSamples)
                for (i in sampleIdx until end) {
                    val t = i.toDouble() / sampleRate.toDouble()
                    val chordIdx = (i / chordSamples).coerceAtMost(spec.chordProgressionHz.lastIndex)
                    val chord = spec.chordProgressionHz[chordIdx]
                    val chordPos = (i % chordSamples).toDouble() / chordSamples.toDouble()
                    val padEnv = sin(chordPos * PI).coerceIn(0.0, 1.0)
                    val fade = when {
                        i < sampleRate / 2 -> i / (sampleRate / 2.0)
                        i > totalSamples - sampleRate -> (totalSamples - i) / sampleRate.toDouble()
                        else -> 1.0
                    }

                    // Warm stereo-wide sub-bass + harmonic punch (31Hz, 62Hz, 125Hz bands)
                    val beatPos = (t * 2.0) % 1.0
                    val kickEnv = exp(-beatPos * 9.0)
                    val subKick = sin(2.0 * PI * (48.0 + 70.0 * exp(-beatPos * 28.0)) * t) * 0.22 * kickEnv
                    val bassFundamental = sin(2.0 * PI * spec.bassRootHz * t) * 0.16
                    val bassHarmonic = sin(2.0 * PI * (spec.bassRootHz * 2.0) * t) * 0.08
                    val bassPresence = sin(2.0 * PI * (spec.bassRootHz * 3.0) * t) * 0.03
                    val bass = subKick + bassFundamental + bassHarmonic + bassPresence

                    // Lush analog Rhodes-style chorus chord pad (250Hz..2kHz bands)
                    var padL = 0.0
                    var padR = 0.0
                    val detune = 0.0032
                    for (v in chord.indices) {
                        val f = chord[v]
                        val spread = v.toDouble() / chord.lastIndex.coerceAtLeast(1)
                        val leftOsc = sin(2.0 * PI * f * (1.0 - detune) * t) +
                            0.25 * sin(2.0 * PI * f * 2.0 * (1.0 - detune) * t) +
                            0.08 * sin(2.0 * PI * f * 3.0 * t)
                        val rightOsc = sin(2.0 * PI * f * (1.0 + detune) * t) +
                            0.25 * sin(2.0 * PI * f * 2.0 * (1.0 + detune) * t) +
                            0.08 * sin(2.0 * PI * f * 3.0 * t)
                        padL += leftOsc * (0.105 * (1.0 - 0.35 * spread)) * padEnv
                        padR += rightOsc * (0.105 * (0.65 + 0.35 * spread)) * padEnv
                    }

                    // Crisp plucked electric piano / acoustic melody (1kHz..8kHz bands)
                    val noteIdx = (i / noteSamples) % spec.melodyHz.size
                    val notePos = (i % noteSamples).toDouble() / sampleRate.toDouble()
                    val pluckEnv = exp(-notePos * 5.2) * (1.0 - exp(-notePos * 140.0))
                    val mf = spec.melodyHz[noteIdx]
                    val melodyCore = (
                        sin(2.0 * PI * mf * t) * 0.65 +
                            sin(2.0 * PI * mf * 2.0 * t) * 0.22 +
                            sin(2.0 * PI * mf * 4.0 * t) * 0.08
                        ) * pluckEnv * 0.14
                    val melPan = 0.5 + 0.32 * sin(2.0 * PI * 0.33 * t)

                    // Silky high-frequency air / shaker shimmer (8kHz..16kHz bands)
                    val hatPos = (t * 4.0) % 1.0
                    val hatEnv = exp(-hatPos * 38.0) * 0.022
                    val airL = (rng.nextDouble() - 0.5) * hatEnv + sin(2.0 * PI * 11200.0 * t) * 0.004 * padEnv
                    val airR = (rng.nextDouble() - 0.5) * hatEnv + sin(2.0 * PI * 13800.0 * t) * 0.004 * padEnv

                    // Gentle analog soft-knee saturation (tanh) prevents harsh peaks while adding warmth
                    val rawL = (bass + padL + melodyCore * (1.0 - melPan) + airL) * fade
                    val rawR = (bass + padR + melodyCore * melPan + airR) * fade
                    val satL = tanh(rawL * 1.15) / tanh(1.15)
                    val satR = tanh(rawR * 1.15) / tanh(1.15)

                    // TPDF triangular dithering before 16-bit quantization eliminates low-level noise floor
                    val ditherL = (rng.nextDouble() - rng.nextDouble()) * (1.0 / 32768.0)
                    val ditherR = (rng.nextDouble() - rng.nextDouble()) * (1.0 / 32768.0)
                    val leftShort = ((satL + ditherL).coerceIn(-0.98, 0.98) * Short.MAX_VALUE).toInt().toShort()
                    val rightShort = ((satR + ditherR).coerceIn(-0.98, 0.98) * Short.MAX_VALUE).toInt().toShort()

                    pcmBuffer.putShort(leftShort)
                    pcmBuffer.putShort(rightShort)
                }
                out.write(pcmBuffer.array(), 0, pcmBuffer.position())
                sampleIdx = end
            }
        }
    }
}
