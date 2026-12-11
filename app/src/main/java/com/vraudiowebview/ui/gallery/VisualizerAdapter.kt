package com.vraudiowebview.ui.gallery

import android.annotation.SuppressLint
import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.color.MaterialColors
import com.vraudiowebview.R
import com.vraudiowebview.ui.common.Motion
import com.vraudiowebview.ui.common.Palettes
import com.vraudiowebview.ui.common.addFilling
import io.github.vivekkumar9798.audiowebview.base.BaseVisualizer
import io.github.vivekkumar9798.audiowebview.catalog.VisualizerType

/**
 * Grid of visualizer cards. Idle cards show a dimmed preview; only the card in
 * [playing] listens to the real audio, so one plays at a time.
 */
class VisualizerAdapter(
    private val onPlayClick: (VisualizerType) -> Unit,
    private val onOpen: (VisualizerType, View) -> Unit,
) : RecyclerView.Adapter<VisualizerAdapter.Holder>() {

    private var items: List<VisualizerType> = VisualizerType.entries

    var playing: VisualizerType? = null
        private set
    private var sessionId: Int? = null

    @SuppressLint("NotifyDataSetChanged")
    fun submit(list: List<VisualizerType>) {
        items = list
        notifyDataSetChanged()
    }

    fun setPlaying(type: VisualizerType?, audioSessionId: Int?) {
        val old = playing
        playing = type
        sessionId = audioSessionId
        old?.let { notifyItemChanged(items.indexOf(it), PAYLOAD_STATE) }
        type?.let { notifyItemChanged(items.indexOf(it), PAYLOAD_STATE) }
    }

    override fun getItemCount() = items.size

    // One view type per visualizer, so each holder keeps its own visualizer view.
    override fun getItemViewType(position: Int) = items[position].ordinal

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_visualizer, parent, false)
        val type = VisualizerType.entries[viewType]
        val visualizer = type.create(parent.context)
        Palettes.apply(visualizer, Palettes.defaultIndexFor(type.ordinal))
        view.findViewById<ConstraintLayout>(R.id.container).addFilling(visualizer)
        return Holder(view, type, visualizer)
    }

    override fun onBindViewHolder(holder: Holder, position: Int) {
        holder.bind(items[position] == playing, sessionId, animate = false)
    }

    override fun onBindViewHolder(holder: Holder, position: Int, payloads: MutableList<Any>) {
        if (payloads.isEmpty()) {
            onBindViewHolder(holder, position)
        } else {
            holder.bind(items[position] == playing, sessionId, animate = true)
        }
    }

    override fun onViewRecycled(holder: Holder) {
        holder.bind(false, null, animate = false)
    }

    inner class Holder(
        view: View,
        private val type: VisualizerType,
        private val visualizer: BaseVisualizer,
    ) : RecyclerView.ViewHolder(view) {
        private val card = view as MaterialCardView
        private val playButton: MaterialButton = view.findViewById(R.id.playButton)
        private val badge: TextView = view.findViewById(R.id.badge)
        private var attachedSession: Int? = null
        private var live: Boolean? = null

        init {
            val context = view.context
            view.findViewById<TextView>(R.id.title).text =
                context.getString(R.string.item_title, type.ordinal + 1, type.displayName)
            view.findViewById<TextView>(R.id.category).text = type.category.displayName
            playButton.setOnClickListener { onPlayClick(type) }
            card.setOnClickListener { onOpen(type, card) }
        }

        fun bind(isPlaying: Boolean, session: Int?, animate: Boolean) {
            val target = if (isPlaying) session else null
            if (target == null) {
                if (attachedSession != null || !visualizer.isPreviewing) {
                    visualizer.release()
                    visualizer.startPreview()
                }
            } else if (target != attachedSession) {
                visualizer.setPlayer(target)
            }
            attachedSession = target

            if (live == isPlaying) return
            live = isPlaying
            val context = itemView.context
            playButton.setIconResource(if (isPlaying) R.drawable.ic_pause else R.drawable.ic_play)
            playButton.contentDescription = context.getString(
                if (isPlaying) R.string.action_pause_item else R.string.action_play_item,
                type.displayName,
            )
            card.isChecked = isPlaying
            badge.setText(if (isPlaying) R.string.badge_live else R.string.badge_preview)
            val bg = MaterialColors.getColor(
                badge,
                if (isPlaying) com.google.android.material.R.attr.colorPrimary else com.google.android.material.R.attr.colorSurfaceVariant,
            )
            val fg = MaterialColors.getColor(
                badge,
                if (isPlaying) com.google.android.material.R.attr.colorOnPrimary else com.google.android.material.R.attr.colorOnSurfaceVariant,
            )
            badge.backgroundTintList = ColorStateList.valueOf(bg)
            badge.setTextColor(fg)

            val alpha = if (isPlaying) 1f else PREVIEW_ALPHA
            if (animate) {
                Motion.pop(playButton)
                Motion.pop(badge)
                Motion.fadeTo(visualizer, alpha)
            } else {
                visualizer.alpha = alpha
            }
        }
    }

    private companion object {
        const val PAYLOAD_STATE = "state"
        const val PREVIEW_ALPHA = 0.55f
    }
}
