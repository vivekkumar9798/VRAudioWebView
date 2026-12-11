package io.github.vivekkumar9798.audiowebview.visualizer.creative

import android.content.Context
import android.graphics.Canvas
import android.util.AttributeSet
import io.github.vivekkumar9798.audiowebview.base.BaseVisualizer
import io.github.vivekkumar9798.audiowebview.core.AudioFrame
import android.graphics.Path

/** Scrolling loudness history, like a voice memo waveform. */
class TimelineWaveVisualizer @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : BaseVisualizer(context, attrs, defStyleAttr) {
    private val history = FloatArray(200)
    private var head = 0
    private val path = Path()

    override fun onAudioUpdate(frame: AudioFrame) {
        var peak = 0f
        for (v in frame.waveform) peak = maxOf(peak, kotlin.math.abs(v))
        history[head] = peak
        head = (head + 1) % history.size
    }

    override fun onReset() {
        history.fill(0f)
        head = 0
    }

    override fun onDrawFrame(canvas: Canvas, frame: AudioFrame) {
        val n = history.size
        path.reset()
        path.moveTo(0f, centerY)
        for (i in 0 until n) path.lineTo(width * i.toFloat() / (n - 1), centerY - history[(head + i) % n] * centerY)
        for (i in n - 1 downTo 0) path.lineTo(width * i.toFloat() / (n - 1), centerY + history[(head + i) % n] * centerY)
        path.close()
        canvas.drawPath(path, fill(withAlpha(color, 0.85f)))
        canvas.drawLine(width - dp(1f), 0f, width - dp(1f), height.toFloat(), stroke(secondaryColor, dp(2f)))
    }
}
