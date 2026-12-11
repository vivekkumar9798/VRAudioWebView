package io.github.vivekkumar9798.audiowebview.visualizer.waveform

import android.content.Context
import android.graphics.Canvas
import android.util.AttributeSet
import io.github.vivekkumar9798.audiowebview.base.BaseVisualizer
import io.github.vivekkumar9798.audiowebview.core.AudioFrame
import android.graphics.Path

/** Waveform smoothed into soft curves. */
class SmoothWaveVisualizer @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : BaseVisualizer(context, attrs, defStyleAttr) {
    private val path = Path()

    override fun onDrawFrame(canvas: Canvas, frame: AudioFrame) {
        val n = bars(40)
        val amp = height * 0.45f
        path.reset()
        var px = 0f
        var py = centerY + frame.wave(0f) * amp
        path.moveTo(px, py)
        for (i in 1..n) {
            val f = i.toFloat() / n
            val x = f * width
            val y = centerY + frame.wave(f) * amp
            path.quadTo(px, py, (px + x) / 2f, (py + y) / 2f)
            px = x
            py = y
        }
        path.lineTo(px, py)
        canvas.drawPath(path, stroke(color, lineWidth * 1.5f))
    }
}
