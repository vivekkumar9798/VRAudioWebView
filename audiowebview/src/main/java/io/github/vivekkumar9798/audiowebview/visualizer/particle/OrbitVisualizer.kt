package io.github.vivekkumar9798.audiowebview.visualizer.particle

import android.content.Context
import android.graphics.Canvas
import android.util.AttributeSet
import io.github.vivekkumar9798.audiowebview.base.BaseVisualizer
import io.github.vivekkumar9798.audiowebview.core.AudioFrame
import kotlin.math.cos
import kotlin.math.sin

/** Planets orbit the center, each sped up by its band. */
class OrbitVisualizer @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : BaseVisualizer(context, attrs, defStyleAttr) {
    private var angles = FloatArray(0)
    override val animated: Boolean get() = true

    override fun onDrawFrame(canvas: Canvas, frame: AudioFrame) {
        val n = bars(8)
        if (angles.size != n) angles = FloatArray(n) { it * 0.8f }
        val maxR = minSide / 2 - dp(10f)
        canvas.drawCircle(centerX, centerY, dp(6f) + frame.level * dp(10f), fill(secondaryColor))
        for (i in 0 until n) {
            val f = i.toFloat() / (n - 1)
            val v = frame.band(f)
            val r = maxR * (0.25f + 0.75f * (i + 1) / n)
            angles[i] += frameDelta * (0.3f + v * 3f) * (if (i % 2 == 0) 1 else -1)
            canvas.drawCircle(centerX, centerY, r, stroke(withAlpha(color, 0.15f), dp(1f)))
            canvas.drawCircle(centerX + cos(angles[i]) * r, centerY + sin(angles[i]) * r, dp(3f) + v * dp(6f), fill(blend(f)))
        }
    }
}
