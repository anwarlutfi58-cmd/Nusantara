package com.lutfi.nusantaraai

import android.content.Context
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.appbar.MaterialToolbar

class PengaturanPenyimpananActivity : AppCompatActivity() {

    private val listUkuran = arrayOf("Otomatis", "500 MB", "1 Giga", "2 Giga", "3 Giga", "4 Giga", "5 Giga")
    private val listLokasi = arrayOf("Otomatis", "Internal HP", "Kartu SD")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pengaturan_penyimpanan)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbarPenyimpanan)
        toolbar.setNavigationOnClickListener { finish() }

        val prefs = getSharedPreferences("AppSettings", Context.MODE_PRIVATE)
        val spinnerUkuran = findViewById<Spinner>(R.id.spinnerUkuranCache)
        val spinnerLokasi = findViewById<Spinner>(R.id.spinnerLokasiCache)

        spinnerUkuran.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, listUkuran)
        spinnerLokasi.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, listLokasi)

        spinnerUkuran.setSelection(prefs.getInt("cache_ukuran_index", 0))
        spinnerLokasi.setSelection(prefs.getInt("cache_lokasi_index", 0))

        findViewById<Button>(R.id.btnSimpanPenyimpanan).setOnClickListener {
            prefs.edit().apply {
                putInt("cache_ukuran_index", spinnerUkuran.selectedItemPosition)
                putInt("cache_lokasi_index", spinnerLokasi.selectedItemPosition)
                apply()
            }
            Toast.makeText(this, "Cadangan disimpan: ${listUkuran[spinnerUkuran.selectedItemPosition]}", Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}