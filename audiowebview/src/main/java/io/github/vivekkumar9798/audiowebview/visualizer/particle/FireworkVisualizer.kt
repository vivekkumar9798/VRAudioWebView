package io.github.vivekkumar9798.audiowebview.visualizer.particle

import android.content.Context
import android.graphics.Canvas
import android.util.AttributeSet
import io.github.vivekkumar9798.audiowebview.base.BaseVisualizer
import io.github.vivekkumar9798.audiowebview.core.AudioFrame
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/** A burst of sparks explodes on every beat. */
class FireworkVisualizer @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : BaseVisualizer(context, attrs, defStyleAttr) {
    private class Spark(var x: Float, var y: Float, var vx: Float, var vy: Float, var life: Float, val c: Float)

    private val sparks = ArrayList<Spark>()
    override val animated: Boolean get() = true

    override fun onBeat(frame: AudioFrame) {
        val cx = width * (0.2f + Random.nextFloat() * 0.6f)
        val cy = height * (0.2f + Random.nextFloat() * 0.4f)
        val c = Random.nextFloat()
        repeat(40) {
            val a = Random.nextFloat() * 6.2832f
            val s = minSide * (0.4f + Random.nextFloat() * 0.6f)
            sparks += Spark(cx, cy, cos(a) * s, sin(a) * s, 1f, c)
        }
    }

    override fun onReset() = sparks.clear()

    override fun onDrawFrame(canvas: Canvas, frame: AudioFrame) {
        val dt = frameDelta
        val it = sparks.iterator()
        while (it.hasNext()) {
            val s = it.next()
            s.vx *= 1 - dt * 1.5f
            s.vy = s.vy * (1 - dt * 1.5f) + height * 0.6f * dt
            s.x += s.vx * dt
            s.y += s.vy * dt
            s.life -= dt * 0.8f
            if (s.life <= 0f) it.remove()
            else canvas.drawCircle(s.x, s.y, dp(2f) * s.life + dp(0.5f), fill(withAlpha(blend(s.c), s.life)))
        }
        canvas.drawRect(0f, height - dp(3f), width * frame.level, height.toFloat(), fill(withAlpha(color, 0.6f)))
    }
}
