package io.github.vivekkumar9798.audiowebview.visualizer.meter

import android.content.Context
import android.graphics.Canvas
import android.util.AttributeSet
import io.github.vivekkumar9798.audiowebview.base.BaseVisualizer
import io.github.vivekkumar9798.audiowebview.core.AudioFrame
import android.graphics.Paint
import io.github.vivekkumar9798.audiowebview.R

/** Three labeled bars for bass, mid and treble. */
class BandMeterVisualizer @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : BaseVisualizer(context, attrs, defStyleAttr) {
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val labels = arrayOf(
        context.getString(R.string.avw_bass),
        context.getString(R.string.avw_mid),
        context.getString(R.string.avw_treble),
    )

    override fun onDrawFrame(canvas: Canvas, frame: AudioFrame) {
        val values = floatArrayOf(frame.bass, frame.mid, frame.treble)
        val rowH = height / 3f
        val bh = rowH * 0.45f
        textPaint.color = color
        textPaint.textSize = minOf(rowH * 0.32f, dp(13f))
        val labelW = textPaint.measureText(labels[2]) + dp(8f)
        for (i in 0 until 3) {
            val top = i * rowH + (rowH - bh) / 2
            canvas.drawText(labels[i], 0f, top + bh / 2 + textPaint.textSize / 3, textPaint)
            val c = blend(i / 2f)
            canvas.drawRoundRect(labelW, top, width.toFloat(), top + bh, bh / 2, bh / 2, fill(withAlpha(c, 0.15f)))
            canvas.drawRoundRect(labelW, top, labelW + maxOf(bh, values[i] * (width - labelW)), top + bh, bh / 2, bh / 2, fill(c))
        }
    }
}
