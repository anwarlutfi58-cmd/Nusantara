package com.lutfi.nusantaraai

import android.content.Context
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.appbar.MaterialToolbar

class PengaturanKalenderActivity : AppCompatActivity() {

    private val listKalender = arrayOf(
        "Jawa + Hijriah",
        "Hijriah + Masehi",
        "Masehi Saja",
        "Jawa Saja",
        "Hijriah Saja"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pengaturan_kalender)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbarKalender)
        toolbar.setNavigationOnClickListener { finish() }

        val prefs = getSharedPreferences("AppSettings", Context.MODE_PRIVATE)
        val spinner = findViewById<Spinner>(R.id.spinnerKalender)
        
        spinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, listKalender)
        
        val saved = prefs.getString("kalender_beranda", "opsi1")
        spinner.setSelection(when(saved) { "opsi2" -> 1; "opsi3" -> 2; "opsi4" -> 3; "opsi5" -> 4; else -> 0 })

        findViewById<Button>(R.id.btnSimpanKalender).setOnClickListener {
            val value = when(spinner.selectedItemPosition) { 1 -> "opsi2"; 2 -> "opsi3"; 3 -> "opsi4"; 4 -> "opsi5"; else -> "opsi1" }
            prefs.edit().putString("kalender_beranda", value).apply()
            Toast.makeText(this, "Kalender disimpan: ${listKalender[spinner.selectedItemPosition]}", Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}