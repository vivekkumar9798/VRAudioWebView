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

/** Soft organic blob that wobbles with the music. */
class BlobVisualizer @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : BaseVisualizer(context, attrs, defStyleAttr) {
    private val path = Path()
    override val animated: Boolean get() = true

    override fun onDrawFrame(canvas: Canvas, frame: AudioFrame) {
        val n = 12
        val r0 = minSide * 0.26f
        val xs = FloatArray(n)
        val ys = FloatArray(n)
        for (i in 0 until n) {
            val f = if (i < n / 2) i * 2f / n else (n - i) * 2f / n
            val r = r0 + frame.band(f) * r0 * 0.7f + sin(frame.time * 2f + i) * dp(3f)
            val a = (2 * PI * i / n).toFloat() + frame.time * 0.3f
            xs[i] = centerX + cos(a) * r
            ys[i] = centerY + sin(a) * r
        }
        path.reset()
        path.moveTo((xs[n - 1] + xs[0]) / 2, (ys[n - 1] + ys[0]) / 2)
        for (i in 0 until n) {
            val j = (i + 1) % n
            path.quadTo(xs[i], ys[i], (xs[i] + xs[j]) / 2, (ys[i] + ys[j]) / 2)
        }
        path.close()
        canvas.drawPath(path, fill(withAlpha(color, 0.85f)))
        canvas.drawPath(path, stroke(secondaryColor))
    }
}
