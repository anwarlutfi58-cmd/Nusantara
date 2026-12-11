package com.lutfi.nusantaraai

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.card.MaterialCardView
import kotlinx.coroutines.launch

class PengaturanActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pengaturan)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbarSet)
        toolbar.setNavigationOnClickListener { finish() }

        findViewById<MaterialCardView>(R.id.cardMenuApi).setOnClickListener {
            startActivity(Intent(this, PengaturanApiActivity::class.java))
        }
        findViewById<MaterialCardView>(R.id.cardMenuKalender).setOnClickListener {
            startActivity(Intent(this, PengaturanKalenderActivity::class.java))
        }
        findViewById<MaterialCardView>(R.id.cardMenuTema).setOnClickListener {
            startActivity(Intent(this, PengaturanTemaActivity::class.java))
        }
        findViewById<MaterialCardView>(R.id.cardMenuTeksQuran).setOnClickListener {
            startActivity(Intent(this, PengaturanTeksActivity::class.java))
        }
        findViewById<MaterialCardView>(R.id.cardMenuAdzan).setOnClickListener {
            startActivity(Intent(this, PengaturanAdzanActivity::class.java))
        }
        findViewById<MaterialCardView>(R.id.cardMenuStreaming).setOnClickListener {
            startActivity(Intent(this, PengaturanStreamingActivity::class.java))
        }
        findViewById<MaterialCardView>(R.id.cardMenuPenyimpanan).setOnClickListener {
            startActivity(Intent(this, PengaturanPenyimpananActivity::class.java))
        }

        findViewById<Button>(R.id.btnTokenTelegram).setOnClickListener {
            startActivity(Intent(this, PengaturanTelegramActivity::class.java))
        }
        findViewById<Button>(R.id.btnCekUpdate).setOnClickListener {
            lifecycleScope.launch {
                UpdateManager(this@PengaturanActivity).cekDanUnduhUpdate()
            }
        }
        
        findViewById<Button>(R.id.btnIzin).setOnClickListener {
            startActivity(Intent(this, IzinActivity::class.java))
        }
        
        findViewById<Button>(R.id.btnTelegram).setOnClickListener {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://t.me/Lutfianwar1212")))
        }
    }
}