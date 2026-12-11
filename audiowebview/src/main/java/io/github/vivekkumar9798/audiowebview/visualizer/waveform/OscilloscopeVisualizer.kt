package io.github.vivekkumar9798.audiowebview.visualizer.waveform

import android.content.Context
import android.graphics.Canvas
import android.util.AttributeSet
import io.github.vivekkumar9798.audiowebview.base.BaseVisualizer
import io.github.vivekkumar9798.audiowebview.core.AudioFrame
import android.graphics.Path

/** Glowing trace over an oscilloscope grid. */
class OscilloscopeVisualizer @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : BaseVisualizer(context, attrs, defStyleAttr) {
    private val path = Path()

    override fun onDrawFrame(canvas: Canvas, frame: AudioFrame) {
        val grid = stroke(withAlpha(secondaryColor, 0.25f), dp(1f))
        for (i in 1 until 8) canvas.drawLine(width * i / 8f, 0f, width * i / 8f, height.toFloat(), grid)
        for (i in 1 until 4) canvas.drawLine(0f, height * i / 4f, width.toFloat(), height * i / 4f, grid)
        val n = 200
        val amp = height * 0.45f
        path.reset()
        for (i in 0..n) {
            val f = i.toFloat() / n
            val y = centerY + frame.wave(f) * amp
            if (i == 0) path.moveTo(0f, y) else path.lineTo(f * width, y)
        }
        canvas.drawPath(path, stroke(withAlpha(color, 0.25f), lineWidth * 4f))
        canvas.drawPath(path, stroke(color, lineWidth))
    }
}
