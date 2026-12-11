package io.github.vivekkumar9798.audiowebview.visualizer.bar

import android.content.Context
import android.graphics.Canvas
import android.util.AttributeSet
import io.github.vivekkumar9798.audiowebview.base.AudioVisualizerView
import io.github.vivekkumar9798.audiowebview.core.AudioFrame

class BarVisualizer @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : AudioVisualizerView(context, attrs, defStyleAttr) {
    override fun onDrawFrame(canvas: Canvas, frame: AudioFrame) {
        val n = bars(32)
        val gap = dp(2f)
        val bw = (width - gap * (n - 1)) / n
        val v = bandValues(n)
        for (i in 0 until n) {
            val x = i * (bw + gap)
            canvas.drawRect(x, height * (1 - v[i]), x + bw, height.toFloat(), fill(blend(i.toFloat() / n)))
        }
    }
}
