package io.github.vivekkumar9798.audiowebview.visualizer.circle

import android.content.Context
import android.graphics.Canvas
import android.util.AttributeSet
import io.github.vivekkumar9798.audiowebview.base.BaseVisualizer
import io.github.vivekkumar9798.audiowebview.core.AudioFrame
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** Spectrum bars pointing outward around a circle. */
class CircleBarVisualizer @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : BaseVisualizer(context, attrs, defStyleAttr) {
    override fun onDrawFrame(canvas: Canvas, frame: AudioFrame) {
        val n = bars(64)
        val r0 = minSide * 0.22f
        val maxLen = minSide / 2 - r0 - dp(2f)
        val p = stroke(color, (2 * PI * r0 / n * 0.6).toFloat())
        for (i in 0 until n) {
            val f = if (i < n / 2) i * 2f / n else (n - i) * 2f / n
            val v = frame.band(f)
            val a = (2 * PI * i / n - PI / 2).toFloat()
            val c = cos(a)
            val s = sin(a)
            p.color = blend(f)
            canvas.drawLine(centerX + c * r0, centerY + s * r0, centerX + c * (r0 + v * maxLen + dp(1f)), centerY + s * (r0 + v * maxLen + dp(1f)), p)
        }
    }
}
