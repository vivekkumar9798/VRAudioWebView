package io.github.vivekkumar9798.audiowebview.visualizer.creative

import android.content.Context
import android.graphics.Canvas
import android.util.AttributeSet
import io.github.vivekkumar9798.audiowebview.base.BaseVisualizer
import io.github.vivekkumar9798.audiowebview.core.AudioFrame

/** Chat-app style recording bars scrolling from the right. */
class RecorderBarsVisualizer @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : BaseVisualizer(context, attrs, defStyleAttr) {
    private val history = FloatArray(128)
    private var head = 0

    override fun onAudioUpdate(frame: AudioFrame) {
        history[head] = frame.level.coerceAtLeast(0.04f)
        head = (head + 1) % history.size
    }

    override fun onReset() {
        history.fill(0f)
        head = 0
    }

    override fun onDrawFrame(canvas: Canvas, frame: AudioFrame) {
        val bw = dp(3f)
        val gap = dp(2f)
        val visible = minOf(history.size, (width / (bw + gap)).toInt())
        for (k in 0 until visible) {
            val v = history[(head - 1 - k + history.size * 2) % history.size]
            if (v <= 0f) continue
            val x = width - (k + 1) * (bw + gap)
            val h = maxOf(bw, v * height * 0.95f) / 2
            canvas.drawRoundRect(x, centerY - h, x + bw, centerY + h, bw / 2, bw / 2, fill(blend(k.toFloat() / visible)))
        }
    }
}
