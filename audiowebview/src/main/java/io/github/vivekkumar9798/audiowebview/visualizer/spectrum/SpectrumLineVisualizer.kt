package io.github.vivekkumar9798.audiowebview.visualizer.spectrum

import android.content.Context
import android.graphics.Canvas
import android.util.AttributeSet
import io.github.vivekkumar9798.audiowebview.base.BaseVisualizer
import io.github.vivekkumar9798.audiowebview.core.AudioFrame
import android.graphics.Path

/** Spectrum drawn as one smooth curve. */
class SpectrumLineVisualizer @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : BaseVisualizer(context, attrs, defStyleAttr) {
    private val path = Path()

    override fun onDrawFrame(canvas: Canvas, frame: AudioFrame) {
        val n = bars(48)
        val v = bandValues(n)
        path.reset()
        var px = 0f
        var py = height * (1 - v[0])
        path.moveTo(px, py)
        for (i in 1 until n) {
            val x = width * i.toFloat() / (n - 1)
            val y = height * (1 - v[i]) * 0.95f + height * 0.025f
            path.quadTo(px, py, (px + x) / 2, (py + y) / 2)
            px = x
            py = y
        }
        path.lineTo(px, py)
        canvas.drawPath(path, stroke(color, lineWidth * 1.5f))
    }
}
