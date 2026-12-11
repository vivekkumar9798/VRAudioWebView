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

/** Closed polar shape whose radius follows the spectrum. */
class RadialSpectrumVisualizer @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : BaseVisualizer(context, attrs, defStyleAttr) {
    private val path = Path()

    override fun onDrawFrame(canvas: Canvas, frame: AudioFrame) {
        val n = bars(72)
        val r0 = minSide * 0.18f
        val maxR = minSide / 2 - dp(2f)
        path.reset()
        for (i in 0..n) {
            val f = if (i <= n / 2) i * 2f / n else (n - i) * 2f / n
            val r = r0 + frame.band(f) * (maxR - r0)
            val a = (2 * PI * i / n - PI / 2).toFloat()
            val x = centerX + cos(a) * r
            val y = centerY + sin(a) * r
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        canvas.drawPath(path, fill(withAlpha(secondaryColor, 0.5f)))
        canvas.drawPath(path, stroke(color))
    }
}
