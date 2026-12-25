package com.crowbuilt.app

import android.app.Activity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout

object CrowNav {
    fun wrap(activity: Activity, content: View): View {
        val container = FrameLayout(activity)
        container.addView(content, FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT))
        return container
    }
}
