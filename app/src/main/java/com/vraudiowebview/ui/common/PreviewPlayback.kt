package com.vraudiowebview.ui.common

import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import com.google.android.material.snackbar.Snackbar
import com.vraudiowebview.R
import com.vraudiowebview.audio.DemoTonePlayer
import io.github.vivekkumar9798.audiowebview.util.VisualizerPermission

/**
 * Demo music plus the microphone permission the Visualizer needs.
 * Create it as a property of the activity so the permission launcher registers in time.
 */
class PreviewPlayback(private val activity: ComponentActivity) {

    private var player: DemoTonePlayer? = null
    private var pending: ((Int) -> Unit)? = null

    private val permission = activity.registerForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        val onReady = pending
        pending = null
        if (granted && onReady != null) {
            startNow(onReady)
        } else if (!granted) {
            Snackbar.make(activity.findViewById(android.R.id.content), R.string.permission_needed, Snackbar.LENGTH_LONG).show()
        }
    }

    val isPlaying: Boolean get() = player?.isPlaying == true

    /** Starts the music, asking for the permission first if needed, then calls [onReady] with the session id. */
    fun play(onReady: (audioSessionId: Int) -> Unit) {
        if (VisualizerPermission.isGranted(activity)) {
            startNow(onReady)
        } else {
            pending = onReady
            permission.launch(VisualizerPermission.PERMISSION)
        }
    }

    fun stop() {
        player?.stop()
    }

    fun release() {
        player?.release()
        player = null
    }

    private fun startNow(onReady: (Int) -> Unit) {
        val p = player ?: DemoTonePlayer().also { player = it }
        p.start()
        onReady(p.audioSessionId)
    }
}
