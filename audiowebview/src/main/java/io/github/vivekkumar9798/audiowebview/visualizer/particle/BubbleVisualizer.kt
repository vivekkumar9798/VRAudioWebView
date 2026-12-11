package io.github.vivekkumar9798.audiowebview.visualizer.particle

import android.content.Context
import android.graphics.Canvas
import android.util.AttributeSet
import io.github.vivekkumar9798.audiowebview.base.BaseVisualizer
import io.github.vivekkumar9798.audiowebview.core.AudioFrame
import kotlin.math.sin
import kotlin.random.Random

/** Bubbles rise from the bottom, bigger on bass. */
class BubbleVisualizer @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : BaseVisualizer(context, attrs, defStyleAttr) {
    private class B(var x: Float, var y: Float, val r: Float, val speed: Float, val phase: Float, val c: Float)

    private val bubbles = ArrayList<B>()
    private var debt = 0f
    override val animated: Boolean get() = true

    override fun onReset() = bubbles.clear()

    override fun onDrawFrame(canvas: Canvas, frame: AudioFrame) {
        debt += frameDelta * (2f + frame.level * 25f)
        while (debt >= 1f && bubbles.size < 80) {
            debt -= 1f
            val r = dp(3f) + frame.bass * dp(14f) * Random.nextFloat()
            bubbles += B(Random.nextFloat() * width, height + r, r, height * (0.2f + Random.nextFloat() * 0.4f), Random.nextFloat() * 6f, Random.nextFloat())
        }
        debt = debt.coerceAtMost(1f)
        val it = bubbles.iterator()
        while (it.hasNext()) {
            val b = it.next()
            b.y -= b.speed * frameDelta * (1 + frame.level)
            val x = b.x + sin(frame.time * 2 + b.phase) * dp(6f)
            if (b.y < -b.r) it.remove()
            else canvas.drawCircle(x, b.y, b.r, stroke(withAlpha(blend(b.c), 0.85f), dp(1.5f)))
        }
    }
}
