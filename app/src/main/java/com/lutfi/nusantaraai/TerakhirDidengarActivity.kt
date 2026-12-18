package com.lutfi.nusantaraai

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.appbar.MaterialToolbar

/**
 * Menu Terakhir Kali Didengar (perintah Lutfi 18 Des 2026).
 * Menunjukkan sampai ayat apa, surat apa, dan bisa diputar
 * langsung dari sana. Dua mode terpisah di dalam menu ini:
 * kalau audio ya audio, kalau teks ya teks. Ketuk barisnya
 * langsung melanjutkan dari posisi tercatat.
 */
class TerakhirDidengarActivity : AppCompatActivity() {

    private lateinit var rvTerakhir: RecyclerView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_terakhir_didengar)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbarTerakhir)
        toolbar.setNavigationOnClickListener { finish() }
        rvTerakhir = findViewById(R.id.rvTerakhir)
        rvTerakhir.layoutManager = LinearLayoutManager(this)
    }

    override fun onResume() {
        super.onResume()
        tampilkan()
    }

    private fun tampilkan() {
        val teks = PenyimpananTerakhir.teks(this)
        val audio = PenyimpananTerakhir.audio(this)
        val baris = mutableListOf<String>()
        val tindakan = mutableListOf<() -> Unit>()

        if (teks != null) {
            baris.add("${teks.label()}, ketuk untuk melanjutkan")
            tindakan.add { lanjutTeks(teks) }
        } else {
            baris.add("Mode teks: belum ada yang terakhir didengar")
            tindakan.add {}
        }

        if (audio != null) {
            baris.add("${audio.label()}, ketuk untuk melanjutkan")
            tindakan.add { lanjutAudio(audio) }
        } else {
            baris.add("Mode audio: belum ada yang terakhir didengar")
            tindakan.add {}
        }

        rvTerakhir.adapter = AdapterPencarian(baris) { posisi ->
            tindakan[posisi]()
        }
    }

    private fun lanjutTeks(posisi: PosisiTerakhir) {
        startActivity(Intent(this, SurahActivity::class.java).apply {
            putExtra("NOMOR_SURAH", posisi.surat)
            putExtra("NAMA_SURAH", LogikaFavorit.namaSurat(posisi.surat))
            putExtra("MODE", "TEKS")
            putExtra(
                "QORI_ID",
                posisi.qoriId.ifBlank { "Alafasy_128kbps" }
            )
            putExtra("START_AYAT", posisi.ayat.coerceAtLeast(1))
        })
    }

    private fun lanjutAudio(posisi: PosisiTerakhir) {
        startActivity(Intent(this, QuranPlayerActivity::class.java).apply {
            if (posisi.mode == "JUZ") {
                putExtra("JUDUL", "Quran: Juz ${posisi.juz}")
                putExtra("MODE", "JUZ")
                putExtra("START_INDEX", posisi.juz)
                putExtra("START_SURAT", posisi.surat)
                putExtra("START_AYAT", posisi.ayat.coerceAtLeast(1))
                putExtra(
                    "QORI_ID",
                    posisi.qoriId.ifBlank { "Alafasy_128kbps" }
                )
            } else {
                putExtra(
                    "JUDUL",
                    "${LogikaFavorit.namaSurat(posisi.surat)} (Full Surat)"
                )
                putExtra("MODE", "FULL")
                putExtra("START_INDEX", posisi.surat)
                putExtra("START_AYAT", posisi.ayat)
                putExtra("START_POSISI_MS", posisi.posisiMs)
                putExtra(
                    "QORI_ID",
                    posisi.qoriId.ifBlank { "Mishary_Rashid_Alafasy_128kbps" }
                )
            }
        })
    }
}
