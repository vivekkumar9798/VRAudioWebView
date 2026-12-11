package com.vraudiowebview.ui.common

import android.view.View
import android.view.animation.DecelerateInterpolator
import android.view.animation.OvershootInterpolator

object Motion {
    const val SHORT = 180L
    const val MEDIUM = 280L

    fun pop(view: View) {
        view.animate().cancel()
        view.scaleX = 0.8f
        view.scaleY = 0.8f
        view.animate()
            .scaleX(1f)
            .scaleY(1f)
            .setDuration(MEDIUM)
            .setInterpolator(OvershootInterpolator(3f))
            .start()
    }

    fun fadeTo(view: View, alpha: Float) {
        view.animate().alpha(alpha).setDuration(MEDIUM).setInterpolator(DecelerateInterpolator()).start()
    }

    fun slideUpIn(view: View) {
        view.animate().cancel()
        if (view.visibility != View.VISIBLE) {
            view.translationY = view.height.toFloat() + view.resources.displayMetrics.density * 32
            view.alpha = 0f
            view.visibility = View.VISIBLE
        }
        view.animate()
            .translationY(0f)
            .alpha(1f)
            .setDuration(MEDIUM)
            .setInterpolator(OvershootInterpolator(0.8f))
            .start()
    }

    fun slideDownOut(view: View) {
        if (view.visibility != View.VISIBLE) return
        view.animate().cancel()
        view.animate()
            .translationY(view.height.toFloat() + view.resources.displayMetrics.density * 32)
            .alpha(0f)
            .setDuration(SHORT)
            .withEndAction { view.visibility = View.INVISIBLE }
            .start()
    }

    fun crossfade(view: View, change: () -> Unit) {
        view.animate().cancel()
        view.animate().alpha(0f).setDuration(SHORT / 2).withEndAction {
            change()
            view.animate().alpha(1f).setDuration(SHORT).start()
        }.start()
    }
}
