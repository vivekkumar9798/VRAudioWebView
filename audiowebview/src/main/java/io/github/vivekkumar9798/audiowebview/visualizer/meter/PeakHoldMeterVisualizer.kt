package io.github.vivekkumar9798.audiowebview.visualizer.meter

import android.content.Context
import android.graphics.Canvas
import android.util.AttributeSet
import io.github.vivekkumar9798.audiowebview.base.BaseVisualizer
import io.github.vivekkumar9798.audiowebview.core.AudioFrame

/** Vertical level bar with a peak marker that holds, then falls. */
class PeakHoldMeterVisualizer @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : BaseVisualizer(context, attrs, defStyleAttr) {
    private var peak = 0f
    private var holdUntil = 0f

    override val animated: Boolean get() = true

    override fun onReset() {
        peak = 0f
        holdUntil = 0f
    }

    override fun onDrawFrame(canvas: Canvas, frame: AudioFrame) {
        if (frame.level >= peak) {
            peak = frame.level
            holdUntil = frame.time + 0.8f
        } else if (frame.time > holdUntil) {
            peak = maxOf(frame.level, peak - frameDelta * 0.5f)
        }
        val bw = minOf(width.toFloat(), dp(48f))
        val left = centerX - bw / 2
        val r = dp(4f)
        canvas.drawRoundRect(left, 0f, left + bw, height.toFloat(), r, r, fill(withAlpha(color, 0.12f)))
        canvas.drawRoundRect(left, height * (1 - frame.level), left + bw, height.toFloat(), r, r, fill(blend(frame.level)))
        val py = height * (1 - peak)
        canvas.drawRect(left, py, left + bw, py + dp(3f), fill(secondaryColor))
    }
}
