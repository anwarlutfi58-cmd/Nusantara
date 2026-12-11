package com.lutfi.nusantaraai

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.appbar.MaterialToolbar

class KebijakanActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_kebijakan)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbarKebijakan)
        toolbar.setNavigationOnClickListener { finish() }
    }
}