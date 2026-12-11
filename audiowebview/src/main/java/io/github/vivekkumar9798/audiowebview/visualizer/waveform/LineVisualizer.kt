package io.github.vivekkumar9798.audiowebview.visualizer.waveform

import android.content.Context
import android.graphics.Canvas
import android.util.AttributeSet
import io.github.vivekkumar9798.audiowebview.R
import io.github.vivekkumar9798.audiowebview.base.BaseVisualizer
import io.github.vivekkumar9798.audiowebview.core.AudioFrame

/** Continuous waveform line. */
class LineVisualizer @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : BaseVisualizer(context, attrs, defStyleAttr) {

    private var points = FloatArray(0)
    private var strokeFactor = STROKE_UNIT

    init {
        val a = context.obtainStyledAttributes(attrs, R.styleable.LineVisualizer, defStyleAttr, 0)
        try {
            setStrokeWidth(a.getInt(R.styleable.LineVisualizer_avw_strokeWidth, 1))
        } finally {
            a.recycle()
        }
    }

    /** Line thickness on a 1..10 scale, relative to the view height. */
    fun setStrokeWidth(strokeWidth: Int) {
        strokeFactor = strokeWidth.coerceIn(1, 10) * STROKE_UNIT
        invalidate()
    }

    override fun onDrawFrame(canvas: Canvas, frame: AudioFrame) {
        val wave = frame.waveform
        if (wave.size < 2) return
        if (points.size < wave.size * 4) points = FloatArray(wave.size * 4)
        val p = stroke(color, height * strokeFactor)
        val w = width.toFloat()
        val amp = height / 3f
        val last = wave.size - 1
        for (i in 0 until last) {
            points[i * 4] = w * i / last
            points[i * 4 + 1] = centerY + wave[i] * amp
            points[i * 4 + 2] = w * (i + 1) / last
            points[i * 4 + 3] = centerY + wave[i + 1] * amp
        }
        canvas.drawLines(points, 0, last * 4, p)
    }

    private companion object {
        const val STROKE_UNIT = 0.005f
    }
}
