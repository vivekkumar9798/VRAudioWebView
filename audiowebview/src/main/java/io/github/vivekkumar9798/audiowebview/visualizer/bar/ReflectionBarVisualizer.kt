package io.github.vivekkumar9798.audiowebview.visualizer.bar

import android.content.Context
import android.graphics.Canvas
import android.util.AttributeSet
import io.github.vivekkumar9798.audiowebview.base.BaseVisualizer
import io.github.vivekkumar9798.audiowebview.core.AudioFrame

/** Spectrum bars with a faded reflection underneath. */
class ReflectionBarVisualizer @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : BaseVisualizer(context, attrs, defStyleAttr) {
    override fun onDrawFrame(canvas: Canvas, frame: AudioFrame) {
        val n = bars(32)
        val gap = dp(2f)
        val bw = (width - gap * (n - 1)) / n
        val base = height * 0.7f
        val v = bandValues(n)
        for (i in 0 until n) {
            val x = i * (bw + gap)
            val c = blend(i.toFloat() / n)
            canvas.drawRect(x, base * (1 - v[i]), x + bw, base, fill(c))
            canvas.drawRect(x, base + dp(1f), x + bw, base + dp(1f) + (height - base) * v[i], fill(withAlpha(c, 0.3f)))
        }
    }
}
