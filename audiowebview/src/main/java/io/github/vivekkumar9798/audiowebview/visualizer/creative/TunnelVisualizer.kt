package io.github.vivekkumar9798.audiowebview.visualizer.creative

import android.content.Context
import android.graphics.Canvas
import android.util.AttributeSet
import io.github.vivekkumar9798.audiowebview.base.BaseVisualizer
import io.github.vivekkumar9798.audiowebview.core.AudioFrame

/** Squares zoom toward you like a tunnel, faster when loud. */
class TunnelVisualizer @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : BaseVisualizer(context, attrs, defStyleAttr) {
    private var phase = 0f
    override val animated: Boolean get() = true

    override fun onDrawFrame(canvas: Canvas, frame: AudioFrame) {
        phase = (phase + frameDelta * (0.15f + frame.level * 1.2f)) % 1f
        val maxHalfW = width / 2f
        val maxHalfH = height / 2f
        for (k in 0 until RINGS) {
            val t = (k.toFloat() / RINGS + phase) % 1f
            val s = t * t
            canvas.drawRect(centerX - maxHalfW * s, centerY - maxHalfH * s, centerX + maxHalfW * s, centerY + maxHalfH * s,
                stroke(withAlpha(blend(t), t), dp(1f) + t * dp(2f) * (1 + frame.bass)))
        }
    }

    private companion object {
        const val RINGS = 10
    }
}
