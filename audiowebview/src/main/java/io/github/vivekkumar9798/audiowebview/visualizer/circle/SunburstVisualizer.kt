package io.github.vivekkumar9798.audiowebview.visualizer.circle

import android.content.Context
import android.graphics.Canvas
import android.util.AttributeSet
import io.github.vivekkumar9798.audiowebview.base.BaseVisualizer
import io.github.vivekkumar9798.audiowebview.core.AudioFrame
import android.graphics.RectF

/** Pie-slice wedges whose length follows the spectrum. */
class SunburstVisualizer @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : BaseVisualizer(context, attrs, defStyleAttr) {
    private val oval = RectF()

    override fun onDrawFrame(canvas: Canvas, frame: AudioFrame) {
        val n = bars(24)
        val r0 = minSide * 0.12f
        val maxR = minSide / 2
        val sweep = 360f / n
        for (i in 0 until n) {
            val f = if (i < n / 2) i * 2f / n else (n - i) * 2f / n
            val r = r0 + frame.band(f) * (maxR - r0)
            oval.set(centerX - r, centerY - r, centerX + r, centerY + r)
            canvas.drawArc(oval, i * sweep - 90f, sweep - 2f, true, fill(blend(f)))
        }
    }
}
