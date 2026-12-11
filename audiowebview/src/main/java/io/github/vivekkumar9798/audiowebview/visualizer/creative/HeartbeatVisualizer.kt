package io.github.vivekkumar9798.audiowebview.visualizer.creative

import android.content.Context
import android.graphics.Canvas
import android.util.AttributeSet
import io.github.vivekkumar9798.audiowebview.base.BaseVisualizer
import io.github.vivekkumar9798.audiowebview.core.AudioFrame
import android.graphics.Path

/** Scrolling heart-monitor line that spikes on every beat. */
class HeartbeatVisualizer @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : BaseVisualizer(context, attrs, defStyleAttr) {
    private val samples = FloatArray(160)
    private var head = 0
    private var pending = ArrayDeque<Float>()
    private var carry = 0f
    private val path = Path()
    override val animated: Boolean get() = true

    override fun onBeat(frame: AudioFrame) {
        val a = 0.5f + frame.bass * 0.5f
        for (v in SPIKE) pending.addLast(v * a)
    }

    override fun onReset() {
        samples.fill(0f)
        pending.clear()
    }

    override fun onDrawFrame(canvas: Canvas, frame: AudioFrame) {
        carry += frameDelta * 90f
        while (carry >= 1f) {
            carry -= 1f
            samples[head] = pending.removeFirstOrNull() ?: 0f
            head = (head + 1) % samples.size
        }
        val n = samples.size
        path.reset()
        for (i in 0 until n) {
            val v = samples[(head + i) % n]
            val x = width * i.toFloat() / (n - 1)
            val y = centerY - v * height * 0.42f
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        canvas.drawPath(path, stroke(withAlpha(color, 0.25f), lineWidth * 4))
        canvas.drawPath(path, stroke(color))
        val last = samples[(head + n - 1) % n]
        canvas.drawCircle(width.toFloat() - dp(3f), centerY - last * height * 0.42f, dp(3f), fill(secondaryColor))
    }

    private companion object {
        val SPIKE = floatArrayOf(0.1f, 0.2f, 0f, -0.3f, 1f, -0.7f, 0.2f, 0.35f, 0.15f, 0f)
    }
}
