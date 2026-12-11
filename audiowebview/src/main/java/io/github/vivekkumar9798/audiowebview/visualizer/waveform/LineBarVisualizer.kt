package io.github.vivekkumar9798.audiowebview.visualizer.waveform

import android.content.Context
import android.graphics.Canvas
import android.util.AttributeSet
import io.github.vivekkumar9798.audiowebview.R
import io.github.vivekkumar9798.audiowebview.base.BaseVisualizer
import io.github.vivekkumar9798.audiowebview.core.AudioFrame
import kotlin.math.abs
import kotlin.math.ceil

/** Vertical bars mirrored around the horizontal center line. */
class LineBarVisualizer @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : BaseVisualizer(context, attrs, defStyleAttr) {

    private var gap = DEFAULT_GAP

    /** Number of bars, clamped to 10..256. Default 50. */
    var density: Float = DEFAULT_DENSITY
        set(value) {
            field = value.coerceIn(MIN_DENSITY, MAX_DENSITY)
            gap = when {
                field >= MAX_DENSITY -> 0
                field > 180f -> 1
                else -> DEFAULT_GAP
            }
            invalidate()
        }

    init {
        val a = context.obtainStyledAttributes(attrs, R.styleable.LineBarVisualizer, defStyleAttr, 0)
        try {
            density = a.getFloat(R.styleable.LineBarVisualizer_avw_density, DEFAULT_DENSITY)
        } finally {
            a.recycle()
        }
    }

    override fun onDrawFrame(canvas: Canvas, frame: AudioFrame) {
        val wave = frame.waveform
        if (wave.isEmpty()) return
        val barWidth = width / density
        val div = wave.size / density
        val p = stroke(color, (barWidth - gap).coerceAtLeast(1f))
        p.strokeCap = android.graphics.Paint.Cap.BUTT
        for (i in 0 until density.toInt()) {
            val pos = ceil(i * div).toInt().coerceAtMost(wave.size - 1)
            val a = abs(wave[pos]) * centerY
            val x = i * barWidth + barWidth / 2
            canvas.drawLine(x, centerY - a, x, centerY + a, p)
        }
    }

    private companion object {
        const val DEFAULT_DENSITY = 50f
        const val MIN_DENSITY = 10f
        const val MAX_DENSITY = 256f
        const val DEFAULT_GAP = 4
    }
}
