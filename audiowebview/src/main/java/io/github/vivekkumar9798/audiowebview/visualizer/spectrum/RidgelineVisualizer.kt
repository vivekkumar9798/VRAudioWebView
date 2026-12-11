package io.github.vivekkumar9798.audiowebview.visualizer.spectrum

import android.content.Context
import android.graphics.Canvas
import android.util.AttributeSet
import io.github.vivekkumar9798.audiowebview.base.BaseVisualizer
import io.github.vivekkumar9798.audiowebview.core.AudioFrame
import android.graphics.Path

/** Stacked spectrum lines from the recent past, like a mountain range. */
class RidgelineVisualizer @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : BaseVisualizer(context, attrs, defStyleAttr) {
    private val history = ArrayDeque<FloatArray>()
    private val path = Path()

    override fun onAudioUpdate(frame: AudioFrame) {
        val n = bars(40)
        val recycled = if (history.size >= DEPTH) history.removeFirst() else null
        val snapshot = recycled?.takeIf { it.size == n } ?: FloatArray(n)
        frame.sampleBands(snapshot)
        history.addLast(snapshot)
    }

    override fun onReset() = history.clear()

    override fun onDrawFrame(canvas: Canvas, frame: AudioFrame) {
        val rowGap = height * 0.6f / DEPTH
        val amp = height * 0.4f
        history.forEachIndexed { index, values ->
            val age = history.size - 1 - index
            val base = height - age * rowGap
            path.reset()
            for (i in values.indices) {
                val x = width * i.toFloat() / (values.size - 1)
                val y = base - values[i] * amp
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            canvas.drawPath(path, stroke(withAlpha(blend(age.toFloat() / DEPTH), 1f - age.toFloat() / DEPTH), dp(1.2f)))
        }
    }

    private companion object {
        const val DEPTH = 24
    }
}
