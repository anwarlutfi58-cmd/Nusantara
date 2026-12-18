package com.lutfi.nusantaraai

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.appbar.MaterialToolbar

/**
 * Menu Favorit di Beranda, sebelah menu Al-Qur'an (perintah
 * Lutfi 18 Des 2026). Di dalamnya pilihan berdasarkan tempatnya
 * masing-masing: Favorit Ayat, Favorit Surat, Favorit Juz.
 * Ketuk item langsung membuka dan memutar dari tempat itu.
 * Satu baris per menu, label dibaca TalkBack sekali per baris.
 */
class FavoritActivity : AppCompatActivity() {

    private lateinit var rvFavorit: RecyclerView
    private lateinit var toolbar: MaterialToolbar

    /** "UTAMA", "AYAT", "SURAT", atau "JUZ". */
    private var tingkat = "UTAMA"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_favorit)

        toolbar = findViewById(R.id.toolbarFavorit)
        toolbar.setNavigationOnClickListener {
            if (tingkat != "UTAMA") tampilUtama() else finish()
        }
        rvFavorit = findViewById(R.id.rvFavorit)
        rvFavorit.layoutManager = LinearLayoutManager(this)
        tampilUtama()
    }

    override fun onResume() {
        super.onResume()
        // Favorit bisa berubah dari layar pemutar; segarkan daftar.
        when (tingkat) {
            "AYAT" -> tampilAyat()
            "SURAT" -> tampilSurat()
            "JUZ" -> tampilJuz()
            else -> tampilUtama()
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (tingkat != "UTAMA") tampilUtama()
        else super.onBackPressed()
    }

    private fun tampilUtama() {
        tingkat = "UTAMA"
        toolbar.title = "Favorit"
        val pilihan = listOf("Favorit Ayat", "Favorit Surat", "Favorit Juz")
        rvFavorit.adapter = AdapterPencarian(pilihan) { posisi ->
            when (posisi) {
                0 -> tampilAyat()
                1 -> tampilSurat()
                else -> tampilJuz()
            }
        }
    }

    private fun tampilAyat() {
        tingkat = "AYAT"
        toolbar.title = "Favorit Ayat"
        val daftar = PenyimpananFavorit.daftarAyat(this)
        if (daftar.isEmpty()) {
            rvFavorit.adapter = AdapterPencarian(
                listOf("Belum ada favorit ayat")
            ) {}
            return
        }
        rvFavorit.adapter = AdapterPencarian(
            daftar.map { LogikaFavorit.labelAyat(it) }
        ) { posisi ->
            val favorit = daftar[posisi]
            startActivity(Intent(this, SurahActivity::class.java).apply {
                putExtra("NOMOR_SURAH", favorit.surat)
                putExtra("NAMA_SURAH", LogikaFavorit.namaSurat(favorit.surat))
                putExtra("MODE", "TEKS")
                putExtra("QORI_ID", "Alafasy_128kbps")
                putExtra("START_AYAT", favorit.ayat)
            })
        }
    }

    private fun tampilSurat() {
        tingkat = "SURAT"
        toolbar.title = "Favorit Surat"
        val daftar = PenyimpananFavorit.daftarSurat(this)
        if (daftar.isEmpty()) {
            rvFavorit.adapter = AdapterPencarian(
                listOf("Belum ada favorit surat")
            ) {}
            return
        }
        rvFavorit.adapter = AdapterPencarian(
            daftar.map { LogikaFavorit.labelSurat(it) }
        ) { posisi ->
            val nomor = daftar[posisi]
            startActivity(Intent(this, QuranPlayerActivity::class.java).apply {
                putExtra(
                    "JUDUL",
                    "${LogikaFavorit.namaSurat(nomor)} (Full Surat)"
                )
                putExtra("MODE", "FULL")
                putExtra("QORI_ID", "Mishary_Rashid_Alafasy_128kbps")
                putExtra("START_INDEX", nomor)
            })
        }
    }

    private fun tampilJuz() {
        tingkat = "JUZ"
        toolbar.title = "Favorit Juz"
        val daftar = PenyimpananFavorit.daftarJuz(this)
        if (daftar.isEmpty()) {
            rvFavorit.adapter = AdapterPencarian(
                listOf("Belum ada favorit juz")
            ) {}
            return
        }
        rvFavorit.adapter = AdapterPencarian(
            daftar.map { LogikaFavorit.labelJuz(it) }
        ) { posisi ->
            val nomor = daftar[posisi]
            startActivity(Intent(this, QuranPlayerActivity::class.java).apply {
                putExtra("JUDUL", "Quran: Juz $nomor")
                putExtra("MODE", "JUZ")
                putExtra("QORI_ID", "Alafasy_128kbps")
                putExtra("START_INDEX", nomor)
            })
        }
    }
}
