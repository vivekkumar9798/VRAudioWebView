package io.github.vivekkumar9798.audiowebview.visualizer.waveform

import android.content.Context
import android.graphics.Canvas
import android.util.AttributeSet
import io.github.vivekkumar9798.audiowebview.base.BaseVisualizer
import io.github.vivekkumar9798.audiowebview.core.AudioFrame
import kotlin.math.abs

/** Waveform drawn as dots that grow with loudness. */
class DotWaveVisualizer @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : BaseVisualizer(context, attrs, defStyleAttr) {
    override fun onDrawFrame(canvas: Canvas, frame: AudioFrame) {
        val n = bars(64)
        val step = width.toFloat() / n
        val amp = height * 0.42f
        for (i in 0 until n) {
            val f = (i + 0.5f) / n
            val v = frame.wave(f)
            canvas.drawCircle(step * (i + 0.5f), centerY + v * amp, dp(2f) + abs(v) * dp(4f), fill(blend(abs(v) * 2f)))
        }
    }
}
