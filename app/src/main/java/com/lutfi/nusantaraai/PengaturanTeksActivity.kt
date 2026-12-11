package com.lutfi.nusantaraai

import android.content.Context
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.appbar.MaterialToolbar

class PengaturanTeksActivity : AppCompatActivity() {

    private val listUkuran = arrayOf("Kecil", "Sedang", "Besar", "Sangat Besar")
    private val listWarna = arrayOf("Putih", "Kuning", "Hijau", "Biru", "Merah")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pengaturan_teks)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbarTeks)
        toolbar.setNavigationOnClickListener { finish() }

        val prefs = getSharedPreferences("AppSettings", Context.MODE_PRIVATE)
        val spinnerUkuran = findViewById<Spinner>(R.id.spinnerUkuran)
        val spinnerWarna = findViewById<Spinner>(R.id.spinnerWarna)

        spinnerUkuran.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, listUkuran)
        spinnerWarna.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, listWarna)

        val ukuranSaved = prefs.getString("ukuran_teks", "Sedang")
        val warnaSaved = prefs.getString("warna_teks", "Putih")
        spinnerUkuran.setSelection(listUkuran.indexOf(ukuranSaved).coerceAtLeast(0))
        spinnerWarna.setSelection(listWarna.indexOf(warnaSaved).coerceAtLeast(0))

        findViewById<Button>(R.id.btnSimpanTeks).setOnClickListener {
            prefs.edit().apply {
                putString("ukuran_teks", listUkuran[spinnerUkuran.selectedItemPosition])
                putString("warna_teks", listWarna[spinnerWarna.selectedItemPosition])
                apply()
            }
            Toast.makeText(this, "Pengaturan Teks disimpan", Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}