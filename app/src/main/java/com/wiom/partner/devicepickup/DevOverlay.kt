package com.wiom.partner.devicepickup

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.util.TypedValue
import android.view.Gravity
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.TextView

object DevOverlay {

    fun attach(activity: Activity) {
        val dp = activity.resources.displayMetrics.density
        val size = (40 * dp).toInt()
        val margin = (12 * dp).toInt()

        val btn = TextView(activity).apply {
            text = "⚙"
            textSize = 18f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            val bg = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.parseColor("#80443152"))
                setSize(size, size)
            }
            background = bg
            elevation = 8 * dp
            setOnClickListener {
                val intent = Intent(activity, ControlDashboardActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                activity.startActivity(intent)
            }
        }

        val params = FrameLayout.LayoutParams(size, size).apply {
            gravity = Gravity.BOTTOM or Gravity.END
            setMargins(margin, margin, margin, (80 * dp).toInt())
        }

        val root = activity.findViewById<ViewGroup>(android.R.id.content)
        root.addView(btn, params)
    }
}
