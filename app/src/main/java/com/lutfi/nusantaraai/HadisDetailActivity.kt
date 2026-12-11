package com.lutfi.nusantaraai

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.appbar.MaterialToolbar
import kotlinx.coroutines.launch

class HadisDetailActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_hadis_detail)

        val namaKitab = intent.getStringExtra("NAMA_KITAB") ?: "Hadis"
        val idKitab = intent.getStringExtra("ID_KITAB") ?: "Bukhari"

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbarHadisDetail)
        toolbar.title = namaKitab
        toolbar.setNavigationOnClickListener { finish() }

        val rvHadis = findViewById<RecyclerView>(R.id.rvHadisDetail)
        val tvLoading = findViewById<TextView>(R.id.tvLoadingHadis)

        rvHadis.layoutManager = LinearLayoutManager(this)

        lifecycleScope.launch {
            val repo = HadisRepository()
            val daftarHadis = repo.ambilDaftarHadis(idKitab)
            
            tvLoading.visibility = View.GONE
            
            if (daftarHadis.isEmpty()) {
                tvLoading.text = "Gagal memuat hadis atau data kosong."
                tvLoading.visibility = View.VISIBLE
            } else {
                rvHadis.adapter = AdapterHadisDetail(daftarHadis)
            }
        }
    }
}