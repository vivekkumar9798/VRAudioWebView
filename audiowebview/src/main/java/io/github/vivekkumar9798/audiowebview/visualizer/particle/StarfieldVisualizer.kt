package io.github.vivekkumar9798.audiowebview.visualizer.particle

import android.content.Context
import android.graphics.Canvas
import android.util.AttributeSet
import io.github.vivekkumar9798.audiowebview.base.BaseVisualizer
import io.github.vivekkumar9798.audiowebview.core.AudioFrame
import kotlin.random.Random

/** Flying through stars, speeding up with the music. */
class StarfieldVisualizer @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : BaseVisualizer(context, attrs, defStyleAttr) {
    private val xs = FloatArray(COUNT) { Random.nextFloat() * 2 - 1 }
    private val ys = FloatArray(COUNT) { Random.nextFloat() * 2 - 1 }
    private val zs = FloatArray(COUNT) { Random.nextFloat() }
    override val animated: Boolean get() = true

    override fun onDrawFrame(canvas: Canvas, frame: AudioFrame) {
        val speed = 0.15f + frame.level * 1.6f
        val scale = maxOf(width, height) * 0.5f
        val p = stroke(color, dp(1.5f))
        for (i in 0 until COUNT) {
            val oldZ = zs[i]
            zs[i] -= speed * frameDelta
            if (zs[i] <= 0.02f) {
                xs[i] = Random.nextFloat() * 2 - 1
                ys[i] = Random.nextFloat() * 2 - 1
                zs[i] = 1f
                continue
            }
            val x1 = centerX + xs[i] / oldZ * scale * 0.3f
            val y1 = centerY + ys[i] / oldZ * scale * 0.3f
            val x2 = centerX + xs[i] / zs[i] * scale * 0.3f
            val y2 = centerY + ys[i] / zs[i] * scale * 0.3f
            p.color = withAlpha(blend(1 - zs[i]), 1.2f - zs[i])
            p.strokeWidth = dp(0.5f) + (1 - zs[i]) * dp(2f)
            canvas.drawLine(x1, y1, x2, y2, p)
        }
    }

    private companion object {
        const val COUNT = 160
    }
}
