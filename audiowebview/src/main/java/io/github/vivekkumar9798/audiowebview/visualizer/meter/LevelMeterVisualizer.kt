package io.github.vivekkumar9798.audiowebview.visualizer.meter

import android.content.Context
import android.graphics.Canvas
import android.util.AttributeSet
import io.github.vivekkumar9798.audiowebview.base.BaseVisualizer
import io.github.vivekkumar9798.audiowebview.core.AudioFrame

/** Horizontal LED level meter: green, then amber, then red. */
class LevelMeterVisualizer @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : BaseVisualizer(context, attrs, defStyleAttr) {
    override fun onDrawFrame(canvas: Canvas, frame: AudioFrame) {
        val n = bars(20)
        val gap = dp(3f)
        val sw = (width - gap * (n - 1)) / n
        val lit = (frame.level * n + 0.5f).toInt()
        for (i in 0 until n) {
            val f = i.toFloat() / n
            val c = when {
                f < 0.6f -> color
                f < 0.85f -> secondaryColor
                else -> 0xFFE53935.toInt()
            }
            val x = i * (sw + gap)
            canvas.drawRoundRect(x, 0f, x + sw, height.toFloat(), dp(2f), dp(2f), fill(if (i < lit) c else withAlpha(c, 0.12f)))
        }
    }
}
