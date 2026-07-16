package com.example.dtrepro

import android.app.Activity
import android.os.Bundle
import android.util.Log
import android.util.TypedValue
import android.view.Gravity
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

/**
 * Classic-View twin of the Compose repro screen: 24 overlapping full-screen
 * hidden chains (16 nested clickable LinearLayouts each, alpha=0 on top) under
 * a scrollable 60-row list. No Compose anywhere on this screen.
 */
class XmlActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        MainThreadWatchdog.start()
        Log.i("DTREPRO", "home_ready")

        val match = ViewGroup.LayoutParams.MATCH_PARENT
        val root = FrameLayout(this)

        repeat(24) { screen ->
            var top: LinearLayout? = null
            var current: LinearLayout? = null
            repeat(16) {
                val layer = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    isClickable = true
                    setOnClickListener {}
                }
                if (top == null) top = layer
                current?.addView(layer, LinearLayout.LayoutParams(match, match))
                current = layer
            }
            current!!.addView(
                TextView(this).apply {
                    text = "hidden screen $screen"
                    isClickable = true
                    setOnClickListener {}
                }
            )
            top!!.alpha = 0f
            root.addView(top, FrameLayout.LayoutParams(match, match))
        }

        val rowHeightPx = TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP, 130f, resources.displayMetrics
        ).toInt()
        val column = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        repeat(60) { i ->
            column.addView(
                TextView(this).apply {
                    text = "Row $i"
                    gravity = Gravity.CENTER_VERTICAL
                    setPadding(rowHeightPx / 4, 0, 0, 0)
                    isClickable = true
                    setOnClickListener {}
                    setBackgroundColor(if (i % 2 == 0) 0xFFEEEEEE.toInt() else 0xFFFFFFFF.toInt())
                },
                LinearLayout.LayoutParams(match, rowHeightPx)
            )
        }
        val scroll = ScrollView(this).apply {
            addView(column, ViewGroup.LayoutParams(match, ViewGroup.LayoutParams.WRAP_CONTENT))
        }
        root.addView(scroll, FrameLayout.LayoutParams(match, match))

        setContentView(root)
    }
}
