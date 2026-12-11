package io.github.vivekkumar9798.audiowebview.visualizer.circle

import android.content.Context
import android.graphics.Canvas
import android.util.AttributeSet
import io.github.vivekkumar9798.audiowebview.base.AudioVisualizerView
import io.github.vivekkumar9798.audiowebview.core.AudioFrame

class RingsVisualizer @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : AudioVisualizerView(context, attrs, defStyleAttr) {
    override fun onDrawFrame(canvas: Canvas, frame: AudioFrame) {
        val n = bars(6)
        val maxR = minSide / 2 - dp(6f)
        for (k in 0 until n) {
            val v = frame.band(k.toFloat() / (n - 1))
            val r = maxR * (k + 1) / n * (0.85f + v * 0.15f)
            canvas.drawCircle(centerX, centerY, r, stroke(withAlpha(blend(k.toFloat() / n), 0.35f + v * 0.65f), dp(1.5f) + v * dp(5f)))
        }
    }
}
