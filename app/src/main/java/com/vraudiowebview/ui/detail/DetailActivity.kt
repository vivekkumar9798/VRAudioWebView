package com.vraudiowebview.ui.detail

import android.content.Context
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.helper.widget.Flow
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.constraintlayout.widget.Group
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.button.MaterialButton
import com.google.android.material.color.MaterialColors
import com.google.android.material.materialswitch.MaterialSwitch
import com.google.android.material.slider.Slider
import com.vraudiowebview.R
import com.vraudiowebview.ui.common.Motion
import com.vraudiowebview.ui.common.Palettes
import com.vraudiowebview.ui.common.PreviewPlayback
import com.vraudiowebview.ui.common.addFilling
import io.github.vivekkumar9798.audiowebview.base.BaseVisualizer
import io.github.vivekkumar9798.audiowebview.catalog.VisualizerType

/** One visualizer full size, with play/pause, previous/next, palette, speed and bar count. */
class DetailActivity : AppCompatActivity() {

    private val playback = PreviewPlayback(this)
    private val types = VisualizerType.entries

    private lateinit var stage: ConstraintLayout
    private lateinit var status: TextView
    private lateinit var description: TextView
    private lateinit var title: TextView
    private lateinit var subtitle: TextView
    private lateinit var playButton: MaterialButton
    private lateinit var barsGroup: Group
    private lateinit var barsValue: TextView
    private lateinit var barSlider: Slider
    private lateinit var speedSlider: Slider
    private lateinit var speedValue: TextView
    private lateinit var sensitivitySlider: Slider
    private lateinit var sensitivityValue: TextView
    private lateinit var smoothingSlider: Slider
    private lateinit var smoothingValue: TextView
    private lateinit var mirrorSwitch: MaterialSwitch
    private lateinit var flipSwitch: MaterialSwitch
    private lateinit var freezeSwitch: MaterialSwitch
    private val swatches = mutableListOf<View>()

    private var index = 0
    private var paletteIndex = 0
    private var visualizer: BaseVisualizer? = null
    private var sessionId: Int? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_detail)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        stage = findViewById(R.id.stage)
        status = findViewById(R.id.status)
        description = findViewById(R.id.description)
        title = findViewById(R.id.title)
        subtitle = findViewById(R.id.subtitle)
        playButton = findViewById(R.id.playButton)
        barsGroup = findViewById(R.id.barsGroup)
        barsValue = findViewById(R.id.barsValue)
        barSlider = findViewById(R.id.barSlider)
        speedSlider = findViewById(R.id.speedSlider)
        speedValue = findViewById(R.id.speedValue)
        sensitivitySlider = findViewById(R.id.sensitivitySlider)
        sensitivityValue = findViewById(R.id.sensitivityValue)
        smoothingSlider = findViewById(R.id.smoothingSlider)
        smoothingValue = findViewById(R.id.smoothingValue)
        mirrorSwitch = findViewById(R.id.mirrorSwitch)
        flipSwitch = findViewById(R.id.flipSwitch)
        freezeSwitch = findViewById(R.id.freezeSwitch)

        val start = intent.getStringExtra(EXTRA_TYPE)?.let { name -> types.firstOrNull { it.name == name } }
        index = savedInstanceState?.getInt(STATE_INDEX) ?: types.indexOf(start ?: types.first())
        paletteIndex = savedInstanceState?.getInt(STATE_PALETTE) ?: Palettes.defaultIndexFor(index)

        findViewById<View>(R.id.backButton).setOnClickListener { finish() }
        findViewById<View>(R.id.prevButton).setOnClickListener {
            Motion.pop(it)
            show((index - 1 + types.size) % types.size, keepPalette = false, direction = -1)
        }
        findViewById<View>(R.id.nextButton).setOnClickListener {
            Motion.pop(it)
            show((index + 1) % types.size, keepPalette = false, direction = 1)
        }
        playButton.setOnClickListener { if (sessionId != null) pause() else playback.play(::onPlaying) }
        barSlider.addOnChangeListener { _, value, _ ->
            visualizer?.barCount = value.toInt()
            updateBarsLabel()
        }
        speedSlider.addOnChangeListener { _, _, _ -> applyControls() }
        sensitivitySlider.addOnChangeListener { _, _, _ -> applyControls() }
        smoothingSlider.addOnChangeListener { _, _, _ -> applyControls() }
        mirrorSwitch.setOnCheckedChangeListener { _, _ -> applyControls() }
        flipSwitch.setOnCheckedChangeListener { _, _ -> applyControls() }
        freezeSwitch.setOnCheckedChangeListener { _, _ -> applyControls() }

        buildSwatches(findViewById(R.id.swatchFlow))
        show(index, keepPalette = true, direction = 0)
        updateStatus(animate = false)
    }

    /** Swaps in the visualizer at [newIndex]; [direction] -1/1 slides it in from the left/right. */
    private fun show(newIndex: Int, keepPalette: Boolean, direction: Int) {
        index = newIndex
        if (!keepPalette) paletteIndex = Palettes.defaultIndexFor(index)
        val type = types[index]
        val distance = resources.getDimension(R.dimen.slide_distance)

        visualizer?.let { old ->
            if (direction == 0) {
                stage.removeView(old)
            } else {
                old.animate().cancel()
                old.animate()
                    .translationX(-direction * distance)
                    .alpha(0f)
                    .setDuration(Motion.SHORT)
                    .withEndAction {
                        old.release()
                        stage.removeView(old)
                    }
                    .start()
            }
        }

        val v = type.create(this)
        Palettes.apply(v, paletteIndex)
        stage.addFilling(v)
        visualizer = v
        val session = sessionId
        if (session != null) v.setPlayer(session) else v.startPreview(Float.MAX_VALUE)
        applyControls()
        if (direction != 0) {
            v.alpha = 0f
            v.translationX = direction * distance
            v.animate().translationX(0f).alpha(1f).setDuration(Motion.MEDIUM).setStartDelay(Motion.SHORT / 2).start()
        }

        val texts = {
            title.text = type.displayName
            subtitle.text = getString(R.string.detail_subtitle, type.category.displayName, index + 1, types.size)
            description.text = type.description
        }
        if (direction == 0) {
            texts()
        } else {
            Motion.crossfade(title) { texts() }
            Motion.crossfade(subtitle) {}
            Motion.crossfade(description) {}
        }
        barsGroup.visibility = if (type.usesBarCount) View.VISIBLE else View.GONE
        barSlider.value = 0f
        updateBarsLabel()
        updateSwatchSelection()
    }

    private fun onPlaying(session: Int) {
        sessionId = session
        visualizer?.setPlayer(session)
        updateStatus(animate = true)
    }

    private fun pause() {
        playback.stop()
        sessionId = null
        visualizer?.let {
            it.release()
            it.startPreview(Float.MAX_VALUE)
        }
        updateStatus(animate = true)
    }

    /** Play button and the Preview/Live pill follow whether real audio is playing. */
    private fun updateStatus(animate: Boolean) {
        val live = sessionId != null
        playButton.setText(if (live) R.string.action_pause else R.string.action_play)
        playButton.setIconResource(if (live) R.drawable.ic_pause else R.drawable.ic_play)
        status.setText(if (live) R.string.detail_hint_live else R.string.detail_hint_preview)
        val bg = MaterialColors.getColor(
            status,
            if (live) com.google.android.material.R.attr.colorPrimary else com.google.android.material.R.attr.colorSurface,
        )
        val fg = MaterialColors.getColor(
            status,
            if (live) com.google.android.material.R.attr.colorOnPrimary else com.google.android.material.R.attr.colorOnSurface,
        )
        status.backgroundTintList = ColorStateList.valueOf(bg)
        status.setTextColor(fg)
        if (animate) {
            Motion.pop(playButton)
            Motion.pop(status)
        }
    }

    private fun buildSwatches(flow: Flow) {
        val parent = flow.parent as ConstraintLayout
        val size = resources.getDimensionPixelSize(R.dimen.swatch_size)
        Palettes.all.forEachIndexed { i, (main, accent) ->
            val swatch = View(this).apply {
                id = View.generateViewId()
                background = GradientDrawable(GradientDrawable.Orientation.TL_BR, intArrayOf(main, accent)).apply {
                    shape = GradientDrawable.OVAL
                }
                contentDescription = getString(R.string.palette_item, i + 1)
                isClickable = true
                setOnClickListener {
                    Motion.pop(this)
                    paletteIndex = i
                    visualizer?.let { v -> Palettes.apply(v, i) }
                    updateSwatchSelection()
                }
            }
            parent.addView(swatch, ConstraintLayout.LayoutParams(size, size))
            swatches += swatch
        }
        flow.referencedIds = swatches.map { it.id }.toIntArray()
    }

    private fun updateSwatchSelection() {
        val ring = MaterialColors.getColor(stage, com.google.android.material.R.attr.colorOnSurface)
        val width = resources.getDimensionPixelSize(R.dimen.swatch_ring)
        swatches.forEachIndexed { i, view ->
            val d = view.background as GradientDrawable
            d.setStroke(if (i == paletteIndex) width else 0, ring)
            view.isSelected = i == paletteIndex
        }
    }

    /** Pushes every control on screen into the current visualizer. */
    private fun applyControls() {
        val v = visualizer ?: return
        v.speed = speedSlider.value
        v.sensitivity = sensitivitySlider.value
        v.smoothing = smoothingSlider.value
        v.mirrored = mirrorSwitch.isChecked
        v.flipped = flipSwitch.isChecked
        if (freezeSwitch.isChecked) v.pause() else v.resume()
        speedValue.text = getString(R.string.speed_value, speedSlider.value)
        sensitivityValue.text = getString(R.string.speed_value, sensitivitySlider.value)
        smoothingValue.text = getString(R.string.percent_value, (smoothingSlider.value * 100).toInt())
    }

    private fun updateBarsLabel() {
        val n = barSlider.value.toInt()
        barsValue.text = if (n == 0) getString(R.string.bars_auto) else n.toString()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(STATE_INDEX, index)
        outState.putInt(STATE_PALETTE, paletteIndex)
    }

    override fun onStop() {
        super.onStop()
        if (sessionId != null) pause()
    }

    override fun onDestroy() {
        playback.release()
        super.onDestroy()
    }

    companion object {
        private const val EXTRA_TYPE = "type"
        private const val STATE_INDEX = "index"
        private const val STATE_PALETTE = "palette"

        fun intent(context: Context, type: VisualizerType): Intent =
            Intent(context, DetailActivity::class.java).putExtra(EXTRA_TYPE, type.name)
    }
}
