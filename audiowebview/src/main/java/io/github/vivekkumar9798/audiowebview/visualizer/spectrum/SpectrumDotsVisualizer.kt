package io.github.vivekkumar9798.audiowebview.visualizer.spectrum

import android.content.Context
import android.graphics.Canvas
import android.util.AttributeSet
import io.github.vivekkumar9798.audiowebview.base.BaseVisualizer
import io.github.vivekkumar9798.audiowebview.core.AudioFrame

/** A floating dot per band with a faint stem. */
class SpectrumDotsVisualizer @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : BaseVisualizer(context, attrs, defStyleAttr) {
    override fun onDrawFrame(canvas: Canvas, frame: AudioFrame) {
        val n = bars(40)
        val step = width.toFloat() / n
        val r = minOf(step * 0.35f, dp(4f))
        val v = bandValues(n)
        for (i in 0 until n) {
            val x = step * (i + 0.5f)
            val y = height - r - v[i] * (height - r * 2)
            canvas.drawLine(x, height.toFloat(), x, y, stroke(withAlpha(secondaryColor, 0.3f), dp(1f)))
            canvas.drawCircle(x, y, r, fill(blend(v[i])))
        }
    }
}
