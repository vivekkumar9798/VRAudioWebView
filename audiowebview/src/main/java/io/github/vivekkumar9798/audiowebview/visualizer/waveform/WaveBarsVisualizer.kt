package io.github.vivekkumar9798.audiowebview.visualizer.waveform

import android.content.Context
import android.graphics.Canvas
import android.util.AttributeSet
import io.github.vivekkumar9798.audiowebview.base.AudioVisualizerView
import io.github.vivekkumar9798.audiowebview.core.AudioFrame
import kotlin.math.sqrt

class WaveBarsVisualizer @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : AudioVisualizerView(context, attrs, defStyleAttr) {

    override fun onDrawFrame(canvas: Canvas, frame: AudioFrame) {
        val samples = frame.waveform
        if (samples.isEmpty()) return
        val count = bars(48)
        val slot = width.toFloat() / count
        val thickness = slot * 0.6f
        val floor = thickness / 2f
        for (b in 0 until count) {
            val from = b * samples.size / count
            val to = maxOf(from + 1, (b + 1) * samples.size / count)
            var energy = 0f
            for (k in from until to) energy += samples[k] * samples[k]
            val loudness = sqrt(energy / (to - from)).coerceAtMost(1f)
            val half = maxOf(floor, loudness * (centerY - floor) * 1.4f).coerceAtMost(centerY - floor)
            val x = slot * b + slot / 2f
            canvas.drawLine(x, centerY - half, x, centerY + half, stroke(blend(b / (count - 1f)), thickness))
        }
    }
}
