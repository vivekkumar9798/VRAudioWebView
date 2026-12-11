package io.github.vivekkumar9798.audiowebview.visualizer.meter

import android.content.Context
import android.graphics.Canvas
import android.util.AttributeSet
import io.github.vivekkumar9798.audiowebview.base.BaseVisualizer
import io.github.vivekkumar9798.audiowebview.core.AudioFrame
import android.graphics.RectF
import kotlin.math.cos
import kotlin.math.sin

/** Analog VU meter with a swinging needle. */
class VuMeterVisualizer @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : BaseVisualizer(context, attrs, defStyleAttr) {
    private val oval = RectF()

    override fun onDrawFrame(canvas: Canvas, frame: AudioFrame) {
        val r = minOf(width / 2f, height * 0.85f) - dp(6f)
        val cy = height - dp(6f)
        oval.set(centerX - r, cy - r, centerX + r, cy + r)
        canvas.drawArc(oval, START, SWEEP * 0.8f, false, stroke(withAlpha(color, 0.5f), dp(3f)))
        canvas.drawArc(oval, START + SWEEP * 0.8f, SWEEP * 0.2f, false, stroke(0xFFE53935.toInt(), dp(3f)))
        val tick = stroke(withAlpha(color, 0.6f), dp(1.5f))
        for (i in 0..10) {
            val a = Math.toRadians((START + SWEEP * i / 10f).toDouble())
            val c = cos(a).toFloat()
            val s = sin(a).toFloat()
            canvas.drawLine(centerX + c * r * 0.88f, cy + s * r * 0.88f, centerX + c * r, cy + s * r, tick)
        }
        val a = Math.toRadians((START + SWEEP * frame.level).toDouble())
        canvas.drawLine(centerX, cy, centerX + cos(a).toFloat() * r * 0.95f, cy + sin(a).toFloat() * r * 0.95f, stroke(secondaryColor, dp(2.5f)))
        canvas.drawCircle(centerX, cy, dp(5f), fill(secondaryColor))
    }

    private companion object {
        const val START = 210f
        const val SWEEP = 120f
    }
}
