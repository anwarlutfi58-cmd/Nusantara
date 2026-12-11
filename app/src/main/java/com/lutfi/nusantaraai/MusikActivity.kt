package com.lutfi.nusantaraai

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.appbar.MaterialToolbar
import kotlinx.coroutines.launch

class MusikActivity : AppCompatActivity() {
    private lateinit var rvAlbum: RecyclerView
    private lateinit var tvLoading: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_musik)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbarMusik)
        toolbar.setNavigationOnClickListener { finish() }

        rvAlbum = findViewById(R.id.rvAlbum)
        tvLoading = findViewById(R.id.tvLoadingMusik)
        rvAlbum.layoutManager = LinearLayoutManager(this)

        val pemilihBerkas = registerForActivityResult(
            androidx.activity.result.contract.ActivityResultContracts.OpenMultipleDocuments()
        ) { uris ->
            if (uris.isEmpty()) return@registerForActivityResult
            val terima = Intent(this, TerimaAudioActivity::class.java).apply {
                action = Intent.ACTION_SEND_MULTIPLE
                putParcelableArrayListExtra(Intent.EXTRA_STREAM, ArrayList(uris))
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            startActivity(terima)
        }
        findViewById<Button>(R.id.btnImporLagu).setOnClickListener {
            pemilihBerkas.launch(arrayOf("audio/*", "application/ogg", "application/octet-stream"))
        }

        muatDaftarAlbum()
    }

    override fun onResume() {
        super.onResume()
        if (::rvAlbum.isInitialized) muatDaftarAlbum()
    }

    private fun muatDaftarAlbum() {
        tvLoading.visibility = View.VISIBLE
        rvAlbum.visibility = View.GONE

        lifecycleScope.launch {
            val repo = TelegramRepository(this@MusikActivity)
            val daftarAlbum = repo.ambilDaftarAlbum()
            
            tvLoading.visibility = View.GONE
            rvAlbum.visibility = View.VISIBLE

            if (daftarAlbum.isEmpty()) {
                tvLoading.text = "Belum ada lagu yang diingat aplikasi. Kirim lagu atau tautan Google Drive ke bot Telegram, lalu buka menu ini lagi. Lagu yang sudah pernah masuk akan tetap diingat aplikasi."
                tvLoading.visibility = View.VISIBLE
            } else {
                val adapter = AdapterAlbum(daftarAlbum) { album ->
                    val intent = Intent(this@MusikActivity, DaftarLaguActivity::class.java)
                    intent.putExtra("NAMA_ALBUM", album.namaAlbum)
                    startActivity(intent)
                }
                rvAlbum.adapter = adapter
            }
        }
    }
}