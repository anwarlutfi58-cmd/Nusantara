package com.lutfi.nusantaraai

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.appbar.MaterialToolbar

/**
 * Menu Ibadah Sunnah dan Puasa. Tiap puasa dan sholat sunnah
 * punya menu Aktifkan/Nonaktifkan sendiri; tombol menu
 * mengumumkan nama, keadaan aktif/nonaktif, dan pilihan
 * jumlah hari sekali baca untuk TalkBack.
 */
class MenuIbadahActivity : AppCompatActivity() {

    private val menuSalat = listOf(
        R.id.btnSalatDhuha to "Salat Dhuha",
        R.id.btnSalatTahajud to "Salat Tahajud",
        R.id.btnSalatWitir to "Salat Witir",
        R.id.btnSalatIstikharah to "Salat Istikharah",
        R.id.btnSalatIdulFitri to "Salat Idul Fitri",
        R.id.btnSalatIdulAdha to "Salat Idul Adha"
    )

    private val menuPuasa = listOf(
        R.id.btnPuasaSeninKamis to "Puasa Senin Kamis",
        R.id.btnPuasaAyyamulBidh to "Puasa Ayyamul Bidh",
        R.id.btnPuasaRajab to "Puasa Rajab",
        R.id.btnPuasaSyaban to "Puasa Sya'ban",
        R.id.btnPuasaSyawal to "Puasa Syawal",
        R.id.btnPuasaDzulhijjah to "Puasa Dzulhijjah",
        R.id.btnPuasaMuharram to "Puasa Muharram"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_menu_ibadah)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbarIbadah)
        toolbar.setNavigationOnClickListener { finish() }

        for ((id, nama) in menuSalat) {
            findViewById<Button>(id).setOnClickListener { bukaPengingatSalat(nama) }
        }
        for ((id, nama) in menuPuasa) {
            findViewById<Button>(id).setOnClickListener { bukaPengingatPuasa(nama) }
        }

        findViewById<Button>(R.id.btnPuasaWeton).setOnClickListener {
            startActivity(Intent(this, PengingatWetonActivity::class.java))
        }
        findViewById<Button>(R.id.btnPuasaRamadan).setOnClickListener {
            startActivity(Intent(this, PengingatRamadanActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        // Keadaan tersimpan diumumkan di tombolnya sendiri,
        // satu kali baca, sesudah pengguna mengubahnya.
        for ((id, nama) in menuSalat) {
            findViewById<Button>(id).text = PilihanIbadah.labelStatusSalat(this, nama)
        }
        for ((id, nama) in menuPuasa) {
            findViewById<Button>(id).text = PilihanIbadah.labelStatusPuasa(this, nama)
        }
    }

    private fun bukaPengingatSalat(namaSalat: String) {
        val intent = Intent(this, PengingatSalatActivity::class.java)
        intent.putExtra("NAMA_SALAT", namaSalat)
        startActivity(intent)
    }

    private fun bukaPengingatPuasa(namaPuasa: String) {
        // Puasa membuka layar pengingat puasa sendiri, bukan
        // layar pengingat salat seperti sebelumnya.
        val intent = Intent(this, PengingatPuasaActivity::class.java)
        intent.putExtra("NAMA_PUASA", namaPuasa)
        startActivity(intent)
    }
}
