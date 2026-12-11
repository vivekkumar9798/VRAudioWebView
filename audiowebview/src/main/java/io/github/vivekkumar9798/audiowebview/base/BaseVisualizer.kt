package io.github.vivekkumar9798.audiowebview.base

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.media.MediaPlayer
import android.media.audiofx.Visualizer
import android.util.AttributeSet
import android.util.Log
import android.view.View
import androidx.annotation.ColorInt
import androidx.core.graphics.ColorUtils
import io.github.vivekkumar9798.audiowebview.R
import io.github.vivekkumar9798.audiowebview.core.AudioFrame
import io.github.vivekkumar9798.audiowebview.core.SharedVisualizer
import io.github.vivekkumar9798.audiowebview.core.SyntheticAudio
import kotlin.math.min

/**
 * Common logic for every visualizer: attaches to an audio session, keeps an [AudioFrame]
 * up to date and hands it to [onDrawFrame].
 *
 * Call from the main thread. The caller must hold the RECORD_AUDIO runtime permission
 * before calling [setPlayer].
 */
abstract class BaseVisualizer @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : View(context, attrs, defStyleAttr) {

    /** Shared paint; configure it with [fill] or [stroke] before each use. */
    protected val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    protected val frame = AudioFrame()

    /** The attached audiofx Visualizer, or null before [setPlayer] / after [release]. */
    var visualizer: Visualizer? = null
        private set

    private var requestedSession: Int? = null
    private var attachedSession: Int? = null
    private var lastFrameNanos = 0L
    private var lastBeatSeen = 0
    private var bandBuffer = FloatArray(0)
    private var peakBuffer = FloatArray(0)

    private var previewing = false
    private var previewDuration = 0f
    private var previewLeft = 0f
    private var previewClock = 0f
    private var synthetic: SyntheticAudio? = null

    /** Seconds since the previous drawn frame. */
    protected var frameDelta = 0f
        private set

    /** Main color. */
    @ColorInt
    var color: Int = Color.BLUE
        set(value) {
            field = value
            invalidate()
        }

    /** Second color for gradients and accents. Defaults to [color]. */
    @ColorInt
    var secondaryColor: Int = Color.BLUE
        set(value) {
            field = value
            invalidate()
        }

    /** Number of bars, dots or points. 0 keeps each visualizer's own default. */
    var barCount: Int = 0
        set(value) {
            field = if (value <= 0) 0 else value.coerceIn(4, 256)
            invalidate()
        }

    /** Stroke width in pixels for line based visualizers. */
    var lineWidth: Float = 0f
        set(value) {
            field = value
            invalidate()
        }

    /**
     * Animation speed multiplier, 0.1..5. 1 is normal, 0.5 is half speed, 2 is double.
     * Scales motion, rotation, particles, scrolling and how fast values rise and fall.
     */
    var speed: Float = 1f
        set(value) {
            field = value.coerceIn(MIN_SPEED, MAX_SPEED)
            invalidate()
        }

    /** Input gain, 0.1..5. Raise it so quiet audio still moves the visualizer. Default 1. */
    var sensitivity: Float = 1f
        set(value) {
            field = value.coerceIn(0.1f, 5f)
            frame.gain = field
            invalidate()
        }

    /** How softly values rise and fall, 0..1. 0 is snappy, 1 is very smooth. Default 0.5. */
    var smoothing: Float = 0.5f
        set(value) {
            field = value.coerceIn(0f, 1f)
            frame.smoothing = field
            invalidate()
        }

    /** Draws left-right mirrored. */
    var mirrored: Boolean = false
        set(value) {
            field = value
            invalidate()
        }

    /** Draws upside down. */
    var flipped: Boolean = false
        set(value) {
            field = value
            invalidate()
        }

    /** True between [pause] and [resume]. */
    var isPaused: Boolean = false
        private set

    /** True while attached to an audio session through [setPlayer]. */
    val isListening: Boolean get() = attachedSession != null

    /** Current smoothed loudness, 0..1. */
    val level: Float get() = frame.level

    private var beatListener: OnBeatListener? = null
    private var levelListener: OnLevelChangeListener? = null

    /** Called on every detected beat. */
    fun interface OnBeatListener {
        fun onBeat(visualizer: BaseVisualizer)
    }

    /** Called once per drawn frame with the smoothed loudness, 0..1. */
    fun interface OnLevelChangeListener {
        fun onLevelChanged(visualizer: BaseVisualizer, level: Float)
    }

    fun setOnBeatListener(listener: OnBeatListener?) {
        beatListener = listener
    }

    fun setOnLevelChangeListener(listener: OnLevelChangeListener?) {
        levelListener = listener
    }

    /** Sets [color] and [secondaryColor] together. */
    @JvmOverloads
    fun setColors(@ColorInt main: Int, @ColorInt accent: Int = main) {
        color = main
        secondaryColor = accent
    }

    /** Freezes the drawing on the current frame. Audio keeps playing; the view stays attached. */
    fun pause() {
        isPaused = true
    }

    /** Continues after [pause]. */
    fun resume() {
        if (!isPaused) return
        isPaused = false
        lastFrameNanos = 0L
        invalidate()
    }

    /** Animated visualizers redraw every frame while attached instead of only on new audio. */
    protected open val animated: Boolean get() = false

    private val listener = object : SharedVisualizer.Listener {
        override fun onWaveform(bytes: ByteArray) {
            if (isPaused) return
            frame.onWaveform(bytes)
            onAudioUpdate(frame)
            invalidate()
        }

        override fun onFft(bytes: ByteArray) {
            if (isPaused) return
            frame.onFft(bytes)
            invalidate()
        }
    }

    init {
        val a = context.obtainStyledAttributes(attrs, R.styleable.BaseVisualizer, defStyleAttr, 0)
        try {
            color = a.getColor(R.styleable.BaseVisualizer_avw_color, Color.BLUE)
            secondaryColor = a.getColor(R.styleable.BaseVisualizer_avw_secondaryColor, color)
            barCount = a.getInt(R.styleable.BaseVisualizer_avw_barCount, 0)
            lineWidth = a.getDimension(R.styleable.BaseVisualizer_avw_lineWidth, dp(2f))
            speed = a.getFloat(R.styleable.BaseVisualizer_avw_speed, 1f)
            sensitivity = a.getFloat(R.styleable.BaseVisualizer_avw_sensitivity, 1f)
            smoothing = a.getFloat(R.styleable.BaseVisualizer_avw_smoothing, 0.5f)
            mirrored = a.getBoolean(R.styleable.BaseVisualizer_avw_mirrored, false)
            flipped = a.getBoolean(R.styleable.BaseVisualizer_avw_flipped, false)
        } finally {
            a.recycle()
        }
    }

    @Deprecated(
        "Use setPlayer(audioSessionId) instead",
        ReplaceWith("setPlayer(mediaPlayer.audioSessionId)"),
    )
    fun setPlayer(mediaPlayer: MediaPlayer) = setPlayer(mediaPlayer.audioSessionId)

    /**
     * Starts listening to [audioSessionId]. Calling it again replaces the previous session.
     * Several views can watch the same session at once.
     *
     * @return true when the Visualizer was attached, false if the platform refused it
     * (missing permission, invalid session, or the effect is busy).
     */
    fun setPlayer(audioSessionId: Int): Boolean {
        release()
        requestedSession = audioSessionId
        return attachInternal()
    }

    /** Detaches from the audio session and clears the drawing. Safe to call more than once. */
    fun release() {
        requestedSession = null
        previewing = false
        isPaused = false
        detachInternal()
    }

    /**
     * Shows what this visualizer looks like without real audio: it animates on generated
     * sound for [durationSeconds], then holds the last frame. Needs no permission.
     * Ignored while attached to a player; [setPlayer] and [release] end it.
     */
    @JvmOverloads
    fun startPreview(durationSeconds: Float = 1.6f) {
        if (requestedSession != null) return
        detachInternal()
        previewing = true
        previewDuration = durationSeconds
        previewLeft = durationSeconds
        previewClock = 0f
        invalidate()
    }

    /** Ends a preview started with [startPreview] and clears the drawing. */
    fun stopPreview() {
        if (!previewing) return
        previewing = false
        detachInternal()
    }

    /** True while a preview (animating or held) is shown. */
    val isPreviewing: Boolean get() = previewing

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        if (requestedSession != null && attachedSession == null) attachInternal()
        if (previewing) {
            frame.reset()
            onReset()
            previewLeft = previewDuration
            previewClock = 0f
            lastFrameNanos = 0L
        }
    }

    override fun onDetachedFromWindow() {
        detachInternal()
        super.onDetachedFromWindow()
    }

    private fun attachInternal(): Boolean {
        val session = requestedSession ?: return false
        return try {
            visualizer = SharedVisualizer.attach(session, listener)
            attachedSession = session
            invalidate()
            true
        } catch (e: RuntimeException) {
            Log.w(TAG, "Could not attach Visualizer to session $session", e)
            false
        }
    }

    private fun detachInternal() {
        attachedSession?.let { SharedVisualizer.detach(it, listener) }
        attachedSession = null
        visualizer = null
        frame.reset()
        lastFrameNanos = 0L
        lastBeatSeen = 0
        onReset()
        invalidate()
    }

    final override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val now = System.nanoTime()
        val held = isPaused || (previewing && previewLeft <= 0f)
        frameDelta = when {
            held -> 0f
            lastFrameNanos == 0L -> 0.016f
            else -> ((now - lastFrameNanos) / 1e9f).coerceIn(0f, 0.1f)
        } * speed
        lastFrameNanos = now
        if (previewing && !held) feedPreview()
        if (!held) frame.tick(frameDelta)
        if (frame.beatCount != lastBeatSeen) {
            lastBeatSeen = frame.beatCount
            onBeat(frame)
            beatListener?.onBeat(this)
        }
        if (!held) levelListener?.onLevelChanged(this, frame.level)
        if (width > 0 && height > 0 && frame.hasData) {
            val transformed = mirrored || flipped
            if (transformed) {
                canvas.save()
                canvas.scale(if (mirrored) -1f else 1f, if (flipped) -1f else 1f, width / 2f, height / 2f)
            }
            onDrawFrame(canvas, frame)
            if (transformed) canvas.restore()
        }
        if (held) return
        if ((animated && attachedSession != null) || (previewing && previewLeft > 0f)) postInvalidateOnAnimation()
    }

    private fun feedPreview() {
        val audio = synthetic ?: SyntheticAudio().also { synthetic = it }
        previewClock += frameDelta
        previewLeft -= frameDelta
        audio.generate(previewClock)
        frame.onWaveform(audio.waveform)
        frame.onFft(audio.fft)
        onAudioUpdate(frame)
    }

    /** Draws one frame. Only called once audio data has arrived. */
    protected abstract fun onDrawFrame(canvas: Canvas, frame: AudioFrame)

    /** Called for every new waveform capture, for visualizers that keep a history. */
    protected open fun onAudioUpdate(frame: AudioFrame) = Unit

    /** Called on the first drawn frame after a beat. */
    protected open fun onBeat(frame: AudioFrame) = Unit

    /** Called when the view detaches from audio; clear any history here. */
    protected open fun onReset() = Unit

    // ---- drawing helpers ----

    protected fun dp(value: Float): Float = value * resources.displayMetrics.density

    /** Count to use: [barCount] if set, else [default]. */
    protected fun bars(default: Int): Int = if (barCount > 0) barCount else default

    /** Spectrum resampled to [count] values (buffer is reused, do not keep it). */
    protected fun bandValues(count: Int): FloatArray {
        if (bandBuffer.size != count) bandBuffer = FloatArray(count)
        return frame.sampleBands(bandBuffer)
    }

    protected fun peakValues(count: Int): FloatArray {
        if (peakBuffer.size != count) peakBuffer = FloatArray(count)
        return frame.samplePeaks(peakBuffer)
    }

    /** Color between [color] (0) and [secondaryColor] (1). */
    @ColorInt
    protected fun blend(fraction: Float): Int =
        ColorUtils.blendARGB(color, secondaryColor, fraction.coerceIn(0f, 1f))

    @ColorInt
    protected fun withAlpha(@ColorInt c: Int, alpha: Float): Int =
        ColorUtils.setAlphaComponent(c, (Color.alpha(c) * alpha.coerceIn(0f, 1f)).toInt())

    protected fun fill(@ColorInt c: Int): Paint = paint.apply {
        shader = null
        style = Paint.Style.FILL
        color = c
    }

    protected fun stroke(@ColorInt c: Int, width: Float = lineWidth): Paint = paint.apply {
        shader = null
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        strokeWidth = width
        color = c
    }

    protected val centerX: Float get() = width / 2f
    protected val centerY: Float get() = height / 2f
    protected val minSide: Float get() = min(width, height).toFloat()

    companion object {
        private const val TAG = "AudioWebView"
        const val MIN_SPEED = 0.1f
        const val MAX_SPEED = 5f
    }
}
