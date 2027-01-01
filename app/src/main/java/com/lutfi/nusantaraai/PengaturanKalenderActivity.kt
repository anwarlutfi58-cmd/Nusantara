package com.lutfi.nusantaraai

import android.content.Context
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.appbar.MaterialToolbar

class PengaturanKalenderActivity : AppCompatActivity() {

    private val listKalender = arrayOf(
        "Jawa + Hijriah",
        "Hijriah + Masehi",
        "Masehi Saja",
        "Jawa Saja",
        "Hijriah Saja"
    )

    // Pilihan ketetapan tanggal Hijriah (perintah Bos
    // 1 Jan 2027): di Pengaturan harus ada pilihan
    // Muhammadiyah atau Nahdlatul Ulama yang dipilih
    // pengguna, karena ketetapan yang beredar memang bisa
    // berbeda juga di bulan biasa (contoh 1 Rajab 1448 H:
    // KHGT Muhammadiyah 10 Des 2026, LF PBNU 11 Des 2026).
    // Urutan dan kunci simpan sama persis dengan pilihan
    // yang sudah ada di Pengingat Ramadan
    // (ramadan_mazhab_index 0 = NU, 1 = Muhammadiyah;
    // ramadan_mazhab "NU"/"Muhammadiyah"), jadi bukan
    // pilihan kedua yang dobel: satu pilihan yang sama,
    // menentukan semua tanggal Hijriah aplikasi (Beranda,
    // notifikasi, puasa, Ramadan, Idul Fitri, Idul Adha).
    private val listKetetapan = arrayOf(
        "Nahdlatul Ulama (NU)",
        "Muhammadiyah"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pengaturan_kalender)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbarKalender)
        toolbar.setNavigationOnClickListener { finish() }

        val prefs = getSharedPreferences("AppSettings", Context.MODE_PRIVATE)
        val spinner = findViewById<Spinner>(R.id.spinnerKalender)

        spinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, listKalender)

        val saved = prefs.getString("kalender_beranda", "opsi1")
        spinner.setSelection(when(saved) { "opsi2" -> 1; "opsi3" -> 2; "opsi4" -> 3; "opsi5" -> 4; else -> 0 })

        val spinnerKetetapan = findViewById<Spinner>(R.id.spinnerKetetapanHijriah)
        spinnerKetetapan.adapter = ArrayAdapter(
            this, android.R.layout.simple_spinner_dropdown_item, listKetetapan
        )
        spinnerKetetapan.setSelection(prefs.getInt("ramadan_mazhab_index", 0))
        perbaruiLabelKetetapan(spinnerKetetapan)
        spinnerKetetapan.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(p0: AdapterView<*>?, p1: View?, p2: Int, p3: Long) {
                perbaruiLabelKetetapan(spinnerKetetapan)
            }
            override fun onNothingSelected(p0: AdapterView<*>?) {}
        }

        findViewById<Button>(R.id.btnSimpanKalender).setOnClickListener {
            val value = when(spinner.selectedItemPosition) { 1 -> "opsi2"; 2 -> "opsi3"; 3 -> "opsi4"; 4 -> "opsi5"; else -> "opsi1" }
            val ketetapanIndex = spinnerKetetapan.selectedItemPosition
            val ketetapan = if (ketetapanIndex == 1) "Muhammadiyah" else "NU"
            prefs.edit()
                .putString("kalender_beranda", value)
                .putInt("ramadan_mazhab_index", ketetapanIndex)
                .putString("ramadan_mazhab", ketetapan)
                .apply()

            // Mengganti pilihan langsung mengubah tanggal:
            // Beranda memuat ulang tanggal tiap kembali ke
            // layar, dan alarm 7 hari (termasuk notifikasi
            // "Telah masuk tanggal Hijriah ...") dijadwalkan
            // ulang sekarang dengan kode permintaan yang sama
            // menimpa alarm lama; isi notifikasi pun dihitung
            // ulang saat berbunyi dari pilihan terbaru.
            val lat = prefs.getString("saved_lat", "-7.2504")!!.toDouble()
            val lng = prefs.getString("saved_lng", "112.7688")!!.toDouble()
            JadwalSalatHelper(this).jadwalkanAlarm7Hari(lat, lng)

            Toast.makeText(
                this,
                "Kalender disimpan: ${listKalender[spinner.selectedItemPosition]}, " +
                    "ketetapan tanggal Hijriah: ${listKetetapan[ketetapanIndex]}",
                Toast.LENGTH_LONG
            ).show()
            finish()
        }
    }

    private fun perbaruiLabelKetetapan(spinnerKetetapan: Spinner) {
        // Satu label TalkBack utuh terbaca satu kali:
        // nama menu, pilihan yang sedang dipakai, dan
        // kegunaannya.
        val terpilih = listKetetapan[spinnerKetetapan.selectedItemPosition]
        spinnerKetetapan.contentDescription =
            "Ketetapan tanggal Hijriah: $terpilih. Ketuk untuk memilih " +
                "Muhammadiyah atau Nahdlatul Ulama. Pilihan ini menentukan " +
                "semua tanggal Hijriah di aplikasi."
    }
}
