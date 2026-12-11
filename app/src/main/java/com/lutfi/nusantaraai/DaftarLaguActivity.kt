package com.lutfi.nusantaraai

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.appbar.MaterialToolbar
import kotlinx.coroutines.launch

class DaftarLaguActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_daftar_lagu)

        val namaAlbum = intent.getStringExtra("NAMA_ALBUM") ?: "Album"

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbarDaftarLagu)
        toolbar.title = namaAlbum
        toolbar.setNavigationOnClickListener { finish() }

        val rvLagu = findViewById<RecyclerView>(R.id.rvLagu)
        rvLagu.layoutManager = LinearLayoutManager(this)

        lifecycleScope.launch {
            val repo = TelegramRepository(this@DaftarLaguActivity)
            val listLagu = repo.ambilDaftarLagu(namaAlbum)

            if (listLagu.isEmpty()) {
                Toast.makeText(this@DaftarLaguActivity, "Tidak ada lagu di album ini", Toast.LENGTH_SHORT).show()
            } else {
                val adapter = AdapterLagu(listLagu) { lagu, index ->
                    val intent = Intent(this@DaftarLaguActivity, PlayerActivity::class.java)
                    intent.putExtra("JUDUL", lagu.judul)
                    intent.putExtra("LINK", lagu.link)
                    intent.putExtra("TIPE", lagu.tipe)
                    startActivity(intent)
                }
                rvLagu.adapter = adapter
            }
        }
    }
}