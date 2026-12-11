package io.github.vivekkumar9798.audiowebview.visualizer.bar

import android.content.Context
import android.graphics.Canvas
import android.util.AttributeSet
import io.github.vivekkumar9798.audiowebview.base.BaseVisualizer
import io.github.vivekkumar9798.audiowebview.core.AudioFrame

/** Spectrum bars growing up and down from the center line. */
class CenterBarVisualizer @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : BaseVisualizer(context, attrs, defStyleAttr) {
    override fun onDrawFrame(canvas: Canvas, frame: AudioFrame) {
        val n = bars(40)
        val gap = dp(2f)
        val bw = (width - gap * (n - 1)) / n
        val v = bandValues(n)
        for (i in 0 until n) {
            val x = i * (bw + gap)
            val h = maxOf(dp(1f), v[i] * centerY)
            canvas.drawRect(x, centerY - h, x + bw, centerY + h, fill(blend(v[i])))
        }
    }
}
