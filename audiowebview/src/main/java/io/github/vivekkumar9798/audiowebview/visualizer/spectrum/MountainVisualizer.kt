package io.github.vivekkumar9798.audiowebview.visualizer.spectrum

import android.content.Context
import android.graphics.Canvas
import android.util.AttributeSet
import io.github.vivekkumar9798.audiowebview.base.BaseVisualizer
import io.github.vivekkumar9798.audiowebview.core.AudioFrame
import android.graphics.Path

/** Three layered filled spectrum shapes for a sense of depth. */
class MountainVisualizer @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : BaseVisualizer(context, attrs, defStyleAttr) {
    private val path = Path()

    override fun onDrawFrame(canvas: Canvas, frame: AudioFrame) {
        val n = 32
        for (layer in 0 until 3) {
            val scale = 1f - layer * 0.25f
            path.reset()
            path.moveTo(0f, height.toFloat())
            for (i in 0 until n) {
                val f = i.toFloat() / (n - 1)
                val v = if (layer == 0) frame.peak(f) else frame.band((f + layer * 0.1f) % 1f)
                path.lineTo(f * width, height - v * height * scale)
            }
            path.lineTo(width.toFloat(), height.toFloat())
            path.close()
            canvas.drawPath(path, fill(withAlpha(blend(layer / 2f), 0.35f + layer * 0.25f)))
        }
    }
}
