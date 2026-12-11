package io.github.vivekkumar9798.audiowebview.core

import kotlin.math.hypot
import kotlin.math.log10
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sqrt

/**
 * Everything a visualizer can draw from, updated from the audiofx Visualizer captures
 * and smoothed once per drawn frame.
 */
class AudioFrame internal constructor() {

    /** Time-domain samples in -1..1. Empty until the first capture. */
    var waveform: FloatArray = FloatArray(0)
        private set

    /** Smoothed spectrum, [BAND_COUNT] log-spaced bands in 0..1, low frequencies first. */
    val bands = FloatArray(BAND_COUNT)

    /** Slowly falling maximum of each band, 0..1. */
    val peaks = FloatArray(BAND_COUNT)

    private val target = FloatArray(BAND_COUNT)
    private var edges = IntArray(0)

    /** Smoothed loudness, 0..1. */
    var level = 0f
        private set
    private var targetLevel = 0f

    var bass = 0f
        private set
    var mid = 0f
        private set
    var treble = 0f
        private set

    /** Increases by one on every detected beat. */
    var beatCount = 0
        private set

    /** Seconds since the visualizer was attached. */
    var time = 0f
        private set
    private var lastBeatTime = -10f
    private var bassAverage = 0f

    /** Input gain applied to every capture. Set by the owning visualizer. */
    internal var gain = 1f

    /** 0 = snappy, 1 = very smooth. Set by the owning visualizer. */
    internal var smoothing = 0.5f

    /** True once any capture has arrived. */
    var hasData = false
        private set

    /** Seconds since the last beat. */
    fun sinceBeat(): Float = time - lastBeatTime

    /** Spectrum value at [fraction] (0 = lowest band, 1 = highest), interpolated. */
    fun band(fraction: Float): Float = interpolate(bands, fraction)

    fun peak(fraction: Float): Float = interpolate(peaks, fraction)

    /** Waveform sample at [fraction] of the capture, or 0 before data arrives. */
    fun wave(fraction: Float): Float {
        val w = waveform
        if (w.isEmpty()) return 0f
        return w[(fraction.coerceIn(0f, 1f) * (w.size - 1)).toInt()]
    }

    /** Fills [out] with the spectrum resampled to out.size bars and returns it. */
    fun sampleBands(out: FloatArray): FloatArray {
        for (i in out.indices) out[i] = band((i + 0.5f) / out.size)
        return out
    }

    fun samplePeaks(out: FloatArray): FloatArray {
        for (i in out.indices) out[i] = peak((i + 0.5f) / out.size)
        return out
    }

    internal fun onWaveform(bytes: ByteArray) {
        if (waveform.size != bytes.size) waveform = FloatArray(bytes.size)
        var sum = 0.0
        for (i in bytes.indices) {
            val v = (((bytes[i].toInt() and 0xFF) - 128) / 128f * gain).coerceIn(-1f, 1f)
            waveform[i] = v
            sum += v * v
        }
        targetLevel = (sqrt(sum / max(1, bytes.size)).toFloat() * 1.6f).coerceIn(0f, 1f)
        hasData = true
    }

    internal fun onFft(bytes: ByteArray) {
        val bins = bytes.size / 2
        if (bins < 4) return
        if (edges.size != BAND_COUNT + 1 || edges.last() > bins) edges = buildEdges(bins)

        for (b in 0 until BAND_COUNT) {
            var m = 0f
            for (k in edges[b] until edges[b + 1]) {
                m = max(m, hypot(bytes[2 * k].toFloat(), bytes[2 * k + 1].toFloat()))
            }
            target[b] = ((20f * log10(m * gain + 1f) - 8f) / 34f).coerceIn(0f, 1f)
        }

        var bassNow = 0f
        for (i in 0 until BAND_COUNT / 8) bassNow += target[i]
        bassNow /= BAND_COUNT / 8
        if (bassNow > bassAverage * 1.25f && bassNow > 0.35f && time - lastBeatTime > 0.22f) {
            beatCount++
            lastBeatTime = time
        }
        bassAverage = bassAverage * 0.9f + bassNow * 0.1f
        hasData = true
    }

    internal fun tick(dt: Float) {
        time += dt
        val rate = max(0.05f, 2f * (1f - smoothing))
        val up = min(1f, dt * 30f * rate)
        val down = min(1f, dt * 6f * rate)
        for (i in bands.indices) {
            val t = target[i]
            bands[i] += (t - bands[i]) * if (t > bands[i]) up else down
            peaks[i] = if (bands[i] >= peaks[i]) bands[i] else max(0f, peaks[i] - dt * 0.35f)
        }
        level += (targetLevel - level) * if (targetLevel > level) up else down
        bass = average(0, BAND_COUNT / 8)
        mid = average(BAND_COUNT / 8, BAND_COUNT / 2)
        treble = average(BAND_COUNT / 2, BAND_COUNT)
    }

    internal fun reset() {
        waveform = FloatArray(0)
        bands.fill(0f)
        peaks.fill(0f)
        target.fill(0f)
        level = 0f
        targetLevel = 0f
        bass = 0f
        mid = 0f
        treble = 0f
        time = 0f
        lastBeatTime = -10f
        bassAverage = 0f
        hasData = false
    }

    private fun average(from: Int, to: Int): Float {
        var s = 0f
        for (i in from until to) s += bands[i]
        return s / (to - from)
    }

    private fun interpolate(values: FloatArray, fraction: Float): Float {
        val pos = fraction.coerceIn(0f, 1f) * (values.size - 1)
        val i = pos.toInt()
        if (i >= values.size - 1) return values[values.size - 1]
        val t = pos - i
        return values[i] * (1 - t) + values[i + 1] * t
    }

    /** Log-spaced bin edges up to about half the capture's bandwidth, at least one bin per band. */
    private fun buildEdges(bins: Int): IntArray {
        val maxBin = (bins / 2).coerceAtLeast(BAND_COUNT + 1)
        val e = IntArray(BAND_COUNT + 1)
        e[0] = 1
        for (i in 1..BAND_COUNT) {
            val log = maxBin.toDouble().pow(i.toDouble() / BAND_COUNT).roundToInt()
            e[i] = max(log, e[i - 1] + 1).coerceAtMost(bins)
        }
        return e
    }

    companion object {
        const val BAND_COUNT = 64
    }
}
