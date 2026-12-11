package com.lutfi.nusantaraai

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.appbar.MaterialToolbar

class PengaturanTelegramActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pengaturan_telegram)
        findViewById<MaterialToolbar>(R.id.toolbarTelegram)
            .setNavigationOnClickListener { finish() }
        val tvStatus = findViewById<TextView>(R.id.tvStatusToken)
        val etToken = findViewById<EditText>(R.id.etTokenBot)
        fun perbaruiStatus() {
            tvStatus.text = if (ServerPerantara.sudahDiisi(this))
                "Server perantara sudah diisi. Musik Karya Saya mengambil lagu lewat server, token tidak perlu diisi."
            else if (TokenTelegram.sudahDiisi(this))
                "Token bot sudah tersimpan. Kirim lagu ke bot, lalu buka Musik Karya Saya."
            else
                "Token bot belum diisi. Musik Karya Saya belum bisa mengambil lagu dari bot."
        }
        perbaruiStatus()
        findViewById<Button>(R.id.btnSimpanToken).setOnClickListener {
            val token = etToken.text.toString().trim()
            if (token.isBlank()) {
                Toast.makeText(this, "Token masih kosong, tempel dulu tokennya", Toast.LENGTH_LONG).show()
            } else {
                TokenTelegram.simpan(this, token)
                etToken.setText("")
                perbaruiStatus()
                Toast.makeText(this, "Token bot tersimpan", Toast.LENGTH_LONG).show()
            }
        }
        val etServer = findViewById<EditText>(R.id.etServerPerantara)
        etServer.setText(ServerPerantara.url(this))
        findViewById<Button>(R.id.btnSimpanServer).setOnClickListener {
            val alamat = etServer.text.toString().trim()
            ServerPerantara.simpan(this, alamat)
            Toast.makeText(
                this,
                if (alamat.isBlank()) "Alamat server perantara dikosongkan, kembali memakai token manual"
                else "Alamat server perantara tersimpan. Musik Karya Saya mengambil lagu lewat server.",
                Toast.LENGTH_LONG
            ).show()
        }
        findViewById<Button>(R.id.btnHapusToken).setOnClickListener {
            TokenTelegram.hapus(this)
            perbaruiStatus()
            Toast.makeText(this, "Token bot dihapus", Toast.LENGTH_LONG).show()
        }
    }
}
