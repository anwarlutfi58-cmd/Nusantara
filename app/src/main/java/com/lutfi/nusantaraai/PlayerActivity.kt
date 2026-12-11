package com.lutfi.nusantaraai

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.appbar.MaterialToolbar

class PlayerActivity : AppCompatActivity() {

    private var isPlaying = false
    private var currentJudul = ""
    private var currentLink = ""
    private var currentTipe = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_player)

        currentJudul = intent.getStringExtra("JUDUL") ?: "Lagu"
        currentLink = intent.getStringExtra("LINK") ?: ""
        currentTipe = intent.getStringExtra("TIPE") ?: "direct"

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbarPlayer)
        toolbar.setNavigationOnClickListener { finish() }

        val tvJudul = findViewById<TextView>(R.id.tvJudulPlayer)
        val btnPlayPause = findViewById<Button>(R.id.btnPlayPause)

        tvJudul.text = currentJudul

        putarMusik()

        btnPlayPause.setOnClickListener {
            if (isPlaying) {
                val stopIntent = Intent(this, MusicService::class.java).apply { action = "PAUSE" }
                startService(stopIntent)
                btnPlayPause.text = "PUTAR"
                isPlaying = false
            } else {
                val playIntent = Intent(this, MusicService::class.java).apply { action = "RESUME" }
                startService(playIntent)
                btnPlayPause.text = "JEDA"
                isPlaying = true
            }
        }
    }

    private fun putarMusik() {
        val serviceIntent = Intent(this, MusicService::class.java).apply {
            putExtra("JUDUL", currentJudul)
            putExtra("LINK", currentLink)
            putExtra("TIPE", currentTipe)
        }
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            startForegroundService(serviceIntent)
        } else {
            startService(serviceIntent)
        }
        isPlaying = true
        findViewById<Button>(R.id.btnPlayPause).text = "JEDA"
    }
}