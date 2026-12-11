package io.github.vivekkumar9798.audiowebview.visualizer.circle

import android.content.Context
import android.graphics.Canvas
import android.util.AttributeSet
import io.github.vivekkumar9798.audiowebview.base.BaseVisualizer
import io.github.vivekkumar9798.audiowebview.core.AudioFrame
import android.graphics.Path
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** Waveform wrapped around a circle. */
class CircleWaveVisualizer @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : BaseVisualizer(context, attrs, defStyleAttr) {
    private val path = Path()

    override fun onDrawFrame(canvas: Canvas, frame: AudioFrame) {
        val n = 180
        val r0 = minSide * 0.3f
        path.reset()
        for (i in 0..n) {
            val f = i.toFloat() / n
            val r = r0 + frame.wave(if (f < 0.5f) f * 2 else (1 - f) * 2) * r0 * 0.55f
            val a = (2 * PI * f - PI / 2).toFloat()
            val x = centerX + cos(a) * r
            val y = centerY + sin(a) * r
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        canvas.drawPath(path, stroke(color))
    }
}
