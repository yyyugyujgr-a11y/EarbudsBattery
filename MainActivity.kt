package com.example.earbuds

import android.app.Activity
import android.os.Bundle
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val tv = TextView(this)
        tv.text = "Earbuds Battery"
        tv.textSize = 28f
        tv.setPadding(48, 96, 48, 48)
        setContentView(tv)
    }
}
