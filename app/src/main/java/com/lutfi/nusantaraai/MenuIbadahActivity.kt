package com.lutfi.nusantaraai

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.appbar.MaterialToolbar

class MenuIbadahActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_menu_ibadah)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbarIbadah)
        toolbar.setNavigationOnClickListener { finish() }

        // Salat Sunnah
        findViewById<Button>(R.id.btnSalatDhuha).setOnClickListener { bukaPengingat("Salat Dhuha") }
        findViewById<Button>(R.id.btnSalatTahajud).setOnClickListener { bukaPengingat("Salat Tahajud") }
        findViewById<Button>(R.id.btnSalatWitir).setOnClickListener { bukaPengingat("Salat Witir") }
        findViewById<Button>(R.id.btnSalatIstikharah).setOnClickListener { bukaPengingat("Salat Istikharah") }
        findViewById<Button>(R.id.btnSalatIdulFitri).setOnClickListener { bukaPengingat("Salat Idul Fitri") }
        findViewById<Button>(R.id.btnSalatIdulAdha).setOnClickListener { bukaPengingat("Salat Idul Adha") }

        // Puasa Sunnah
        findViewById<Button>(R.id.btnPuasaSeninKamis).setOnClickListener { bukaPengingat("Puasa Senin Kamis") }
        findViewById<Button>(R.id.btnPuasaRajab).setOnClickListener { bukaPengingat("Puasa Rajab") }
        findViewById<Button>(R.id.btnPuasaSyaban).setOnClickListener { bukaPengingat("Puasa Sya'ban") }
        findViewById<Button>(R.id.btnPuasaSyawal).setOnClickListener { bukaPengingat("Puasa Syawal") }
        findViewById<Button>(R.id.btnPuasaDzulhijjah).setOnClickListener { bukaPengingat("Puasa Dzulhijjah") }
        findViewById<Button>(R.id.btnPuasaMuharram).setOnClickListener { bukaPengingat("Puasa Muharram") }
        
        // Puasa Weton -> Buka Activity Khusus
        findViewById<Button>(R.id.btnPuasaWeton).setOnClickListener {
            startActivity(Intent(this, PengingatWetonActivity::class.java))
        }

        // Puasa Wajib
        findViewById<Button>(R.id.btnPuasaRamadan).setOnClickListener {
            startActivity(Intent(this, PengingatRamadanActivity::class.java))
        }
    }

    private fun bukaPengingat(namaIbadah: String) {
        val intent = Intent(this, PengingatSalatActivity::class.java)
        intent.putExtra("NAMA_SALAT", namaIbadah)
        startActivity(intent)
    }
}