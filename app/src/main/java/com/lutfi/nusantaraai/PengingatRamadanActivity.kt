package com.lutfi.nusantaraai

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.os.Build
import android.os.Bundle
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.batoulapps.adhan.CalculationMethod
import com.batoulapps.adhan.Coordinates
import com.batoulapps.adhan.PrayerTimes
import com.batoulapps.adhan.data.DateComponents
import com.google.android.material.appbar.MaterialToolbar
import java.text.SimpleDateFormat
import java.util.*

class PengingatRamadanActivity : AppCompatActivity() {

    private lateinit var spinnerMazhab: Spinner
    private lateinit var spinnerWaktuSahur: Spinner
    private lateinit var tvInfoRamadan: TextView
    private lateinit var tvStatusRamadan: TextView
    private lateinit var tvStatusNada: TextView
    private lateinit var switchAktif: Switch

    private val listMazhab = arrayOf("Nahdlatul Ulama (NU)", "Muhammadiyah")
    private val listWaktuSahur = arrayOf("2 Jam Sebelum Imsak", "1 Jam Sebelum Imsak", "90 Menit Sebelum Imsak", "30 Menit Sebelum Imsak")
    private val listMenit = intArrayOf(120, 60, 90, 30)

    private val ringtonePickerLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == RESULT_OK) {
            val uri = result.data?.getParcelableExtra<android.net.Uri>(RingtoneManager.EXTRA_RINGTONE_PICKED_URI)
            if (uri != null) {
                val prefs = getSharedPreferences("AppSettings", Context.MODE_PRIVATE)
                prefs.edit().putString("ringtone_Sahur", uri.toString()).apply()
                tvStatusNada.text = "Nada saat ini: Kustom dari HP"
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pengingat_ramadan)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbarRamadan)
        toolbar.setNavigationOnClickListener { finish() }

        spinnerMazhab = findViewById(R.id.spinnerMazhab)
        spinnerWaktuSahur = findViewById(R.id.spinnerWaktuSahur)
        tvInfoRamadan = findViewById(R.id.tvInfoRamadan)
        tvStatusRamadan = findViewById(R.id.tvStatusRamadan)
        tvStatusNada = findViewById(R.id.tvStatusNadaRamadan)
        switchAktif = findViewById(R.id.switchAktifRamadan)

        spinnerMazhab.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, listMazhab)
        // Satu pilihan yang sama dengan Pengaturan Kalender
        // (kunci ramadan_mazhab): menentukan semua tanggal
        // Hijriah aplikasi, bukan hanya awal Ramadan.
        spinnerMazhab.contentDescription =
            "Ketetapan tanggal Hijriah: Nahdlatul Ulama atau Muhammadiyah. Pilihan ini menentukan semua tanggal Hijriah di aplikasi, termasuk awal Ramadan. Tanggal menyesuaikan sendiri, tidak perlu mengisi manual."
        spinnerWaktuSahur.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, listWaktuSahur)

        val prefs = getSharedPreferences("AppSettings", Context.MODE_PRIVATE)
        val mazhabTersimpan = prefs.getInt("ramadan_mazhab_index", 0)
        val sahurTersimpan = prefs.getInt("ramadan_sahur_index", 3)
        spinnerMazhab.setSelection(mazhabTersimpan)
        spinnerWaktuSahur.setSelection(sahurTersimpan)

        switchAktif.isChecked = prefs.getBoolean("ramadan_aktif", false)
        perbaruiTampilan()

        // Update info setiap kali mazhab diganti
        spinnerMazhab.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(p0: AdapterView<*>?, p1: android.view.View?, p2: Int, p3: Long) {
                perbaruiTampilan()
            }
            override fun onNothingSelected(p0: AdapterView<*>?) {}
        }

        // Nada dering
        val nadaKustom = prefs.getString("ringtone_Sahur", null)
        if (nadaKustom != null) tvStatusNada.text = "Nada saat ini: Kustom dari HP"

        findViewById<Button>(R.id.btnPilihNadaRamadan).setOnClickListener {
            val intent = Intent(RingtoneManager.ACTION_RINGTONE_PICKER).apply {
                putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_NOTIFICATION)
                putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true)
                putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, true)
                putExtra(RingtoneManager.EXTRA_RINGTONE_TITLE, "Pilih Nada untuk Sahur")
            }
            ringtonePickerLauncher.launch(intent)
        }

        findViewById<Button>(R.id.btnSimpanRamadan).setOnClickListener {
            simpanDanJadwalkan()
        }
    }

    private fun getMazhabCode(): String {
        return if (spinnerMazhab.selectedItemPosition == 1) "Muhammadiyah" else "NU"
    }

    private fun perbaruiTampilan() {
        val mazhab = getMazhabCode()
        val info = DataKalenderIslam.getRamadanStartDate(mazhab)
        val infoMuh = DataKalenderIslam.getRamadanStartDate("Muhammadiyah")
        val infoNU = DataKalenderIslam.getRamadanStartDate("NU")

        tvInfoRamadan.text = buildString {
            append("🌙 Ramadan ${info.tahunHijriah} H:\n\n")
            append("• Nahdlatul Ulama (rukyat LF PBNU dan sidang isbat):\n  Mulai ${infoNU.tanggalMasehi}, ${infoNU.durasiHari} hari\n\n")
            append("• Muhammadiyah (hisab KHGT):\n  Mulai ${infoMuh.tanggalMasehi}, ${infoMuh.durasiHari} hari\n\n")
            append("📌 Pilihan dipakai: ${if (mazhab == "NU") "Nahdlatul Ulama" else "Muhammadiyah"}\n")
            append("Tanggal mulai: ${info.tanggalMasehi}. Tanggal menyesuaikan sendiri mengikuti pilihan, tidak perlu mengisi manual.")
        }

        val prefs = getSharedPreferences("AppSettings", Context.MODE_PRIVATE)
        val isAktif = prefs.getBoolean("ramadan_aktif", false)
        if (isAktif) {
            tvStatusRamadan.text = "✅ Aktif — Pengingat akan menyala saat Ramadan tiba"
            tvStatusRamadan.setTextColor(0xFF10B981.toInt())
        } else {
            tvStatusRamadan.text = "❌ Tidak Aktif"
            tvStatusRamadan.setTextColor(0xFFEF4444.toInt())
        }
    }

    private fun simpanDanJadwalkan() {
        val mazhab = getMazhabCode()
        val sahurIndex = spinnerWaktuSahur.selectedItemPosition
        val prefs = getSharedPreferences("AppSettings", Context.MODE_PRIVATE)

        prefs.edit().apply {
            putInt("ramadan_mazhab_index", spinnerMazhab.selectedItemPosition)
            putInt("ramadan_sahur_index", sahurIndex)
            putString("ramadan_mazhab", mazhab)
            apply()
        }

        if (switchAktif.isChecked) {
            val info = DataKalenderIslam.getRamadanStartDate(mazhab)
            // Lama Ramadan dari ketetapan masing-masing ormas,
            // tidak dikunci 29 atau 30 menurut ormas.
            val durasiHari = info.durasiHari
            val endDate = DataKalenderIslam.getEndDate(info.tanggalMulai, durasiHari)

            prefs.edit().apply {
                putBoolean("ramadan_aktif", true)
                putLong("ramadan_start", info.tanggalMulai)
                putLong("ramadan_end", endDate)
                apply()
            }

            jadwalkanSemuaAlarmRamadan()
            Toast.makeText(this, "Pengingat Ramadan dijadwalkan otomatis mulai ${info.tanggalMasehi}", Toast.LENGTH_LONG).show()
        } else {
            prefs.edit().putBoolean("ramadan_aktif", false).apply()
            batalkanSemuaAlarmRamadan()
            Toast.makeText(this, "Pengingat Ramadan dimatikan", Toast.LENGTH_SHORT).show()
        }

        // Pilihan ketetapan menentukan semua tanggal
        // Hijriah: alarm 7 hari termasuk notifikasi
        // "Telah masuk tanggal Hijriah ..." dijadwalkan
        // ulang sekarang, kode permintaan sama menimpa
        // alarm lama, isi dihitung ulang saat berbunyi.
        val lat = prefs.getString("saved_lat", "-7.2504")!!.toDouble()
        val lng = prefs.getString("saved_lng", "112.7688")!!.toDouble()
        JadwalSalatHelper(this).jadwalkanAlarm7Hari(lat, lng)

        perbaruiTampilan()
    }

    private fun jadwalkanSemuaAlarmRamadan() {
        val prefs = getSharedPreferences("AppSettings", Context.MODE_PRIVATE)
        if (!prefs.getBoolean("ramadan_aktif", false)) return

        val startDate = prefs.getLong("ramadan_start", 0L)
        val endDate = prefs.getLong("ramadan_end", 0L)
        val sahurMenit = listMenit[prefs.getInt("ramadan_sahur_index", 3)]
        val lat = prefs.getString("saved_lat", "-7.2504")!!.toDouble()
        val lng = prefs.getString("saved_lng", "112.7688")!!.toDouble()

        if (startDate == 0L) return

        val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val startCal = Calendar.getInstance().apply { timeInMillis = startDate }
        
        // Jadwalkan untuk semua hari Ramadan
        for (dayOffset in 0 until 30) {
            val dayCal = startCal.clone() as Calendar
            dayCal.add(Calendar.DAY_OF_MONTH, dayOffset)
            // endDate adalah 1 Syawal; alarm sahur/berbuka
            // tidak boleh berbunyi pada hari raya.
            if (dayCal.timeInMillis >= endDate) break

            val dateComponents = DateComponents.from(dayCal.time)
            val coordinates = Coordinates(lat, lng)
            val params = CalculationMethod.SINGAPORE.parameters
            val prayerTimes = PrayerTimes(coordinates, dateComponents, params)

            val imsakTimeMs = prayerTimes.fajr.time - (10 * 60 * 1000L)
            val sahurTimeMs = imsakTimeMs - (sahurMenit * 60 * 1000L)
            val maghribTimeMs = prayerTimes.maghrib.time

            // Alarm Sahur
            if (sahurTimeMs > System.currentTimeMillis()) {
                setAlarm(alarmManager, sahurTimeMs, "Sahur Ramadan", 1000 + dayOffset * 3)
            }
            // Alarm Imsak
            if (imsakTimeMs > System.currentTimeMillis()) {
                setAlarm(alarmManager, imsakTimeMs, "Imsak Ramadan", 1000 + dayOffset * 3 + 1)
            }
            // Alarm Berbuka
            if (maghribTimeMs > System.currentTimeMillis()) {
                setAlarm(alarmManager, maghribTimeMs, "Berbuka Puasa", 1000 + dayOffset * 3 + 2)
            }
        }
    }

    private fun setAlarm(alarmManager: AlarmManager, timeMs: Long, nama: String, requestCode: Int) {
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

    private fun batalkanSemuaAlarmRamadan() {
        val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(this, AlarmReceiver::class.java)
        for (code in 1000..1099) {
            val pendingIntent = PendingIntent.getBroadcast(this, code, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            alarmManager.cancel(pendingIntent)
        }
    }
}