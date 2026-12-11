package com.lutfi.nusantaraai

import android.content.Intent
import android.os.Bundle
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Spinner
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.appbar.MaterialToolbar

class QuranActivity : AppCompatActivity() {

    private var qoriTerpilih: QoriData = DataQori.QORI_AYAT_ONLY[0]
    private var modeTerpilih = "Teks & Audio (Per Ayat)"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_quran)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbarQuran)
        toolbar.setNavigationOnClickListener { finish() }

        val spinnerQori = findViewById<Spinner>(R.id.spinnerQoriQuran)
        val spinnerMode = findViewById<Spinner>(R.id.spinnerModeQuran)
        val rvContent = findViewById<RecyclerView>(R.id.rvQuranContent)
        rvContent.layoutManager = LinearLayoutManager(this)

        val opsiMode = arrayOf("Teks & Audio (Per Ayat)", "Putar Full Surat", "Putar Full Juz")
        spinnerMode.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, opsiMode)

        spinnerMode.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: android.view.View?, position: Int, id: Long) {
                modeTerpilih = opsiMode[position]
                setupSpinnerQori(spinnerQori, modeTerpilih)
                muatData(rvContent, modeTerpilih, qoriTerpilih)
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun setupSpinnerQori(spinner: Spinner, mode: String) {
        val listQori = if (mode == "Putar Full Surat") DataQori.QORI_SURAT_ONLY else DataQori.QORI_AYAT_ONLY
        val namaQori = listQori.map { it.nama }
        spinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, namaQori)
        
        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: android.view.View?, position: Int, id: Long) {
                qoriTerpilih = listQori[position]
                muatData(findViewById(R.id.rvQuranContent), modeTerpilih, qoriTerpilih)
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }
    }

    private fun muatData(rvContent: RecyclerView, mode: String, qori: QoriData) {
        if (mode == "Putar Full Juz") {
            val listJuz = (1..30).map { ModelJuz(it) }
            rvContent.adapter = AdapterJuz(listJuz) { juz ->
                val intent = Intent(this, QuranPlayerActivity::class.java)
                intent.putExtra("JUDUL", "Quran: Juz ${juz.nomor}")
                intent.putExtra("MODE", "JUZ")
                intent.putExtra("QORI_ID", qori.id)
                intent.putExtra("START_INDEX", juz.nomor)
                startActivity(intent)
            }
        } else {
            val daftarSurah = DataQuran.ambilDataSurah()
            rvContent.adapter = AdapterSurah(daftarSurah) { surah ->
                val intent = Intent(this, SurahActivity::class.java)
                intent.putExtra("NOMOR_SURAH", surah.nomor)
                intent.putExtra("NAMA_SURAH", surah.nama)
                intent.putExtra("MODE", if (mode == "Teks & Audio (Per Ayat)") "TEKS" else "FULL")
                intent.putExtra("QORI_ID", qori.id)
                startActivity(intent)
            }
        }
    }
}