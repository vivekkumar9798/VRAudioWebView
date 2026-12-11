package io.github.vivekkumar9798.audiowebview.visualizer.bar

import android.content.Context
import android.graphics.Canvas
import android.util.AttributeSet
import io.github.vivekkumar9798.audiowebview.base.BaseVisualizer
import io.github.vivekkumar9798.audiowebview.core.AudioFrame

/** LED style spectrum made of stacked blocks. */
class BlockBarVisualizer @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : BaseVisualizer(context, attrs, defStyleAttr) {
    override fun onDrawFrame(canvas: Canvas, frame: AudioFrame) {
        val n = bars(20)
        val gap = dp(2f)
        val bw = (width - gap * (n - 1)) / n
        val segH = dp(4f)
        val segs = maxOf(1, (height / (segH + gap)).toInt())
        val v = bandValues(n)
        for (i in 0 until n) {
            val x = i * (bw + gap)
            val lit = (v[i] * segs).toInt()
            for (s in 0 until segs) {
                val y = height - (s + 1) * (segH + gap)
                val c = blend(s.toFloat() / segs)
                canvas.drawRect(x, y, x + bw, y + segH, fill(if (s < lit) c else withAlpha(c, 0.12f)))
            }
        }
    }
}
