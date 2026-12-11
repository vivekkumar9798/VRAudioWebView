package io.github.vivekkumar9798.audiowebview.visualizer.circle

import android.content.Context
import android.graphics.Canvas
import android.util.AttributeSet
import io.github.vivekkumar9798.audiowebview.base.AudioVisualizerView
import io.github.vivekkumar9798.audiowebview.core.AudioFrame
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

class CircleDotsVisualizer @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : AudioVisualizerView(context, attrs, defStyleAttr) {
    override fun onDrawFrame(canvas: Canvas, frame: AudioFrame) {
        val n = bars(36)
        val maxR = minSide / 2 - dp(6f)
        for (ring in 0 until 3) {
            val r = maxR * (0.45f + ring * 0.27f)
            for (i in 0 until n) {
                val f = ((if (i < n / 2) i * 2f / n else (n - i) * 2f / n) + ring) / 3f
                val a = (2 * PI * i / n).toFloat()
                val v = frame.band(f)
                canvas.drawCircle(centerX + cos(a) * r, centerY + sin(a) * r, dp(1f) + v * dp(4f), fill(withAlpha(blend(ring / 2f), 0.3f + v * 0.7f)))
            }
        }
    }
}
