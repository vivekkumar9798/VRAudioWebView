package io.github.vivekkumar9798.audiowebview.visualizer.waveform

import android.content.Context
import android.graphics.Canvas
import android.util.AttributeSet
import io.github.vivekkumar9798.audiowebview.base.BaseVisualizer
import io.github.vivekkumar9798.audiowebview.core.AudioFrame
import android.graphics.Path

/** Three waveform lines layered with different scales and colors. */
class LayeredWaveVisualizer @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : BaseVisualizer(context, attrs, defStyleAttr) {
    private val path = Path()

    override fun onDrawFrame(canvas: Canvas, frame: AudioFrame) {
        val n = 160
        for (layer in 2 downTo 0) {
            val scale = 1f - layer * 0.3f
            val shift = layer * 0.07f
            path.reset()
            for (i in 0..n) {
                val f = i.toFloat() / n
                val y = centerY + frame.wave((f + shift) % 1f) * height * 0.45f * scale
                if (i == 0) path.moveTo(0f, y) else path.lineTo(f * width, y)
            }
            canvas.drawPath(path, stroke(withAlpha(blend(layer / 2f), 1f - layer * 0.3f)))
        }
    }
}
