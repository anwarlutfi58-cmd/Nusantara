package com.lutfi.nusantaraai

import android.content.Context
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.appbar.MaterialToolbar

class PengaturanTemaActivity : AppCompatActivity() {

    private val listTema = arrayOf(
        "Tema 1 (Hitam)", "Tema 2 (Biru Gelap)", "Tema 3 (Hijau Gelap)", "Tema 4 (Ungu Gelap)",
        "Tema 5 (Merah Gelap)", "Tema 6 (Coklat Gelap)", "Tema 7 (Abu Gelap)", "Tema 8 (Navy)",
        "Tema 9 (Teal)", "Tema 10 (Indigo)", "Tema 11 (Maroon)", "Tema 12 (Midnight)",
        "Tema 13 (Carbon)", "Tema 14 (Obsidian)", "Tema 15 (Dark Grey)"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pengaturan_tema)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbarTema)
        toolbar.setNavigationOnClickListener { finish() }

        val spinner = findViewById<Spinner>(R.id.spinnerTema)
        spinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, listTema)

        val prefs = getSharedPreferences("AppSettings", Context.MODE_PRIVATE)
        spinner.setSelection(prefs.getInt("tema_index", 0))

        findViewById<Button>(R.id.btnSimpanTema).setOnClickListener {
            val idx = spinner.selectedItemPosition
            prefs.edit().putInt("tema_index", idx).apply()
            Toast.makeText(this, "Tema disimpan: ${listTema[idx]}", Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}