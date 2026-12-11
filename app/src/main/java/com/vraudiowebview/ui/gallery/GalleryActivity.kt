package com.vraudiowebview.ui.gallery

import android.os.Bundle
import android.view.View
import android.widget.HorizontalScrollView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityOptionsCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.color.MaterialColors
import com.vraudiowebview.R
import com.vraudiowebview.ui.common.Motion
import com.vraudiowebview.ui.common.PreviewPlayback
import com.vraudiowebview.ui.detail.DetailActivity
import io.github.vivekkumar9798.audiowebview.catalog.VisualizerType
import io.github.vivekkumar9798.audiowebview.visualizer.bar.EqualizerVisualizer

/** Home screen: every visualizer as a card with its own play button, filterable by category. */
class GalleryActivity : AppCompatActivity() {

    private val playback = PreviewPlayback(this)
    private val adapter = VisualizerAdapter(onPlayClick = ::togglePlay, onOpen = ::openDetail)

    private lateinit var list: RecyclerView
    private lateinit var nowPlaying: View
    private lateinit var nowPlayingName: TextView
    private lateinit var nowPlayingEq: EqualizerVisualizer
    private var listBottomPadding = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_gallery)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        findViewById<TextView>(R.id.subtitle).text =
            getString(R.string.gallery_subtitle, VisualizerType.entries.size)
        list = findViewById(R.id.list)
        list.layoutManager = GridLayoutManager(this, 2)
        list.adapter = adapter
        listBottomPadding = list.paddingBottom

        nowPlaying = findViewById(R.id.nowPlaying)
        nowPlayingName = findViewById(R.id.nowPlayingName)
        nowPlayingEq = findViewById(R.id.nowPlayingEq)
        val primary = MaterialColors.getColor(nowPlaying, com.google.android.material.R.attr.colorPrimary)
        nowPlayingEq.color = primary
        nowPlayingEq.secondaryColor = primary
        findViewById<View>(R.id.nowPlayingStop).setOnClickListener { stopPlayback() }
        nowPlaying.setOnClickListener { adapter.playing?.let { openDetail(it, nowPlaying) } }

        setUpFilters(findViewById(R.id.chips))
    }

    private fun setUpFilters(group: ChipGroup) {
        val filters = listOf<VisualizerType.Category?>(null) + VisualizerType.Category.entries
        filters.forEach { category ->
            val count = VisualizerType.entries.count { category == null || it.category == category }
            val chip = Chip(this).apply {
                id = View.generateViewId()
                text = "${category?.displayName ?: getString(R.string.filter_all)} ($count)"
                isCheckable = true
                isCheckedIconVisible = false
                tag = category
            }
            group.addView(chip)
            if (category == null) chip.isChecked = true
        }
        group.setOnCheckedStateChangeListener { g, ids ->
            val chip = ids.firstOrNull()?.let { g.findViewById<Chip>(it) }
            chip?.let { scrollChipIntoView(it) }
            val category = chip?.tag as VisualizerType.Category?
            val filtered = VisualizerType.entries.filter { category == null || it.category == category }
            if (adapter.playing !in filtered) stopPlayback()
            adapter.submit(filtered)
            list.scrollToPosition(0)
            list.scheduleLayoutAnimation()
        }
    }

    /** Centers the selected chip so it is never cut off at the screen edge. */
    private fun scrollChipIntoView(chip: Chip) {
        val scroller = findViewById<HorizontalScrollView>(R.id.chipScroll)
        val target = chip.left + chip.width / 2 - scroller.width / 2
        scroller.smoothScrollTo(target.coerceAtLeast(0), 0)
    }

    private fun togglePlay(type: VisualizerType) {
        if (adapter.playing == type) {
            stopPlayback()
        } else {
            playback.play { session ->
                adapter.setPlaying(type, session)
                showNowPlaying(type, session)
            }
        }
    }

    private fun showNowPlaying(type: VisualizerType, session: Int) {
        nowPlayingEq.setPlayer(session)
        if (nowPlaying.visibility == View.VISIBLE) {
            Motion.crossfade(nowPlayingName) { nowPlayingName.text = type.displayName }
        } else {
            nowPlayingName.text = type.displayName
        }
        Motion.slideUpIn(nowPlaying)
        nowPlaying.post {
            list.updatePadding(bottom = listBottomPadding + nowPlaying.height + resources.getDimensionPixelSize(R.dimen.now_playing_gap))
        }
    }

    private fun stopPlayback() {
        playback.stop()
        adapter.setPlaying(null, null)
        nowPlayingEq.release()
        Motion.slideDownOut(nowPlaying)
        list.updatePadding(bottom = listBottomPadding)
    }

    private fun openDetail(type: VisualizerType, from: View) {
        val options = ActivityOptionsCompat.makeScaleUpAnimation(from, 0, 0, from.width, from.height)
        startActivity(DetailActivity.intent(this, type), options.toBundle())
    }

    override fun onStop() {
        super.onStop()
        stopPlayback()
    }

    override fun onDestroy() {
        playback.release()
        super.onDestroy()
    }
}
