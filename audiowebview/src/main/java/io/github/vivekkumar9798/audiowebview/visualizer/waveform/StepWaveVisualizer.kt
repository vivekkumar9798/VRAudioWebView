package io.github.vivekkumar9798.audiowebview.visualizer.waveform

import android.content.Context
import android.graphics.Canvas
import android.util.AttributeSet
import io.github.vivekkumar9798.audiowebview.base.BaseVisualizer
import io.github.vivekkumar9798.audiowebview.core.AudioFrame
import android.graphics.Path

/** Waveform as a stair-step line, like a sample-and-hold signal. */
class StepWaveVisualizer @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : BaseVisualizer(context, attrs, defStyleAttr) {
    private val path = Path()

    override fun onDrawFrame(canvas: Canvas, frame: AudioFrame) {
        val n = bars(48)
        val step = width.toFloat() / n
        val amp = height * 0.45f
        path.reset()
        for (i in 0 until n) {
            val y = centerY + frame.wave((i + 0.5f) / n) * amp
            if (i == 0) path.moveTo(0f, y) else path.lineTo(i * step, y)
            path.lineTo((i + 1) * step, y)
        }
        canvas.drawPath(path, stroke(color))
    }
}
