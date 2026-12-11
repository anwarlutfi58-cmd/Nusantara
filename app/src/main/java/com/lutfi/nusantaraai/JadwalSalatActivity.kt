package com.lutfi.nusantaraai

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.appbar.MaterialToolbar
import kotlinx.coroutines.launch

class JadwalSalatActivity : AppCompatActivity() {

    private lateinit var tvLokasi: TextView
    private lateinit var tvTanggal: TextView
    private lateinit var rvJadwal: RecyclerView
    private lateinit var jadwalSalatHelper: JadwalSalatHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_jadwal_salat)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbarJadwal)
        toolbar.setNavigationOnClickListener { finish() }

        tvLokasi = findViewById(R.id.tvLokasi)
        tvTanggal = findViewById(R.id.tvTanggalHijriah)
        rvJadwal = findViewById(R.id.rvJadwalSalat)
        rvJadwal.layoutManager = LinearLayoutManager(this)

        jadwalSalatHelper = JadwalSalatHelper(this)

        tvTanggal.text = KalenderHelper.getTanggalLengkap(this)

        findViewById<Button>(R.id.btnMenuIbadah).setOnClickListener {
            startActivity(Intent(this, MenuIbadahActivity::class.java))
        }

        cekIzinDanAmbilLokasi()
    }

    private fun cekIzinDanAmbilLokasi() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.ACCESS_FINE_LOCATION), 100)
        } else {
            muatJadwalSalat()
        }
    }

    private fun muatJadwalSalat() {
        tvLokasi.text = "Mencari lokasi..."
        lifecycleScope.launch {
            val hasil = jadwalSalatHelper.ambilLokasiDanWaktuSalat()
            tvLokasi.text = hasil.lokasi
            
            rvJadwal.adapter = AdapterJadwalSalat(hasil.jadwal) { jadwal ->
                // PERBAIKAN: Semua waktu bisa diketuk (Wajib, Terbit, Sunnah)
                val intent = Intent(this@JadwalSalatActivity, PengingatSalatActivity::class.java)
                intent.putExtra("NAMA_SALAT", jadwal.nama)
                startActivity(intent)
            }
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 100 && grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            muatJadwalSalat()
        } else {
            tvLokasi.text = "Izin ditolak. Memakai Lokasi Default."
            muatJadwalSalat()
        }
    }
}