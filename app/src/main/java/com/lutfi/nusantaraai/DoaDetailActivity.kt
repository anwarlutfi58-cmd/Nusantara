package com.lutfi.nusantaraai

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.appbar.MaterialToolbar

/** Isi satu doa: teks Arab, latin, arti, dan sumbernya. */
class DoaDetailActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_doa_detail)

        val kelompok = intent.getStringExtra("KELOMPOK") ?: DataDoa.daftarKelompok.first()
        val posisi = intent.getIntExtra("POSISI", 0)
        val doa = DataDoa.perKelompok(kelompok).getOrNull(posisi)
            ?: DataDoa.ambilDataDoa().first()

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbarDoaDetail)
        toolbar.title = doa.judul
        toolbar.setNavigationOnClickListener { finish() }

        findViewById<TextView>(R.id.tvJudulDoa).text = doa.judul
        findViewById<TextView>(R.id.tvArabDoa).text = doa.arab
        findViewById<TextView>(R.id.tvLatinDoa).text = doa.latin
        findViewById<TextView>(R.id.tvArtiDoa).text = doa.arti
        findViewById<TextView>(R.id.tvSumberDoa).text = "Sumber: ${doa.sumber}"
    }
}
