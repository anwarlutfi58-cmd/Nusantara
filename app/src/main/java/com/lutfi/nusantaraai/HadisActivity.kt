package com.lutfi.nusantaraai

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.appbar.MaterialToolbar

class HadisActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_hadis)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbarHadis)
        toolbar.setNavigationOnClickListener { finish() }

        val rvKitab = findViewById<RecyclerView>(R.id.rvKitab)
        rvKitab.layoutManager = LinearLayoutManager(this)

        val listKitab = listOf(
            ModelKitab("Bukhari", "Shahih Bukhari"),
            ModelKitab("Muslim", "Shahih Muslim"),
            ModelKitab("abudawud", "Sunan Abu Daud"),
            ModelKitab("tirmidzi", "Sunan Tirmidzi"),
            ModelKitab("nasai", "Sunan An-Nasa'i"),
            ModelKitab("ibnmajah", "Sunan Ibnu Majah")
        )

        val adapter = AdapterKitabHadis(listKitab) { kitab ->
            val intent = Intent(this, HadisDetailActivity::class.java)
            intent.putExtra("NAMA_KITAB", kitab.nama)
            intent.putExtra("ID_KITAB", kitab.id)
            startActivity(intent)
        }
        rvKitab.adapter = adapter
    }
}