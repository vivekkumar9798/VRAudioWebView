package com.vraudiowebview.ui.common

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import com.google.android.material.snackbar.Snackbar
import com.vraudiowebview.R
import com.vraudiowebview.audio.DemoTonePlayer
import io.github.vivekkumar9798.audiowebview.util.VisualizerPermission

class PreviewPlayback(private val activity: ComponentActivity) {
    private var player: DemoTonePlayer? = null
    private var pending: ((Int) -> Boolean)? = null
    private var requesting = false

    private val permission = activity.registerForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        requesting = false
        val onReady = pending
        pending = null
        when {
            granted && onReady != null -> startNow(onReady)
            granted -> snackbar(R.string.permission_granted)
            canAskAgain() -> snackbar(R.string.permission_needed)
            else -> snackbar(R.string.permission_blocked, R.string.action_settings) { openAppSettings() }
        }
    }

    val isPlaying: Boolean get() = player?.isPlaying == true

    fun play(onReady: (audioSessionId: Int) -> Boolean) {
        when {
            VisualizerPermission.isGranted(activity) -> startNow(onReady)
            requesting -> Unit
            canAskAgain() -> snackbar(R.string.permission_rationale, R.string.action_allow) { request(onReady) }
            else -> request(onReady)
        }
    }

    fun stop() {
        player?.stop()
    }

    fun release() {
        player?.release()
        player = null
    }

    private fun request(onReady: (Int) -> Boolean) {
        if (requesting) return
        requesting = true
        pending = onReady
        permission.launch(VisualizerPermission.PERMISSION)
    }

    private fun canAskAgain(): Boolean =
        activity.shouldShowRequestPermissionRationale(VisualizerPermission.PERMISSION)

    private fun startNow(onReady: (Int) -> Boolean) {
        val p = try {
            (player ?: DemoTonePlayer().also { player = it }).apply { start() }
        } catch (e: RuntimeException) {
            Log.w(TAG, "Could not start demo audio", e)
            release()
            snackbar(R.string.audio_unavailable)
            return
        }
        if (!onReady(p.audioSessionId)) {
            p.stop()
            snackbar(R.string.visualizer_unavailable)
        }
    }

    private fun openAppSettings() {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", activity.packageName, null))
        try {
            activity.startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            activity.startActivity(Intent(Settings.ACTION_SETTINGS))
        }
    }

    private fun snackbar(@StringRes text: Int, @StringRes action: Int? = null, onAction: (() -> Unit)? = null) {
        val bar = Snackbar.make(
            activity.findViewById(android.R.id.content),
            text,
            if (action != null) ACTION_DURATION_MS else Snackbar.LENGTH_LONG,
        )
        if (action != null && onAction != null) bar.setAction(action) { onAction() }
        bar.show()
    }

    private companion object {
        const val TAG = "PreviewPlayback"
        const val ACTION_DURATION_MS = 6000
    }
}
