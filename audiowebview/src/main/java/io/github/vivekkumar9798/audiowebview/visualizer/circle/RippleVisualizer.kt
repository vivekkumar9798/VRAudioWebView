package io.github.vivekkumar9798.audiowebview.visualizer.circle

import android.content.Context
import android.graphics.Canvas
import android.util.AttributeSet
import io.github.vivekkumar9798.audiowebview.base.BaseVisualizer
import io.github.vivekkumar9798.audiowebview.core.AudioFrame

/** Rings ripple outward on every beat. */
class RippleVisualizer @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : BaseVisualizer(context, attrs, defStyleAttr) {
    private val births = ArrayList<Float>()
    override val animated: Boolean get() = true

    override fun onBeat(frame: AudioFrame) {
        births += frame.time
    }

    override fun onReset() = births.clear()

    override fun onDrawFrame(canvas: Canvas, frame: AudioFrame) {
        val maxR = minSide / 2
        births.removeAll { frame.time - it > LIFE }
        for (b in births) {
            val t = (frame.time - b) / LIFE
            canvas.drawCircle(centerX, centerY, maxR * (0.2f + t * 0.8f), stroke(withAlpha(secondaryColor, 1f - t), dp(3f) * (1 - t) + dp(1f)))
        }
        canvas.drawCircle(centerX, centerY, maxR * (0.12f + frame.level * 0.25f), fill(color))
    }

    private companion object {
        const val LIFE = 1.4f
    }
}
