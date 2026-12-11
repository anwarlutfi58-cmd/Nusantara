package com.lutfi.nusantaraai

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.appbar.MaterialToolbar

class DoaActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_doa)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbarDoa)
        toolbar.setNavigationOnClickListener { finish() }

        val rvDoa = findViewById<RecyclerView>(R.id.rvDoa)
        rvDoa.layoutManager = LinearLayoutManager(this)

        // Menggunakan DataDoa yang sudah dipisah
        val daftarDoa = DataDoa.ambilDataDoa()
        val adapter = AdapterDoa(daftarDoa)
        rvDoa.adapter = adapter
    }
}