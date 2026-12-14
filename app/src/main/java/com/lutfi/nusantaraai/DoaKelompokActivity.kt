package com.lutfi.nusantaraai

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.appbar.MaterialToolbar

/** Daftar judul doa dalam satu kelompok, satu baris satu doa. */
class DoaKelompokActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_doa_kelompok)

        val kelompok = intent.getStringExtra("KELOMPOK") ?: DataDoa.daftarKelompok.first()
        val toolbar = findViewById<MaterialToolbar>(R.id.toolbarDoaKelompok)
        toolbar.title = kelompok
        toolbar.setNavigationOnClickListener { finish() }

        val daftarDoa = DataDoa.perKelompok(kelompok)
        val rv = findViewById<RecyclerView>(R.id.rvDoaKelompok)
        rv.layoutManager = LinearLayoutManager(this)
        rv.adapter = AdapterMenuDoa(daftarDoa.map { it.judul to it.sumber }) { posisi ->
            startActivity(
                Intent(this, DoaDetailActivity::class.java)
                    .putExtra("KELOMPOK", kelompok)
                    .putExtra("POSISI", posisi)
            )
        }
    }
}
