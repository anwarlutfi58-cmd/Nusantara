package com.lutfi.nusantaraai

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.card.MaterialCardView

class MainActivity : AppCompatActivity() {

    private lateinit var tvTanggal: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvTanggal = findViewById(R.id.tvTanggal)
        setupMenu()
    }

    override fun onResume() {
        super.onResume()
        muatTanggal()
    }

    private fun muatTanggal() {
        val tanggalLengkap = KalenderHelper.getTanggalLengkap(this)
        tvTanggal.text = tanggalLengkap
    }

    private fun setupMenu() {
        val cardAI = findViewById<MaterialCardView>(R.id.cardAI)
        val cardMusik = findViewById<MaterialCardView>(R.id.cardMusik)
        val cardJadwal = findViewById<MaterialCardView>(R.id.cardJadwal)
        val cardQuran = findViewById<MaterialCardView>(R.id.cardQuran)
        val cardFavorit = findViewById<MaterialCardView>(R.id.cardFavorit)
        val cardTerakhir = findViewById<MaterialCardView>(R.id.cardTerakhir)
        val cardHadis = findViewById<MaterialCardView>(R.id.cardHadis)
        val cardDoa = findViewById<MaterialCardView>(R.id.cardDoa)
        val cardAudio = findViewById<MaterialCardView>(R.id.cardAudio)
        val cardPengaturan = findViewById<MaterialCardView>(R.id.cardPengaturan)

        cardAI.setOnClickListener {
            startActivity(Intent(this, MenuAiActivity::class.java))
        }

        cardMusik.setOnClickListener {
            startActivity(Intent(this, MusikActivity::class.java))
        }

        cardJadwal.setOnClickListener {
            startActivity(Intent(this, JadwalSalatActivity::class.java))
        }

        cardQuran.setOnClickListener {
            startActivity(Intent(this, QuranActivity::class.java))
        }

        // Menu Favorit di Beranda sebelah menu Al-Qur'an, lalu
        // Terakhir Kali Didengar (perintah Lutfi 18 Des 2026).
        cardFavorit.setOnClickListener {
            startActivity(Intent(this, FavoritActivity::class.java))
        }

        cardTerakhir.setOnClickListener {
            startActivity(Intent(this, TerakhirDidengarActivity::class.java))
        }

        cardHadis.setOnClickListener {
            startActivity(Intent(this, HadisActivity::class.java))
        }

        cardDoa.setOnClickListener {
            startActivity(Intent(this, DoaActivity::class.java))
        }

        cardAudio.setOnClickListener {
            startActivity(Intent(this, AudioQuranActivity::class.java)) 
        }

        cardPengaturan.setOnClickListener {
            startActivity(Intent(this, PengaturanActivity::class.java))
        }
    }
}