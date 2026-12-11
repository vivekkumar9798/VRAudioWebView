package io.github.vivekkumar9798.audiowebview.visualizer.bar

import android.content.Context
import android.graphics.Canvas
import android.util.AttributeSet
import io.github.vivekkumar9798.audiowebview.base.BaseVisualizer
import io.github.vivekkumar9798.audiowebview.core.AudioFrame

/** A few wide equalizer bars on rounded tracks. */
class EqualizerVisualizer @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : BaseVisualizer(context, attrs, defStyleAttr) {
    override fun onDrawFrame(canvas: Canvas, frame: AudioFrame) {
        val n = bars(7)
        val gap = dp(10f)
        val bw = (width - gap * (n - 1)) / n
        val r = minOf(bw / 2, dp(8f))
        val v = bandValues(n)
        for (i in 0 until n) {
            val x = i * (bw + gap)
            val c = blend(i.toFloat() / (n - 1))
            canvas.drawRoundRect(x, 0f, x + bw, height.toFloat(), r, r, fill(withAlpha(c, 0.15f)))
            val h = maxOf(r * 2, v[i] * height)
            canvas.drawRoundRect(x, height - h, x + bw, height.toFloat(), r, r, fill(c))
        }
    }
}
