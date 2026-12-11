package io.github.vivekkumar9798.audiowebview.visualizer.waveform

import android.content.Context
import android.graphics.Canvas
import android.util.AttributeSet
import io.github.vivekkumar9798.audiowebview.base.BaseVisualizer
import io.github.vivekkumar9798.audiowebview.core.AudioFrame
import android.graphics.Path

/** Waveform drawn as a filled area with an outline. */
class FilledWaveVisualizer @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : BaseVisualizer(context, attrs, defStyleAttr) {
    private val path = Path()

    override fun onDrawFrame(canvas: Canvas, frame: AudioFrame) {
        val n = bars(128)
        val amp = height * 0.45f
        path.reset()
        path.moveTo(0f, centerY)
        for (i in 0..n) {
            val f = i.toFloat() / n
            path.lineTo(f * width, centerY + frame.wave(f) * amp)
        }
        path.lineTo(width.toFloat(), centerY)
        path.close()
        canvas.drawPath(path, fill(withAlpha(secondaryColor, 0.45f)))
        canvas.drawPath(path, stroke(color))
    }
}
