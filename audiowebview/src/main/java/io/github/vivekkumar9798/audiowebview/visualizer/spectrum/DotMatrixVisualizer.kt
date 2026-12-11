package io.github.vivekkumar9798.audiowebview.visualizer.spectrum

import android.content.Context
import android.graphics.Canvas
import android.util.AttributeSet
import io.github.vivekkumar9798.audiowebview.base.BaseVisualizer
import io.github.vivekkumar9798.audiowebview.core.AudioFrame

/** Grid of dots that light up with the spectrum. */
class DotMatrixVisualizer @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : BaseVisualizer(context, attrs, defStyleAttr) {
    override fun onDrawFrame(canvas: Canvas, frame: AudioFrame) {
        val cols = bars(24)
        val cell = width.toFloat() / cols
        val rows = maxOf(1, (height / cell).toInt())
        val r = cell * 0.35f
        val v = bandValues(cols)
        for (c in 0 until cols) {
            val lit = (v[c] * rows + 0.5f).toInt()
            for (row in 0 until rows) {
                val col = blend(row.toFloat() / rows)
                val cy = height - (row + 0.5f) * cell
                canvas.drawCircle((c + 0.5f) * cell, cy, r, fill(if (row < lit) col else withAlpha(col, 0.1f)))
            }
        }
    }
}
