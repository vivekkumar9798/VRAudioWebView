package io.github.vivekkumar9798.audiowebview.visualizer.circle

import android.content.Context
import android.graphics.Canvas
import android.util.AttributeSet
import io.github.vivekkumar9798.audiowebview.base.BaseVisualizer
import io.github.vivekkumar9798.audiowebview.core.AudioFrame
import kotlin.math.cos
import kotlin.math.sin

/** Rotating spiral of dots sized by the spectrum. */
class SpiralVisualizer @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : BaseVisualizer(context, attrs, defStyleAttr) {
    override val animated: Boolean get() = true

    override fun onDrawFrame(canvas: Canvas, frame: AudioFrame) {
        val n = bars(90)
        val maxR = minSide / 2 - dp(6f)
        for (i in 0 until n) {
            val f = i.toFloat() / n
            val a = i * 0.32f + frame.time * 0.6f
            val r = f * maxR
            canvas.drawCircle(centerX + cos(a) * r, centerY + sin(a) * r, dp(1.2f) + frame.band(f) * dp(5f), fill(blend(f)))
        }
    }
}
