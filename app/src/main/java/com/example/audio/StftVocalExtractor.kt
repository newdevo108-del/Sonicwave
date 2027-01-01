package com.example.audio

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * High-resolution real-time zero-allocation 2048-point Weighted Overlap-Add (WOLA) STFT
 * Dual-Direction Separator (21.5 Hz bin resolution @ 44.1 kHz, 75% overlap, hop = 512).
 *
 * Supports two complementary live modes:
 * 1. VOCALS_ONLY (Instrumental removed):
 *    Phase-coherent Wiener Mid/Side spectral subtraction + 3-tap Gaussian frequency smoothing
 *    + asymmetric temporal smoothing + frame-level vocal-activity gate + true zero floor.
 * 2. INSTRUMENTAL_ONLY (Vocals removed):
 *    Applies the complementary inverse spectral mask (1 - 0.96 * vocalMask) strictly inside the
 *    vocal band (150 Hz–8.6 kHz) while keeping 100% of bass (<150 Hz), highs (>8.6 kHz), and
 *    phase-aligned stereo Side (L - R) untouched for punchy, wide, vocal-free music.
 */
class StftVocalExtractor(sampleRate: Int) {

    enum class Mode {
        VOCALS_ONLY,
        INSTRUMENTAL_ONLY
    }

    private val window = FloatArray(FFT_SIZE)
    private val freqWeight = FloatArray(HALF_SIZE + 1)
    private val vocalFreqWeight = FloatArray(HALF_SIZE + 1)
    private val isCoreVocalBin = BooleanArray(HALF_SIZE + 1)
    private val bitRev = IntArray(FFT_SIZE)
    private val cosTable = FloatArray(HALF_SIZE)
    private val sinTable = FloatArray(HALF_SIZE)

    private val inRingL = FloatArray(FFT_SIZE)
    private val inRingR = FloatArray(FFT_SIZE)
    private val sideDelayRing = FloatArray(FFT_SIZE)
    private var inWriteIdx = 0
    private var sideDelayIdx = 0
    private var hopCounter = 0

    private val fftLr = FloatArray(FFT_SIZE)
    private val fftLi = FloatArray(FFT_SIZE)
    private val fftRr = FloatArray(FFT_SIZE)
    private val fftRi = FloatArray(FFT_SIZE)
    private val midR = FloatArray(HALF_SIZE + 1)
    private val midI = FloatArray(HALF_SIZE + 1)
    private val outRe = FloatArray(FFT_SIZE)
    private val outIm = FloatArray(FFT_SIZE)

    private val rawMask = FloatArray(HALF_SIZE + 1)
    private val freqSmoothedMask = FloatArray(HALF_SIZE + 1)
    private val smoothVocalMask = FloatArray(HALF_SIZE + 1)
    private val smoothInvMask = FloatArray(HALF_SIZE + 1)
    private var frameGate = 0f

    private val olaBuf = FloatArray(FFT_SIZE)
    private val readyOut = FloatArray(HOP_SIZE)
    private var readyReadIdx = 0
    private var lastMode: Mode = Mode.VOCALS_ONLY

    init {
        initFftTables()
        initWindow()
        updateSampleRate(sampleRate)
        smoothInvMask.fill(1f)
    }

    private fun initFftTables() {
        var bits = 0
        var n = FFT_SIZE
        while (n > 1) {
            bits++
            n = n shr 1
        }
        for (i in 0 until FFT_SIZE) {
            var x = i
            var rev = 0
            for (b in 0 until bits) {
                rev = (rev shl 1) or (x and 1)
                x = x shr 1
            }
            bitRev[i] = rev
        }
        for (k in 0 until HALF_SIZE) {
            val angle = -2.0 * PI * k / FFT_SIZE
            cosTable[k] = cos(angle).toFloat()
            sinTable[k] = sin(angle).toFloat()
        }
    }

    private fun initWindow() {
        // Periodic sqrt-Hann window gives exact COLA unity gain with 75% overlap (COLA_SCALE = 0.5)
        for (i in 0 until FFT_SIZE) {
            val hann = 0.5 * (1.0 - cos(2.0 * PI * i / FFT_SIZE))
            window[i] = sqrt(hann).toFloat()
        }
    }

    fun updateSampleRate(sampleRate: Int) {
        val sr = sampleRate.coerceAtLeast(8000).toFloat()
        val binHz = sr / FFT_SIZE.toFloat()
        for (k in 0..HALF_SIZE) {
            val hz = k * binHz
            isCoreVocalBin[k] = hz in 220f..4200f
            // Tight band strictly for INSTRUMENTAL_ONLY so bass (<150 Hz) & cymbals (>8.6 kHz) stay untouched
            freqWeight[k] = when {
                hz < 150f -> 0f
                hz < 230f -> {
                    val t = (hz - 150f) / (230f - 150f)
                    0.5f * (1f - cos(PI * t).toFloat())
                }
                hz <= 5400f -> 1f
                hz <= 8600f -> {
                    val t = (hz - 5400f) / (8600f - 5400f)
                    0.5f * (1f + cos(PI * t).toFloat())
                }
                else -> 0f
            }
            // Wide transparent band for VOCALS_ONLY preserves full original warmth (80 Hz) & airy clarity (13.5 kHz)
            vocalFreqWeight[k] = when {
                hz < 80f -> 0f
                hz < 120f -> {
                    val t = (hz - 80f) / (120f - 80f)
                    0.5f * (1f - cos(PI * t).toFloat())
                }
                hz <= 10500f -> 1f
                hz <= 13500f -> {
                    val t = (hz - 10500f) / (13500f - 10500f)
                    0.5f * (1f + cos(PI * t).toFloat())
                }
                else -> 0f
            }
        }
    }

    fun reset() {
        inRingL.fill(0f)
        inRingR.fill(0f)
        sideDelayRing.fill(0f)
        inWriteIdx = 0
        sideDelayIdx = 0
        hopCounter = 0
        olaBuf.fill(0f)
        readyOut.fill(0f)
        readyReadIdx = 0
        rawMask.fill(0f)
        freqSmoothedMask.fill(0f)
        smoothVocalMask.fill(0f)
        smoothInvMask.fill(1f)
        frameGate = 0f
    }

    /**
     * Feeds one stereo sample pair and writes the separated stereo output into [outLR]
     * (size >= 2). Uses exact FFT_SIZE group-delay alignment for the stereo Side channel
     * when running in [Mode.INSTRUMENTAL_ONLY]. Zero allocations per call.
     */
    fun processStereoSample(left: Float, right: Float, mode: Mode, outLR: FloatArray) {
        if (mode != lastMode) {
            lastMode = mode
            // Keep rings warm to avoid a click, just let masks smoothly glide to target
            if (mode == Mode.VOCALS_ONLY) {
                smoothInvMask.fill(1f)
            } else {
                smoothVocalMask.fill(0f)
            }
        }

        inRingL[inWriteIdx] = left
        inRingR[inWriteIdx] = right
        inWriteIdx = (inWriteIdx + 1) and RING_MASK

        // Phase-aligned stereo Side delay matches the exact STFT FFT_SIZE latency
        val delayedSide = sideDelayRing[sideDelayIdx]
        sideDelayRing[sideDelayIdx] = (left - right) * 0.5f
        sideDelayIdx = (sideDelayIdx + 1) and RING_MASK

        val stftMidOut = readyOut[readyReadIdx]
        readyReadIdx++
        if (readyReadIdx >= HOP_SIZE) {
            readyReadIdx = 0
        }

        hopCounter++
        if (hopCounter >= HOP_SIZE) {
            hopCounter = 0
            processFrame(mode)
        }

        if (mode == Mode.VOCALS_ONLY) {
            outLR[0] = stftMidOut
            outLR[1] = stftMidOut
        } else {
            // Reconstruct rich stereo instrumental: attenuated-vocal Mid + full stereo Side
            outLR[0] = stftMidOut + delayedSide
            outLR[1] = stftMidOut - delayedSide
        }
    }

    private fun processFrame(mode: Mode) {
        for (i in 0 until FFT_SIZE) {
            val idx = (inWriteIdx + i) and RING_MASK
            val w = window[i]
            fftLr[i] = inRingL[idx] * w
            fftLi[i] = 0f
            fftRr[i] = inRingR[idx] * w
            fftRi[i] = 0f
        }

        fftInPlace(fftLr, fftLi)
        fftInPlace(fftRr, fftRi)

        var vocalCoreEnergy = 0f
        var sideCoreEnergy = 0f

        // Pass 1: Per-bin Wiener Mid/Side spectral estimate + phase coherence
        val isVocalOnly = mode == Mode.VOCALS_ONLY
        for (k in 0..HALF_SIZE) {
            val fw = if (isVocalOnly) vocalFreqWeight[k] else freqWeight[k]
            val lr = fftLr[k]
            val li = fftLi[k]
            val rr = fftRr[k]
            val ri = fftRi[k]

            val mr = (lr + rr) * 0.5f
            val mi = (li + ri) * 0.5f
            val sr = (lr - rr) * 0.5f
            val si = (li - ri) * 0.5f
            midR[k] = mr
            midI[k] = mi

            if (fw <= 0.0001f) {
                rawMask[k] = 0f
                continue
            }

            val midE = mr * mr + mi * mi
            val sideE = sr * sr + si * si
            val magL2 = lr * lr + li * li
            val magR2 = rr * rr + ri * ri
            val cross = sqrt(magL2 * magR2)
            val dot = lr * rr + li * ri

            val phaseSim = (dot / (cross + EPS)).coerceIn(0f, 1f)
            val mask: Float
            if (isVocalOnly) {
                // Gentle preservation curve: strips side instruments while keeping original vocal timbre 100% natural
                val wiener = ((midE - 1.10f * sideE) / (midE + EPS)).coerceIn(0f, 1f)
                val softPhase = sqrt(phaseSim)
                val combined = (wiener * softPhase).coerceIn(0f, 1f)
                val shaped = if (combined < 0.02f) {
                    0f
                } else {
                    val t = ((combined - 0.02f) / 0.58f).coerceIn(0f, 1f)
                    t * t * (3f - 2f * t)
                }
                mask = shaped * fw
            } else {
                val wiener = ((midE - 1.45f * sideE) / (midE + EPS)).coerceIn(0f, 1f)
                val combined = (wiener * phaseSim).coerceIn(0f, 1f)
                val shaped = if (combined < 0.08f) {
                    0f
                } else {
                    val t = ((combined - 0.08f) / 0.80f).coerceIn(0f, 1f)
                    t * t * (3f - 2f * t)
                }
                mask = shaped * fw
            }
            rawMask[k] = mask

            if (isCoreVocalBin[k]) {
                vocalCoreEnergy += midE * mask
                sideCoreEnergy += sideE
            }
        }

        // Pass 2: 3-tap Gaussian frequency smoothing prevents watery "musical noise"
        freqSmoothedMask[0] = rawMask[0] * 0.8f + rawMask[1] * 0.2f
        for (k in 1 until HALF_SIZE) {
            freqSmoothedMask[k] = rawMask[k - 1] * 0.20f + rawMask[k] * 0.60f + rawMask[k + 1] * 0.20f
        }
        freqSmoothedMask[HALF_SIZE] = rawMask[HALF_SIZE - 1] * 0.2f + rawMask[HALF_SIZE] * 0.8f

        // Pass 3: Sensitive syllable-safe vocal activity gate (never clips quiet words/breaths)
        val snr = vocalCoreEnergy / (sideCoreEnergy + 1e-5f)
        val gateTarget = if (isVocalOnly) {
            when {
                vocalCoreEnergy <= 0.0012f -> 0f
                snr >= 0.22f -> 1f
                snr <= 0.04f -> 0f
                else -> {
                    val g = (snr - 0.04f) / (0.22f - 0.04f)
                    g * g * (3f - 2f * g)
                }
            }
        } else {
            when {
                vocalCoreEnergy <= 0.015f -> 0f
                snr >= 0.45f -> 1f
                snr <= 0.10f -> 0f
                else -> {
                    val g = (snr - 0.10f) / (0.45f - 0.10f)
                    g * g * (3f - 2f * g)
                }
            }
        }
        val gateCoeff = if (gateTarget > frameGate) {
            if (isVocalOnly) 0.78f else 0.45f
        } else {
            if (isVocalOnly) 0.18f else 0.14f
        }
        frameGate += (gateTarget - frameGate) * gateCoeff

        outRe.fill(0f)
        outIm.fill(0f)

        // Pass 4: Apply either faithful vocal mask or complementary inverse mask
        for (k in 0..HALF_SIZE) {
            val cleanM: Float
            if (isVocalOnly) {
                val target = freqSmoothedMask[k] * frameGate
                val prev = smoothVocalMask[k]
                // Fast attack preserves every consonant and natural vocal transient
                val coeff = if (target > prev) 0.80f else 0.36f
                val m = prev + (target - prev) * coeff
                cleanM = if (m < 0.001f) 0f else m
                smoothVocalMask[k] = cleanM
            } else {
                // Keep 100% of bass (<150 Hz) and highs (>8.6 kHz) untouched; cancel centered vocals
                val fw = freqWeight[k]
                val vocalStrength = if (fw <= 0.0001f) 0f else freqSmoothedMask[k] * (0.35f + 0.65f * frameGate)
                val targetInv = (1f - 0.96f * vocalStrength).coerceIn(0.04f, 1f)
                val prev = smoothInvMask[k]
                // Fast duck when vocal enters, smooth recovery when vocal stops
                val coeff = if (targetInv < prev) 0.60f else 0.25f
                cleanM = prev + (targetInv - prev) * coeff
                smoothInvMask[k] = cleanM
            }

            val maskedR = midR[k] * cleanM
            val maskedI = midI[k] * cleanM
            outRe[k] = maskedR
            outIm[k] = maskedI
            if (k in 1 until HALF_SIZE) {
                outRe[FFT_SIZE - k] = maskedR
                outIm[FFT_SIZE - k] = -maskedI
            }
        }
        outIm[0] = 0f
        outIm[HALF_SIZE] = 0f

        // Inverse FFT via conjugate -> forward FFT -> divide by N
        for (i in 0 until FFT_SIZE) {
            outIm[i] = -outIm[i]
        }
        fftInPlace(outRe, outIm)

        val scale = (1f / FFT_SIZE.toFloat()) * COLA_SCALE
        for (i in 0 until FFT_SIZE) {
            olaBuf[i] += outRe[i] * window[i] * scale
        }

        System.arraycopy(olaBuf, 0, readyOut, 0, HOP_SIZE)
        System.arraycopy(olaBuf, HOP_SIZE, olaBuf, 0, FFT_SIZE - HOP_SIZE)
        olaBuf.fill(0f, FFT_SIZE - HOP_SIZE, FFT_SIZE)
    }

    private fun fftInPlace(re: FloatArray, im: FloatArray) {
        for (i in 0 until FFT_SIZE) {
            val j = bitRev[i]
            if (i < j) {
                val tr = re[i]; re[i] = re[j]; re[j] = tr
                val ti = im[i]; im[i] = im[j]; im[j] = ti
            }
        }
        var size = 2
        while (size <= FFT_SIZE) {
            val half = size shr 1
            val tableStep = FFT_SIZE / size
            var start = 0
            while (start < FFT_SIZE) {
                var k = 0
                for (j in 0 until half) {
                    val wr = cosTable[k]
                    val wi = sinTable[k]
                    val even = start + j
                    val odd = even + half
                    val tr = wr * re[odd] - wi * im[odd]
                    val ti = wr * im[odd] + wi * re[odd]
                    re[odd] = re[even] - tr
                    im[odd] = im[even] - ti
                    re[even] += tr
                    im[even] += ti
                    k += tableStep
                }
                start += size
            }
            size = size shl 1
        }
    }

    companion object {
        private const val FFT_SIZE = 2048
        private const val HALF_SIZE = FFT_SIZE / 2
        private const val HOP_SIZE = 512
        private const val RING_MASK = FFT_SIZE - 1
        private const val COLA_SCALE = 0.5f // 4x overlap * 0.5 avg(Hann) = 2.0 -> divide by 2.0
        private const val EPS = 1e-8f
    }
}
