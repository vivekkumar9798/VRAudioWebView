package io.github.vivekkumar9798.audiowebview.visualizer.spectrum

import android.content.Context
import android.graphics.Canvas
import android.util.AttributeSet
import io.github.vivekkumar9798.audiowebview.base.BaseVisualizer
import io.github.vivekkumar9798.audiowebview.core.AudioFrame
import android.graphics.Bitmap
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import io.github.vivekkumar9798.audiowebview.core.AudioFrame.Companion.BAND_COUNT

/** Scrolling heat map of the spectrum over time. */
class SpectrogramVisualizer @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : BaseVisualizer(context, attrs, defStyleAttr) {
    private val cols = 120
    private val rows = BAND_COUNT
    private val pixels = IntArray(cols * rows)
    private val bitmap: Bitmap = Bitmap.createBitmap(cols, rows, Bitmap.Config.ARGB_8888)
    private val src = Rect(0, 0, cols, rows)
    private val dst = RectF()
    private val bitmapPaint = Paint(Paint.FILTER_BITMAP_FLAG)

    override fun onAudioUpdate(frame: AudioFrame) {
        for (r in 0 until rows) {
            val rowStart = r * cols
            System.arraycopy(pixels, rowStart + 1, pixels, rowStart, cols - 1)
            val v = frame.bands[rows - 1 - r]
            pixels[rowStart + cols - 1] = withAlpha(blend(v), v)
        }
    }

    override fun onReset() = pixels.fill(0)

    override fun onDrawFrame(canvas: Canvas, frame: AudioFrame) {
        bitmap.setPixels(pixels, 0, cols, 0, 0, cols, rows)
        dst.set(0f, 0f, width.toFloat(), height.toFloat())
        canvas.drawBitmap(bitmap, src, dst, bitmapPaint)
    }
}
