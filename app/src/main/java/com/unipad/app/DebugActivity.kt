package com.unipad.app

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class DebugActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val textView = TextView(this)
        textView.text = "App is working!\n\nIf you see this, the app is launching correctly.\n\nCheck Logcat for previous errors."
        setContentView(textView)
    }
}