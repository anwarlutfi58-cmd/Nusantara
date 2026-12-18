package com.lutfi.nusantaraai

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.Spinner
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.appbar.MaterialToolbar

class AudioQuranActivity : AppCompatActivity() {

    // Audio MP3 Quran logikanya per SURAT penuh, berbeda dengan menu
    // Al-Qur'an yang teks + audio per ayat. Daftar qari di sini hanya
    // qari yang berkas per suratnya ada (termasuk Khalifa Al-Tunaiji).
    // Pencariannya sendiri sesuai modenya: cari surat berdasarkan
    // nama atau nomor surat (01 berarti Al-Fatihah), ketuk hasil
    // langsung memutar surat penuh itu.
    private var qoriTerpilih: QoriData = DataQori.QORI_SURAT_ONLY[0]
    private var kataCari = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_audio_quran)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbarAudio)
        toolbar.setNavigationOnClickListener { finish() }

        val spinnerQori = findViewById<Spinner>(R.id.spinnerQori)
        val rvAudioSurah = findViewById<RecyclerView>(R.id.rvAudioSurah)
        rvAudioSurah.layoutManager = LinearLayoutManager(this)

        val etCari = findViewById<EditText>(R.id.etCariAudioQuran)
        etCari.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun afterTextChanged(s: Editable?) {
                kataCari = s?.toString()?.trim() ?: ""
                muatDaftarSurah(rvAudioSurah)
            }
        })

        val listQori = DataQori.QORI_SURAT_ONLY
        val namaQori = listQori.map { it.nama }
        spinnerQori.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, namaQori)

        spinnerQori.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: android.view.View?, position: Int, id: Long) {
                qoriTerpilih = listQori[position]
                muatDaftarSurah(rvAudioSurah)
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun muatDaftarSurah(rvAudioSurah: RecyclerView) {
        if (kataCari.isNotBlank()) {
            val hasil = PencarianQuran.cariSurat(kataCari)
            if (hasil.isEmpty()) {
                rvAudioSurah.adapter = AdapterPencarian(
                    listOf("Surat tidak ditemukan")
                ) {}
            } else {
                rvAudioSurah.adapter = AdapterPencarian(hasil.map { it.label }) { posisi ->
                    putarSurat(hasil[posisi].surah)
                }
            }
            return
        }
        val daftarSurah = DataQuran.ambilDataSurah()
        rvAudioSurah.adapter = AdapterAudioSurah(daftarSurah) { surah ->
            putarSurat(surah)
        }
    }

    private fun putarSurat(surah: ModelSurah) {
        val intent = Intent(this, QuranPlayerActivity::class.java)
        intent.putExtra("JUDUL", "${surah.nama} (Full Surat) - ${qoriTerpilih.nama}")
        intent.putExtra("MODE", "FULL") // Menggunakan mode FULL (Per Surah)
        intent.putExtra("QORI_ID", qoriTerpilih.id)
        intent.putExtra("START_INDEX", surah.nomor)
        startActivity(intent)
    }
}
