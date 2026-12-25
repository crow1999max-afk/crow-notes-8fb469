package com.crowbuilt.app

import android.app.Activity
import android.view.View
import android.widget.FrameLayout

object CrowNav {
    fun wrap(activity: Activity, content: View): View {
        val frame = FrameLayout(activity)
        frame.addView(content)
        return frame
    }
}
