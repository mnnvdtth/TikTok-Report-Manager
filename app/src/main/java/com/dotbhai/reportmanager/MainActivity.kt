package com.dotbhai.reportmanager

import android.app.Activity
import android.os.Bundle
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val message = TextView(this)
        message.text = "TikTok Report Manager"
        message.textSize = 24f
        message.setPadding(32, 32, 32, 32)

        setContentView(message)
    }
}
