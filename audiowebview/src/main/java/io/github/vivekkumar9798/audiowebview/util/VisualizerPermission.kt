package io.github.vivekkumar9798.audiowebview.util

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat

/** Visualizer only works once RECORD_AUDIO is granted at runtime. */
object VisualizerPermission {

    const val PERMISSION: String = Manifest.permission.RECORD_AUDIO

    @JvmStatic
    fun isGranted(context: Context): Boolean =
        ContextCompat.checkSelfPermission(context, PERMISSION) == PackageManager.PERMISSION_GRANTED
}
