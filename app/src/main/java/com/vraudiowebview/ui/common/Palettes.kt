package com.vraudiowebview.ui.common

import io.github.vivekkumar9798.audiowebview.base.BaseVisualizer

/** Color pairs (main, accent) used by the demo screens. */
object Palettes {

    val all: List<Pair<Int, Int>> = listOf(
        0xFF6750A4.toInt() to 0xFFFF8A65.toInt(),
        0xFF00897B.toInt() to 0xFFFFD54F.toInt(),
        0xFF1E88E5.toInt() to 0xFFEC407A.toInt(),
        0xFFF4511E.toInt() to 0xFF8E24AA.toInt(),
        0xFF43A047.toInt() to 0xFF29B6F6.toInt(),
        0xFF212121.toInt() to 0xFF9E9E9E.toInt(),
    )

    /** Default palette for a catalog position, so each card looks a little different. */
    fun defaultIndexFor(ordinal: Int): Int = ordinal % (all.size - 1)

    fun apply(visualizer: BaseVisualizer, index: Int) {
        val (main, accent) = all[index]
        visualizer.color = main
        visualizer.secondaryColor = accent
    }
}
