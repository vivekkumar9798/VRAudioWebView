package io.github.vivekkumar9798.audiowebview.visualizer.creative

import android.content.Context
import android.graphics.Canvas
import android.util.AttributeSet
import io.github.vivekkumar9798.audiowebview.base.BaseVisualizer
import io.github.vivekkumar9798.audiowebview.core.AudioFrame
import android.graphics.Path
import kotlin.math.PI
import kotlin.math.sin

/** Several soft sine ribbons that swell with loudness. */
class SineRibbonVisualizer @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : BaseVisualizer(context, attrs, defStyleAttr) {
    private val path = Path()
    override val animated: Boolean get() = true

    override fun onDrawFrame(canvas: Canvas, frame: AudioFrame) {
        val n = 90
        for (k in 0 until LINES) {
            val amp = height * 0.45f * (0.08f + frame.level) * (1f - k * 0.15f)
            val freq = 1.5f + k * 0.6f
            val speed = 2f + k * 0.8f
            path.reset()
            for (i in 0..n) {
                val f = i.toFloat() / n
                val env = sin(PI.toFloat() * f).let { it * it }
                val y = centerY + sin(f * freq * 2 * PI.toFloat() + frame.time * speed + k) * amp * env
                if (i == 0) path.moveTo(0f, y) else path.lineTo(f * width, y)
            }
            canvas.drawPath(path, stroke(withAlpha(blend(k.toFloat() / (LINES - 1)), 0.75f)))
        }
    }

    private companion object {
        const val LINES = 5
    }
}
