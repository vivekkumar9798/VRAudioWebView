package io.github.vivekkumar9798.audiowebview.visualizer.bar

import android.content.Context
import android.graphics.Canvas
import android.util.AttributeSet
import io.github.vivekkumar9798.audiowebview.base.BaseVisualizer
import io.github.vivekkumar9798.audiowebview.core.AudioFrame

/** Dense spectrum of thin vertical lines. */
class ThinLineSpectrumVisualizer @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : BaseVisualizer(context, attrs, defStyleAttr) {
    override fun onDrawFrame(canvas: Canvas, frame: AudioFrame) {
        val n = bars(96)
        val step = width.toFloat() / n
        val v = bandValues(n)
        val p = stroke(color, dp(1.5f))
        for (i in 0 until n) {
            val x = step * (i + 0.5f)
            p.color = blend(v[i])
            canvas.drawLine(x, height.toFloat(), x, height * (1 - v[i]), p)
        }
    }
}
