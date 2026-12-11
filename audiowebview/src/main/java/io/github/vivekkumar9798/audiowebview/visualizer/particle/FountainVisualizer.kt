package io.github.vivekkumar9798.audiowebview.visualizer.particle

import android.content.Context
import android.graphics.Canvas
import android.util.AttributeSet
import io.github.vivekkumar9798.audiowebview.base.BaseVisualizer
import io.github.vivekkumar9798.audiowebview.core.AudioFrame
import kotlin.random.Random

/** Particles spray up from the bottom, faster and denser when loud. */
class FountainVisualizer @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : BaseVisualizer(context, attrs, defStyleAttr) {
    private class P(var x: Float, var y: Float, var vx: Float, var vy: Float, var life: Float, val c: Float)

    private val particles = ArrayList<P>()
    override val animated: Boolean get() = true

    override fun onBeat(frame: AudioFrame) = spawn(24, 1.3f)

    override fun onReset() = particles.clear()

    private fun spawn(count: Int, power: Float) {
        repeat(count) {
            if (particles.size >= MAX) return
            val speed = height * (0.8f + Random.nextFloat() * 0.6f) * power
            particles += P(centerX, height.toFloat(), (Random.nextFloat() - 0.5f) * width * 0.6f, -speed, 1f, Random.nextFloat())
        }
    }

    override fun onDrawFrame(canvas: Canvas, frame: AudioFrame) {
        spawn((frame.level * 6).toInt(), 0.6f + frame.level)
        val dt = frameDelta
        val it = particles.iterator()
        while (it.hasNext()) {
            val p = it.next()
            p.vy += height * 1.6f * dt
            p.x += p.vx * dt
            p.y += p.vy * dt
            p.life -= dt * 0.7f
            if (p.life <= 0f || p.y > height) it.remove()
            else canvas.drawCircle(p.x, p.y, dp(2.5f), fill(withAlpha(blend(p.c), p.life)))
        }
    }

    private companion object {
        const val MAX = 300
    }
}
