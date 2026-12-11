package com.lutfi.nusantaraai

import android.content.Context
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.appbar.MaterialToolbar

class PengaturanStreamingActivity : AppCompatActivity() {

    private val listKualitas = arrayOf("Rendah (Hemat Kuota)", "Normal (Seimbang)", "Tinggi (Kualitas Terbaik)")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pengaturan_streaming)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbarStreaming)
        toolbar.setNavigationOnClickListener { finish() }

        val prefs = getSharedPreferences("AppSettings", Context.MODE_PRIVATE)
        val spinner = findViewById<Spinner>(R.id.spinnerStreaming)
        spinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, listKualitas)
        spinner.setSelection(prefs.getInt("streaming_index", 1))

        findViewById<Button>(R.id.btnSimpanStreaming).setOnClickListener {
            prefs.edit().putInt("streaming_index", spinner.selectedItemPosition).apply()
            Toast.makeText(this, "Kualitas disimpan: ${listKualitas[spinner.selectedItemPosition]}", Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}