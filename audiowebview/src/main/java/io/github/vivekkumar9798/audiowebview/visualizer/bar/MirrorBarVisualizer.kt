package io.github.vivekkumar9798.audiowebview.visualizer.bar

import android.content.Context
import android.graphics.Canvas
import android.util.AttributeSet
import io.github.vivekkumar9798.audiowebview.base.AudioVisualizerView
import io.github.vivekkumar9798.audiowebview.core.AudioFrame

class MirrorBarVisualizer @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : AudioVisualizerView(context, attrs, defStyleAttr) {
    override fun onDrawFrame(canvas: Canvas, frame: AudioFrame) {
        val half = bars(32) / 2
        val gap = dp(2f)
        val bw = (centerX - gap * half) / half
        val v = bandValues(half)
        for (i in 0 until half) {
            val top = height * (1 - v[i])
            val p = fill(blend(i.toFloat() / half))
            val right = centerX + gap / 2 + i * (bw + gap)
            canvas.drawRect(right, top, right + bw, height.toFloat(), p)
            val left = centerX - gap / 2 - i * (bw + gap)
            canvas.drawRect(left - bw, top, left, height.toFloat(), p)
        }
    }
}
