package io.github.vivekkumar9798.audiowebview.visualizer.waveform

import android.content.Context
import android.graphics.Canvas
import android.util.AttributeSet
import io.github.vivekkumar9798.audiowebview.base.BaseVisualizer
import io.github.vivekkumar9798.audiowebview.core.AudioFrame
import android.graphics.Path
import kotlin.math.abs
import kotlin.math.max

/** Amplitude envelope mirrored above and below the center line. */
class MirrorWaveVisualizer @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : BaseVisualizer(context, attrs, defStyleAttr) {
    private val path = Path()

    override fun onDrawFrame(canvas: Canvas, frame: AudioFrame) {
        val wave = frame.waveform
        if (wave.isEmpty()) return
        val n = bars(96)
        val chunk = max(1, wave.size / n)
        val env = FloatArray(n + 1)
        for (i in 0 until n) {
            var m = 0f
            for (k in i * chunk until minOf(wave.size, (i + 1) * chunk)) m = max(m, abs(wave[k]))
            env[i] = m
        }
        env[n] = env[n - 1]
        path.reset()
        path.moveTo(0f, centerY)
        for (i in 0..n) path.lineTo(width * i.toFloat() / n, centerY - env[i] * centerY)
        for (i in n downTo 0) path.lineTo(width * i.toFloat() / n, centerY + env[i] * centerY)
        path.close()
        canvas.drawPath(path, fill(withAlpha(color, 0.8f)))
        canvas.drawLine(0f, centerY, width.toFloat(), centerY, stroke(secondaryColor, dp(1f)))
    }
}
