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

class QuranActivity : AppCompatActivity() {

    private var qoriTerpilih: QoriData = DataQori.QORI_AYAT_ONLY[0]
    private var modeTerpilih = "Teks & Audio (Per Ayat)"
    private var kataCari = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_quran)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbarQuran)
        toolbar.setNavigationOnClickListener { finish() }

        val spinnerQori = findViewById<Spinner>(R.id.spinnerQoriQuran)
        val spinnerMode = findViewById<Spinner>(R.id.spinnerModeQuran)
        val rvContent = findViewById<RecyclerView>(R.id.rvQuranContent)
        rvContent.layoutManager = LinearLayoutManager(this)

        // Pencarian sendiri-sendiri per mode: per ayat berdasarkan
        // ayat, per surat berdasarkan surat, per juz berdasarkan
        // juz. Tiap mode menerima nama maupun angka sesuai
        // modenya. Ketuk hasil pencarian langsung memutar.
        val etCari = findViewById<EditText>(R.id.etCariQuran)
        etCari.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun afterTextChanged(s: Editable?) {
                kataCari = s?.toString()?.trim() ?: ""
                muatData(rvContent, modeTerpilih, qoriTerpilih)
            }
        })

        val opsiMode = arrayOf("Teks & Audio (Per Ayat)", "Putar Full Surat", "Putar Full Juz")
        spinnerMode.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, opsiMode)

        spinnerMode.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: android.view.View?, position: Int, id: Long) {
                modeTerpilih = opsiMode[position]
                val petunjuk = when (modeTerpilih) {
                    "Putar Full Surat" -> "Cari surat, contoh Yasin atau 01"
                    "Putar Full Juz" -> "Cari juz, contoh 1 atau 2"
                    else -> "Cari ayat, contoh ayat kursi atau 001"
                }
                etCari.hint = petunjuk
                etCari.contentDescription = petunjuk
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
        if (kataCari.isNotBlank()) {
            muatHasilPencarian(rvContent, mode, qori)
            return
        }
        if (mode == "Putar Full Juz") {
            val listJuz = (1..30).map { ModelJuz(it) }
            rvContent.adapter = AdapterJuz(listJuz) { juz -> putarJuz(juz.nomor, qori) }
        } else {
            val daftarSurah = DataQuran.ambilDataSurah()
            rvContent.adapter = AdapterSurah(daftarSurah) { surah ->
                bukaSurah(surah, mode, qori, ayatMulai = 1)
            }
        }
    }

    private fun muatHasilPencarian(rvContent: RecyclerView, mode: String, qori: QoriData) {
        when (mode) {
            "Putar Full Juz" -> {
                val hasil = PencarianQuran.cariJuz(kataCari)
                if (hasil.isEmpty()) {
                    rvContent.adapter = AdapterPencarian(
                        listOf("Juz tidak ditemukan")
                    ) {}
                } else {
                    rvContent.adapter = AdapterPencarian(hasil.map { it.label }) { posisi ->
                        putarJuz(hasil[posisi].nomor, qori)
                    }
                }
            }
            "Putar Full Surat" -> {
                val hasil = PencarianQuran.cariSurat(kataCari)
                if (hasil.isEmpty()) {
                    rvContent.adapter = AdapterPencarian(
                        listOf("Surat tidak ditemukan")
                    ) {}
                } else {
                    rvContent.adapter = AdapterPencarian(hasil.map { it.label }) { posisi ->
                        bukaSurah(hasil[posisi].surah, mode, qori, ayatMulai = 1)
                    }
                }
            }
            else -> {
                val hasil = PencarianQuran.cariAyat(kataCari)
                if (hasil.isEmpty()) {
                    rvContent.adapter = AdapterPencarian(
                        listOf("Ayat tidak ditemukan")
                    ) {}
                } else {
                    rvContent.adapter = AdapterPencarian(hasil.map { it.label }) { posisi ->
                        val terpilih = hasil[posisi]
                        val surah = DataQuran.ambilDataSurah()
                            .first { it.nomor == terpilih.nomorSurah }
                        bukaSurah(surah, mode, qori, ayatMulai = terpilih.ayat)
                    }
                }
            }
        }
    }

    private fun bukaSurah(surah: ModelSurah, mode: String, qori: QoriData, ayatMulai: Int) {
        val intent = Intent(this, SurahActivity::class.java)
        intent.putExtra("NOMOR_SURAH", surah.nomor)
        intent.putExtra("NAMA_SURAH", surah.nama)
        intent.putExtra("MODE", if (mode == "Teks & Audio (Per Ayat)") "TEKS" else "FULL")
        intent.putExtra("QORI_ID", qori.id)
        intent.putExtra("START_AYAT", ayatMulai)
        startActivity(intent)
    }

    private fun putarJuz(nomorJuz: Int, qori: QoriData) {
        val intent = Intent(this, QuranPlayerActivity::class.java)
        intent.putExtra("JUDUL", "Quran: Juz $nomorJuz")
        intent.putExtra("MODE", "JUZ")
        intent.putExtra("QORI_ID", qori.id)
        intent.putExtra("START_INDEX", nomorJuz)
        startActivity(intent)
    }
}
