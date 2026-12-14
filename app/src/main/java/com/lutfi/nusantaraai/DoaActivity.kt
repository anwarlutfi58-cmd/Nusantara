package com.lutfi.nusantaraai

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.appbar.MaterialToolbar

/** Menu utama Doa: daftar kelompok doa, satu baris satu kelompok. */
class DoaActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_doa)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbarDoa)
        toolbar.setNavigationOnClickListener { finish() }

        val kelompok = DataDoa.daftarKelompok
        val daftar = kelompok.map { nama ->
            nama to "${DataDoa.perKelompok(nama).size} doa"
        }

        val rvDoa = findViewById<RecyclerView>(R.id.rvDoa)
        rvDoa.layoutManager = LinearLayoutManager(this)
        rvDoa.adapter = AdapterMenuDoa(daftar) { posisi ->
            startActivity(
                Intent(this, DoaKelompokActivity::class.java)
                    .putExtra("KELOMPOK", kelompok[posisi])
            )
        }
    }
}
