package io.github.vivekkumar9798.audiowebview.core

import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Fake waveform and FFT captures in the same byte format as android.media.audiofx.Visualizer,
 * so a visualizer can show what it looks like without real audio or permissions.
 */
internal class SyntheticAudio {

    val waveform = ByteArray(SIZE)
    val fft = ByteArray(SIZE)

    /** Fills [waveform] and [fft] for time [t] in seconds. Beats every half second. */
    fun generate(t: Float) {
        val kick = exp(-((t % BEAT) / BEAT) * 6f)
        val amp = 0.45f + 0.35f * kick
        val twoPi = (2 * PI).toFloat()
        for (i in 0 until SIZE) {
            val x = i.toFloat() / SIZE
            val v = amp * (
                0.6f * sin(twoPi * (4 * x + t * 2)) +
                    0.3f * sin(twoPi * (11 * x - t * 3)) +
                    0.15f * sin(twoPi * (29 * x + t * 5))
                )
            waveform[i] = ((v * 127 + 128).toInt().coerceIn(0, 255)).toByte()
        }
        fft[0] = 0
        fft[1] = 0
        for (k in 1 until SIZE / 2) {
            var m = 120f * exp(-k / 60f) * (0.6f + 0.4f * sin(k * 0.21f + t * 4)) + 6f
            if (k < 8) m += 90f * kick
            fft[2 * k] = m.coerceIn(0f, 127f).toInt().toByte()
            fft[2 * k + 1] = 0
        }
    }

    private companion object {
        const val SIZE = 1024
        const val BEAT = 0.5f
    }
}
