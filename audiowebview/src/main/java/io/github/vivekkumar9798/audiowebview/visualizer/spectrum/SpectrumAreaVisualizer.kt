package io.github.vivekkumar9798.audiowebview.visualizer.spectrum

import android.content.Context
import android.graphics.Canvas
import android.util.AttributeSet
import io.github.vivekkumar9798.audiowebview.base.BaseVisualizer
import io.github.vivekkumar9798.audiowebview.core.AudioFrame
import android.graphics.LinearGradient
import android.graphics.Path
import android.graphics.Shader

/** Spectrum curve filled with a gradient that fades to the bottom. */
class SpectrumAreaVisualizer @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : BaseVisualizer(context, attrs, defStyleAttr) {
    private val path = Path()

    override fun onDrawFrame(canvas: Canvas, frame: AudioFrame) {
        val n = bars(48)
        val v = bandValues(n)
        path.reset()
        path.moveTo(0f, height.toFloat())
        var px = 0f
        var py = height * (1 - v[0])
        path.lineTo(px, py)
        for (i in 1 until n) {
            val x = width * i.toFloat() / (n - 1)
            val y = height * (1 - v[i])
            path.quadTo(px, py, (px + x) / 2, (py + y) / 2)
            px = x
            py = y
        }
        path.lineTo(px, py)
        path.lineTo(width.toFloat(), height.toFloat())
        path.close()
        val p = fill(color)
        p.shader = LinearGradient(0f, 0f, 0f, height.toFloat(), withAlpha(secondaryColor, 0.8f), withAlpha(secondaryColor, 0f), Shader.TileMode.CLAMP)
        canvas.drawPath(path, p)
        p.shader = null
        canvas.drawPath(path, stroke(color))
    }
}
