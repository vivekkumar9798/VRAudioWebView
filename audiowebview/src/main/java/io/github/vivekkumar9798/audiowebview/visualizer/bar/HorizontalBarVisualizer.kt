package io.github.vivekkumar9798.audiowebview.visualizer.bar

import android.content.Context
import android.graphics.Canvas
import android.util.AttributeSet
import io.github.vivekkumar9798.audiowebview.base.BaseVisualizer
import io.github.vivekkumar9798.audiowebview.core.AudioFrame

/** Spectrum as horizontal bars, bass at the top. */
class HorizontalBarVisualizer @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : BaseVisualizer(context, attrs, defStyleAttr) {
    override fun onDrawFrame(canvas: Canvas, frame: AudioFrame) {
        val n = bars(16)
        val gap = dp(2f)
        val bh = (height - gap * (n - 1)) / n
        val v = bandValues(n)
        for (i in 0 until n) {
            val y = i * (bh + gap)
            canvas.drawRoundRect(0f, y, maxOf(bh, v[i] * width), y + bh, bh / 2, bh / 2, fill(blend(i.toFloat() / n)))
        }
    }
}
