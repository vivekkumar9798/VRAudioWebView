package io.github.vivekkumar9798.audiowebview.visualizer.circle

import android.content.Context
import android.graphics.Canvas
import android.util.AttributeSet
import io.github.vivekkumar9798.audiowebview.base.BaseVisualizer
import io.github.vivekkumar9798.audiowebview.core.AudioFrame

/** Circle that swells with loudness, ringed by the bass. */
class PulseCircleVisualizer @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : BaseVisualizer(context, attrs, defStyleAttr) {
    override fun onDrawFrame(canvas: Canvas, frame: AudioFrame) {
        val maxR = minSide / 2
        val r = maxR * (0.3f + frame.level * 0.55f)
        canvas.drawCircle(centerX, centerY, minOf(maxR, r + frame.bass * maxR * 0.3f), fill(withAlpha(secondaryColor, 0.25f + frame.bass * 0.4f)))
        canvas.drawCircle(centerX, centerY, r, fill(color))
    }
}
