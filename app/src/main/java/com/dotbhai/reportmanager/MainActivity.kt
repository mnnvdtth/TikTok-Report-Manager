
package com.dotbhai.reportmanager

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.gravity = Gravity.CENTER
        layout.setPadding(32, 32, 32, 32)
        layout.setBackgroundColor(Color.WHITE)

        val title = TextView(this)
        title.text = "TikTok Report Manager"
        title.textSize = 25f
        title.setTextColor(Color.BLACK)
        title.gravity = Gravity.CENTER

        val description = TextView(this)
        description.text = "إدارة ومتابعة البلاغات الرسمية"
        description.textSize = 18f
        description.gravity = Gravity.CENTER
        description.setTextColor(Color.DKGRAY)

        layout.addView(title)
        layout.addView(description)

        setContentView(layout)
    }
}

