package io.github.vivekkumar9798.audiowebview.visualizer.meter

import android.content.Context
import android.graphics.Canvas
import android.util.AttributeSet
import io.github.vivekkumar9798.audiowebview.base.BaseVisualizer
import io.github.vivekkumar9798.audiowebview.core.AudioFrame
import android.graphics.Paint
import android.graphics.RectF

/** Gauge arc that fills with loudness, with the percentage in the middle. */
class ArcMeterVisualizer @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : BaseVisualizer(context, attrs, defStyleAttr) {
    private val oval = RectF()
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { textAlign = Paint.Align.CENTER }

    override fun onDrawFrame(canvas: Canvas, frame: AudioFrame) {
        val sw = minSide * 0.1f
        val r = minSide / 2 - sw
        oval.set(centerX - r, centerY - r, centerX + r, centerY + r)
        canvas.drawArc(oval, 135f, 270f, false, stroke(withAlpha(color, 0.15f), sw))
        canvas.drawArc(oval, 135f, maxOf(1f, 270f * frame.level), false, stroke(blend(frame.level), sw))
        textPaint.color = color
        textPaint.textSize = r * 0.5f
        canvas.drawText("${(frame.level * 100).toInt()}%", centerX, centerY + textPaint.textSize / 3, textPaint)
    }
}
