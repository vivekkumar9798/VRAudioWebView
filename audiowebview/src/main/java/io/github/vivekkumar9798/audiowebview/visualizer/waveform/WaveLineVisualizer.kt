package io.github.vivekkumar9798.audiowebview.visualizer.waveform

import android.content.Context
import android.graphics.Canvas
import android.graphics.Path
import android.util.AttributeSet
import io.github.vivekkumar9798.audiowebview.base.AudioVisualizerView
import io.github.vivekkumar9798.audiowebview.core.AudioFrame

class WaveLineVisualizer @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : AudioVisualizerView(context, attrs, defStyleAttr) {
    private val path = Path()

    override fun onDrawFrame(canvas: Canvas, frame: AudioFrame) {
        val samples = frame.waveform
        if (samples.size < 2) return
        val steps = minOf(samples.size - 1, (width / dp(2f)).toInt().coerceAtLeast(2))
        val reach = height * 0.42f
        path.reset()
        for (s in 0..steps) {
            val x = width * s.toFloat() / steps
            val y = centerY + samples[s * (samples.size - 1) / steps] * reach
            if (s == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        val thickness = if (lineWidth > 0f) lineWidth else dp(2f)
        canvas.drawPath(path, stroke(withAlpha(secondaryColor, 0.25f), thickness * 4f))
        canvas.drawPath(path, stroke(color, thickness))
    }
}
