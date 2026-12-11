package com.vraudiowebview.ui.common

import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout

/** Adds [child] behind the other children, stretched to all four edges of this layout. */
fun ConstraintLayout.addFilling(child: View) {
    if (child.id == View.NO_ID) child.id = View.generateViewId()
    val params = ConstraintLayout.LayoutParams(
        ConstraintLayout.LayoutParams.MATCH_CONSTRAINT,
        ConstraintLayout.LayoutParams.MATCH_CONSTRAINT,
    ).apply {
        startToStart = ConstraintLayout.LayoutParams.PARENT_ID
        endToEnd = ConstraintLayout.LayoutParams.PARENT_ID
        topToTop = ConstraintLayout.LayoutParams.PARENT_ID
        bottomToBottom = ConstraintLayout.LayoutParams.PARENT_ID
    }
    addView(child, 0, params)
}
