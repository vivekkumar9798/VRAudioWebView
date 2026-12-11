package io.github.vivekkumar9798.audiowebview.visualizer.bar

import android.content.Context
import android.graphics.Canvas
import android.util.AttributeSet
import io.github.vivekkumar9798.audiowebview.base.BaseVisualizer
import io.github.vivekkumar9798.audiowebview.core.AudioFrame

/** Spectrum bars with fully rounded ends. */
class RoundedBarVisualizer @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : BaseVisualizer(context, attrs, defStyleAttr) {
    override fun onDrawFrame(canvas: Canvas, frame: AudioFrame) {
        val n = bars(24)
        val gap = dp(4f)
        val bw = (width - gap * (n - 1)) / n
        val v = bandValues(n)
        for (i in 0 until n) {
            val x = i * (bw + gap)
            val h = maxOf(bw, v[i] * height)
            canvas.drawRoundRect(x, height - h, x + bw, height.toFloat(), bw / 2, bw / 2, fill(blend(i.toFloat() / n)))
        }
    }
}
