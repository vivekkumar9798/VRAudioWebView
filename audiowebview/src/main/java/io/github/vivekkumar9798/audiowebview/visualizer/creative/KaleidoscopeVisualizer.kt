package io.github.vivekkumar9798.audiowebview.visualizer.creative

import android.content.Context
import android.graphics.Canvas
import android.util.AttributeSet
import io.github.vivekkumar9798.audiowebview.base.BaseVisualizer
import io.github.vivekkumar9798.audiowebview.core.AudioFrame
import android.graphics.Path
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** Waveform mirrored into eight rotating wedges. */
class KaleidoscopeVisualizer @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : BaseVisualizer(context, attrs, defStyleAttr) {
    private val path = Path()
    override val animated: Boolean get() = true

    override fun onDrawFrame(canvas: Canvas, frame: AudioFrame) {
        val m = 40
        val r0 = minSide * 0.28f
        path.reset()
        for (j in 0..m) {
            val f = j.toFloat() / m
            val a = (PI / 4 * f).toFloat()
            val r = r0 + frame.wave(f) * r0 * 0.75f
            val x = centerX + cos(a) * r
            val y = centerY + sin(a) * r
            if (j == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        val rot = frame.time * 15f
        for (s in 0 until 8) {
            canvas.save()
            canvas.rotate(rot + s * 45f, centerX, centerY)
            if (s % 2 == 1) {
                canvas.rotate(45f, centerX, centerY)
                canvas.scale(1f, -1f, centerX, centerY)
            }
            canvas.drawPath(path, stroke(blend(s / 7f)))
            canvas.restore()
        }
        canvas.drawCircle(centerX, centerY, r0 * 0.25f * (0.5f + frame.level), fill(withAlpha(secondaryColor, 0.7f)))
    }
}
