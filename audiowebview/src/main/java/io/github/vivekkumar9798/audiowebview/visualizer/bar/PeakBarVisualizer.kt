package io.github.vivekkumar9798.audiowebview.visualizer.bar

import android.content.Context
import android.graphics.Canvas
import android.util.AttributeSet
import io.github.vivekkumar9798.audiowebview.base.BaseVisualizer
import io.github.vivekkumar9798.audiowebview.core.AudioFrame

/** Spectrum bars with peak caps that fall slowly. */
class PeakBarVisualizer @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : BaseVisualizer(context, attrs, defStyleAttr) {
    override fun onDrawFrame(canvas: Canvas, frame: AudioFrame) {
        val n = bars(32)
        val gap = dp(2f)
        val bw = (width - gap * (n - 1)) / n
        val cap = dp(3f)
        val v = bandValues(n)
        val pk = peakValues(n)
        val usable = height - cap * 2
        for (i in 0 until n) {
            val x = i * (bw + gap)
            canvas.drawRect(x, height - v[i] * usable, x + bw, height.toFloat(), fill(color))
            val py = height - pk[i] * usable - cap * 1.5f
            canvas.drawRect(x, py, x + bw, py + cap, fill(secondaryColor))
        }
    }
}
