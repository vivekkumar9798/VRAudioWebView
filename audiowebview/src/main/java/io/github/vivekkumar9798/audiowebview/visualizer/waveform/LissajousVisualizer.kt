package io.github.vivekkumar9798.audiowebview.visualizer.waveform

import android.content.Context
import android.graphics.Canvas
import android.util.AttributeSet
import io.github.vivekkumar9798.audiowebview.base.BaseVisualizer
import io.github.vivekkumar9798.audiowebview.core.AudioFrame
import android.graphics.Path

/** X-Y plot of the waveform against a delayed copy of itself. */
class LissajousVisualizer @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : BaseVisualizer(context, attrs, defStyleAttr) {
    private val path = Path()

    override fun onDrawFrame(canvas: Canvas, frame: AudioFrame) {
        val wave = frame.waveform
        if (wave.size < 16) return
        val r = minSide * 0.45f
        val offset = wave.size / 8
        val step = maxOf(1, wave.size / 400)
        path.reset()
        var i = 0
        while (i < wave.size) {
            val x = centerX + wave[i] * r
            val y = centerY + wave[(i + offset) % wave.size] * r
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            i += step
        }
        canvas.drawPath(path, stroke(withAlpha(color, 0.85f), dp(1.5f)))
    }
}
