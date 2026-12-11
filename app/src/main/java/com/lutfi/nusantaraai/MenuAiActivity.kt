package com.lutfi.nusantaraai

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.card.MaterialCardView

class MenuAiActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_menu_ai)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbarAi)
        toolbar.setNavigationOnClickListener { finish() }

        val cardCatatan = findViewById<MaterialCardView>(R.id.cardCatatan)
        val cardLirik = findViewById<MaterialCardView>(R.id.cardLirik)
        val cardEmail = findViewById<MaterialCardView>(R.id.cardEmail)
        val cardNovel = findViewById<MaterialCardView>(R.id.cardNovel)
        val cardTranslate = findViewById<MaterialCardView>(R.id.cardTranslate)
        val cardHitung = findViewById<MaterialCardView>(R.id.cardHitung)
        val cardViral = findViewById<MaterialCardView>(R.id.cardViral)
        val cardKesehatan = findViewById<MaterialCardView>(R.id.cardKesehatan)
        val cardPsikolog = findViewById<MaterialCardView>(R.id.cardPsikolog)

        cardCatatan.setOnClickListener { bukaChat("Catatan Pintar") }
        cardLirik.setOnClickListener { bukaGenerator("Studio Lirik") }
        cardEmail.setOnClickListener { bukaGenerator("Email Pro") }
        cardNovel.setOnClickListener { startActivity(Intent(this, NovelActivity::class.java)) }
        cardTranslate.setOnClickListener { bukaGenerator("Translator") }
        cardHitung.setOnClickListener { bukaChat("Penghitung AI") }
        cardViral.setOnClickListener { bukaGenerator("Konten Viral") }
        cardKesehatan.setOnClickListener { bukaChat("Konsultasi Kesehatan AI") }
        cardPsikolog.setOnClickListener { bukaChat("Psikolog AI") }
    }

    private fun bukaChat(judul: String) {
        val intent = Intent(this, AiChatActivity::class.java)
        intent.putExtra("JUDUL_MENU", judul)
        startActivity(intent)
    }

    private fun bukaGenerator(judul: String) {
        val intent = Intent(this, AiGeneratorActivity::class.java)
        intent.putExtra("JUDUL_MENU", judul)
        startActivity(intent)
    }
}