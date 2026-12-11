package io.github.vivekkumar9798.audiowebview.visualizer.circle

import android.content.Context
import android.graphics.Canvas
import android.util.AttributeSet
import io.github.vivekkumar9798.audiowebview.base.BaseVisualizer
import io.github.vivekkumar9798.audiowebview.core.AudioFrame
import android.graphics.Path
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** Rotating triangle, pentagon and heptagon scaled by bass, mid and treble. */
class PolygonVisualizer @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : BaseVisualizer(context, attrs, defStyleAttr) {
    private val path = Path()
    override val animated: Boolean get() = true

    override fun onDrawFrame(canvas: Canvas, frame: AudioFrame) {
        val maxR = minSide / 2 - dp(4f)
        val shapes = intArrayOf(7, 5, 3)
        val levels = floatArrayOf(frame.treble, frame.mid, frame.bass)
        for (k in shapes.indices) {
            val sides = shapes[k]
            val r = maxR * (0.35f + k * 0.15f + levels[k] * 0.35f).coerceAtMost(1f)
            val rot = frame.time * (if (k % 2 == 0) 0.4f else -0.6f)
            path.reset()
            for (i in 0..sides) {
                val a = (2 * PI * i / sides).toFloat() + rot
                val x = centerX + cos(a) * r
                val y = centerY + sin(a) * r
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            canvas.drawPath(path, stroke(blend(k / 2f), lineWidth + levels[k] * dp(3f)))
        }
    }
}
