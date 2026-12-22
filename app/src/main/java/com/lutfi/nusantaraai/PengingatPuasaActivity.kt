package com.lutfi.nusantaraai

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.appbar.MaterialToolbar
import java.util.Calendar

class PengingatPuasaActivity : AppCompatActivity() {

    private lateinit var namaPuasa: String
    private lateinit var switchAktif: Switch
    private lateinit var tvStatusNada: TextView
    private lateinit var tvInfoTanggal: TextView

    private val ringtonePickerLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == RESULT_OK) {
            val uri = result.data?.getParcelableExtra<android.net.Uri>(RingtoneManager.EXTRA_RINGTONE_PICKED_URI)
            if (uri != null) {
                val prefs = getSharedPreferences("AppSettings", Context.MODE_PRIVATE)
                prefs.edit().putString("ringtone_$namaPuasa", uri.toString()).apply()
                tvStatusNada.text = "Nada saat ini: Kustom dari HP"
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pengingat_puasa)

        namaPuasa = intent.getStringExtra("NAMA_PUASA") ?: "Puasa Sunnah"

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbarPuasa)
        toolbar.title = "Pengingat $namaPuasa"
        toolbar.setNavigationOnClickListener { finish() }

        val tvJudul = findViewById<TextView>(R.id.tvJudulPuasa)
        tvInfoTanggal = findViewById(R.id.tvInfoTanggal)
        switchAktif = findViewById(R.id.switchAktifPuasa)
        tvStatusNada = findViewById(R.id.tvStatusNadaPuasa)

        tvJudul.text = namaPuasa
        
        // Tampilkan tanggal Masehi otomatis
        tampilkanInfoTanggal()

        val prefs = getSharedPreferences("AppSettings", Context.MODE_PRIVATE)
        val statusAktif = prefs.getBoolean("aktif_$namaPuasa", false)
        switchAktif.isChecked = statusAktif

        val nadaKustom = prefs.getString("ringtone_$namaPuasa", null)
        if (nadaKustom != null) tvStatusNada.text = "Nada saat ini: Kustom dari HP"

        switchAktif.setOnCheckedChangeListener { _, isChecked ->
            prefs.edit().putBoolean("aktif_$namaPuasa", isChecked).apply()
            if (isChecked) {
                jadwalkanPuasa(namaPuasa)
            } else {
                batalkanPuasa(namaPuasa)
            }
        }

        findViewById<Button>(R.id.btnPilihNadaPuasa).setOnClickListener {
            val intent = Intent(RingtoneManager.ACTION_RINGTONE_PICKER).apply {
                putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_NOTIFICATION)
                putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true)
                putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, true)
                putExtra(RingtoneManager.EXTRA_RINGTONE_TITLE, "Pilih Nada untuk $namaPuasa")
            }
            ringtonePickerLauncher.launch(intent)
        }

        findViewById<Button>(R.id.btnSimpanPuasa).setOnClickListener {
            Toast.makeText(this, "Pengaturan disimpan", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun ormasPilihan(): String {
        val prefs = getSharedPreferences("AppSettings", Context.MODE_PRIVATE)
        return prefs.getString("ramadan_mazhab", "NU") ?: "NU"
    }

    private fun tampilkanInfoTanggal() {
        val info = DataKalenderIslam.getInfoPuasa(namaPuasa, ormasPilihan())
        val keterangan = LogikaPuasa.keteranganMasa(namaPuasa)
        if (info != null) {
            tvInfoTanggal.text = "Tanggal Mulai:\n${info.tanggalMasehi}\n\n(${info.namaHijriah})" +
                (if (keterangan != null) "\n\n$keterangan" else "")
        } else if (namaPuasa.contains("Senin", true)) {
            tvInfoTanggal.text = "Pengingat otomatis setiap hari Senin dan Kamis. Alarm akan berbunyi jam 03:00 pagi."
        } else {
            tvInfoTanggal.text = "Pengingat puasa sunnah akan aktif sesuai jadwal."
        }
    }

    private fun jadwalkanPuasa(nama: String) {
        val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val prefs = getSharedPreferences("AppSettings", Context.MODE_PRIVATE)
        
        // Ambil lokasi
        val lat = prefs.getString("saved_lat", "-7.2504")!!.toDouble()
        val lng = prefs.getString("saved_lng", "112.7688")!!.toDouble()

        when {
            nama.contains("Syawal", true) -> {
                val info = DataKalenderIslam.getInfoPuasa("Puasa Syawal", ormasPilihan())
                if (info != null) {
                    for (i in 0..5) { // 6 hari
                        val targetCal = Calendar.getInstance()
                        targetCal.timeInMillis = info.tanggalMulai
                        targetCal.add(Calendar.DAY_OF_MONTH, i)
                        targetCal.set(Calendar.HOUR_OF_DAY, 3)
                        targetCal.set(Calendar.MINUTE, 0)
                        if (targetCal.timeInMillis > System.currentTimeMillis()) {
                            setAlarm(alarmManager, targetCal.timeInMillis, nama, 500 + i)
                        }
                    }
                }
                Toast.makeText(this, "Pengingat 6 hari Syawal dijadwalkan", Toast.LENGTH_SHORT).show()
            }
            nama.contains("Senin", true) -> {
                for (i in 1..14) {
                    val targetCal = Calendar.getInstance()
                    targetCal.add(Calendar.DAY_OF_MONTH, i)
                    val dayOfWeek = targetCal.get(Calendar.DAY_OF_WEEK)
                    if (dayOfWeek == Calendar.MONDAY || dayOfWeek == Calendar.THURSDAY) {
                        targetCal.set(Calendar.HOUR_OF_DAY, 3)
                        targetCal.set(Calendar.MINUTE, 0)
                        setAlarm(alarmManager, targetCal.timeInMillis, nama, 600 + i)
                    }
                }
                Toast.makeText(this, "Pengingat Senin & Kamis dijadwalkan", Toast.LENGTH_SHORT).show()
            }
            nama.contains("Rajab", true) -> {
                val info = DataKalenderIslam.getInfoPuasa("Puasa Rajab", ormasPilihan())
                if (info != null) {
                    // Masa Rajab 1 sampai 10 Rajab saja; yang
                    // sudah lewat tidak dijadwalkan, sesudah
                    // 10 Rajab pengingat berhenti.
                    for (i in 0..9) {
                        val targetCal = Calendar.getInstance().apply { timeInMillis = info.tanggalMulai }
                        targetCal.add(Calendar.DAY_OF_MONTH, i)
                        targetCal.set(Calendar.HOUR_OF_DAY, 3)
                        targetCal.set(Calendar.MINUTE, 0)
                        setAlarm(alarmManager, targetCal.timeInMillis, nama, 700 + i)
                    }
                }
                Toast.makeText(this, "Pengingat puasa Rajab 1 sampai 10 Rajab dijadwalkan", Toast.LENGTH_SHORT).show()
            }
            nama.contains("Sya'ban", true) -> {
                val info = DataKalenderIslam.getInfoPuasa("Puasa Sya'ban", ormasPilihan())
                if (info != null) {
                    // Masa Sya'ban 1 sampai 15 Sya'ban saja;
                    // sesudah itu pengingat berhenti.
                    for (i in 0..14) {
                        val targetCal = Calendar.getInstance().apply { timeInMillis = info.tanggalMulai }
                        targetCal.add(Calendar.DAY_OF_MONTH, i)
                        targetCal.set(Calendar.HOUR_OF_DAY, 3)
                        targetCal.set(Calendar.MINUTE, 0)
                        setAlarm(alarmManager, targetCal.timeInMillis, nama, 800 + i)
                    }
                }
                Toast.makeText(this, "Pengingat puasa Sya'ban 1 sampai 15 Sya'ban dijadwalkan", Toast.LENGTH_SHORT).show()
            }
            nama.contains("Dzulhijjah", true) -> {
                val info = DataKalenderIslam.getInfoPuasa("Puasa Dzulhijjah", ormasPilihan())
                if (info != null) {
                    for (i in 0..1) {
                        val targetCal = Calendar.getInstance().apply { timeInMillis = info.tanggalMulai }
                        targetCal.add(Calendar.DAY_OF_MONTH, i)
                        targetCal.set(Calendar.HOUR_OF_DAY, 3)
                        setAlarm(alarmManager, targetCal.timeInMillis, nama, 900 + i)
                    }
                }
            }
            nama.contains("Muharram", true) -> {
                val info = DataKalenderIslam.getInfoPuasa("Puasa Muharram", ormasPilihan())
                if (info != null) {
                    for (i in 0..1) {
                        val targetCal = Calendar.getInstance().apply { timeInMillis = info.tanggalMulai }
                        targetCal.add(Calendar.DAY_OF_MONTH, i)
                        targetCal.set(Calendar.HOUR_OF_DAY, 3)
                        setAlarm(alarmManager, targetCal.timeInMillis, nama, 1000 + i)
                    }
                }
            }
        }
    }

    private fun setAlarm(alarmManager: AlarmManager, timeMs: Long, nama: String, requestCode: Int) {
        if (timeMs > System.currentTimeMillis()) {
            val intent = Intent(this, AlarmReceiver::class.java).apply {
                putExtra("NAMA_SALAT", nama)
            }
            val pendingIntent = PendingIntent.getBroadcast(this, requestCode, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, timeMs, pendingIntent)
                } else {
                    alarmManager.setExact(AlarmManager.RTC_WAKEUP, timeMs, pendingIntent)
                }
            } catch (e: SecurityException) {
                Toast.makeText(this, "Gagal: Butuh izin Exact Alarm", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun batalkanPuasa(nama: String) {
        val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(this, AlarmReceiver::class.java)
        for (code in 500..1005) {
            val pendingIntent = PendingIntent.getBroadcast(this, code, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            alarmManager.cancel(pendingIntent)
        }
        Toast.makeText(this, "Pengingat $nama dibatalkan", Toast.LENGTH_SHORT).show()
    }
}