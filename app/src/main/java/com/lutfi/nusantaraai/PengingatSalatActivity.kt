package com.lutfi.nusantaraai

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.batoulapps.adhan.CalculationMethod
import com.batoulapps.adhan.Coordinates
import com.batoulapps.adhan.PrayerTimes
import com.batoulapps.adhan.data.DateComponents
import com.google.android.material.appbar.MaterialToolbar
import java.util.Date

class PengingatSalatActivity : AppCompatActivity() {

    private lateinit var namaSalat: String
    private lateinit var switchAktif: Switch
    private lateinit var tvStatusNada: TextView
    private lateinit var spinnerPengingat: Spinner
    private lateinit var layoutPengingat: View

    private val listWaktuWajib = listOf("Subuh", "Dzuhur", "Ashar", "Maghrib", "Isya")
    // Nama persis tombol menu ibadah; sebelumnya tertulis
    // "Idul Fitri"/"Idul Adha" sehingga tidak pernah cocok dan
    // pengingat salat Id tidak pernah terjadwal.
    private val listSalatId = listOf("Salat Idul Fitri", "Salat Idul Adha")
    private val listPengingat = arrayOf("Nonaktif", "5 Menit", "10 Menit", "15 Menit", "20 Menit", "30 Menit")
    private val listMenit = intArrayOf(0, 5, 10, 15, 20, 30)

    private val ringtonePickerLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == RESULT_OK) {
            val uri = result.data?.getParcelableExtra<android.net.Uri>(RingtoneManager.EXTRA_RINGTONE_PICKED_URI)
            if (uri != null) {
                val prefs = getSharedPreferences("AppSettings", Context.MODE_PRIVATE)
                prefs.edit().putString("ringtone_$namaSalat", uri.toString()).apply()
                tvStatusNada.text = "Nada saat ini: Kustom dari HP"
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pengingat_salat)

        namaSalat = intent.getStringExtra("NAMA_SALAT") ?: "Subuh"

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbarPengingat)
        toolbar.title = "Pengaturan $namaSalat"
        toolbar.setNavigationOnClickListener { finish() }

        val tvJudul = findViewById<TextView>(R.id.tvJudulWaktu)
        val keterangan = LogikaSalatSunnah.keteranganWaktu(namaSalat)
        tvJudul.text = if (keterangan != null) "$namaSalat\n$keterangan" else namaSalat

        switchAktif = findViewById(R.id.switchAktif)
        tvStatusNada = findViewById(R.id.tvStatusNada)
        spinnerPengingat = findViewById(R.id.spinnerPengingat)
        layoutPengingat = findViewById(R.id.layoutPengingat)

        val prefs = getSharedPreferences("AppSettings", Context.MODE_PRIVATE)

        // Cek apakah waktu ini masuk kategori Wajib/Id
        if (listWaktuWajib.contains(namaSalat) || listSalatId.contains(namaSalat)) {
            layoutPengingat.visibility = View.VISIBLE
            spinnerPengingat.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, listPengingat)
            
            val menitTersimpan = prefs.getInt("pengingat_$namaSalat", 0)
            val indexTersimpan = listMenit.indexOf(menitTersimpan).coerceAtLeast(0)
            spinnerPengingat.setSelection(indexTersimpan)
        } else {
            // Untuk Terbit & Sunnah: Sembunyikan pilihan pengingat
            layoutPengingat.visibility = View.GONE
        }

        val statusAktif = if (listWaktuWajib.contains(namaSalat)) {
            prefs.getBoolean("aktif_$namaSalat", true)
        } else {
            // Sholat sunnah: nama menu dan nama kunci disamakan.
            PilihanIbadah.aktifSalatSunnah(this, namaSalat)
        }
        switchAktif.isChecked = statusAktif
        perbaruiLabelSaklar(statusAktif)

        val nadaKustom = prefs.getString("ringtone_$namaSalat", null)
        if (nadaKustom != null) tvStatusNada.text = "Nada saat ini: Kustom dari HP"

        switchAktif.setOnCheckedChangeListener { _, isChecked ->
            // Simpan dengan nama menu dan nama kunci penjadwal
            // supaya tidak ada jalur yang membaca nama lama.
            prefs.edit()
                .putBoolean("aktif_$namaSalat", isChecked)
                .putBoolean("aktif_${LogikaSalatSunnah.namaKunci(namaSalat)}", isChecked)
                .apply()
            perbaruiLabelSaklar(isChecked)
            jadwalkanUlangAlarm()
            Toast.makeText(
                this,
                if (isChecked) "Pengingat $namaSalat aktif" else "Pengingat $namaSalat nonaktif",
                Toast.LENGTH_SHORT
            ).show()
        }

        spinnerPengingat.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                prefs.edit().putInt("pengingat_$namaSalat", listMenit[position]).apply()
                if (switchAktif.isChecked) jadwalkanUlangAlarm()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        findViewById<Button>(R.id.btnPilihNada).setOnClickListener {
            val intent = Intent(RingtoneManager.ACTION_RINGTONE_PICKER).apply {
                putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_NOTIFICATION)
                putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true)
                putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, true)
                putExtra(RingtoneManager.EXTRA_RINGTONE_TITLE, "Pilih Nada untuk $namaSalat")
            }
            ringtonePickerLauncher.launch(intent)
        }
    }

    private fun perbaruiLabelSaklar(aktif: Boolean) {
        switchAktif.text = if (aktif) "Aktif" else "Nonaktif"
        switchAktif.contentDescription =
            "Aktifkan pengingat $namaSalat, ${if (aktif) "aktif" else "nonaktif"}"
    }

    private fun jadwalkanUlangAlarm() {
        val prefs = getSharedPreferences("AppSettings", Context.MODE_PRIVATE)
        val lat = prefs.getString("saved_lat", "-7.2504")!!.toDouble()
        val lng = prefs.getString("saved_lng", "112.7688")!!.toDouble()
        
        val helper = JadwalSalatHelper(this)
        helper.jadwalkanAlarm7Hari(lat, lng)
        Toast.makeText(this, "Pengaturan disimpan & alarm diperbarui", Toast.LENGTH_SHORT).show()
    }
}