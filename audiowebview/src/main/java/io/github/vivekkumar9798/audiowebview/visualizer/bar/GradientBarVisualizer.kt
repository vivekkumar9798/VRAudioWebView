package io.github.vivekkumar9798.audiowebview.visualizer.bar

import android.content.Context
import android.graphics.Canvas
import android.util.AttributeSet
import io.github.vivekkumar9798.audiowebview.base.BaseVisualizer
import io.github.vivekkumar9798.audiowebview.core.AudioFrame
import android.graphics.LinearGradient
import android.graphics.Shader

/** Spectrum bars filled with a vertical gradient. */
class GradientBarVisualizer @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : BaseVisualizer(context, attrs, defStyleAttr) {
    private var gradient: LinearGradient? = null
    private var gradientKey = 0L

    override fun onDrawFrame(canvas: Canvas, frame: AudioFrame) {
        val key = height.toLong() * 31 + color * 17L + secondaryColor
        if (gradient == null || key != gradientKey) {
            gradient = LinearGradient(0f, height.toFloat(), 0f, 0f, color, secondaryColor, Shader.TileMode.CLAMP)
            gradientKey = key
        }
        val n = bars(28)
        val gap = dp(3f)
        val bw = (width - gap * (n - 1)) / n
        val v = bandValues(n)
        val p = fill(color)
        p.shader = gradient
        for (i in 0 until n) {
            val x = i * (bw + gap)
            canvas.drawRoundRect(x, height * (1 - v[i]), x + bw, height.toFloat(), dp(2f), dp(2f), p)
        }
        p.shader = null
    }
}
