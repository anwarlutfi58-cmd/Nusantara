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
import com.google.android.material.appbar.MaterialToolbar
import java.util.Calendar

class PengingatWetonActivity : AppCompatActivity() {

    private lateinit var spinnerTgl: Spinner
    private lateinit var spinnerBln: Spinner
    private lateinit var spinnerThn: Spinner
    private lateinit var tvHasil: TextView
    private lateinit var switchAktif: Switch
    private lateinit var tvStatusNada: TextView

    private val listBulan = arrayOf("Januari", "Februari", "Maret", "April", "Mei", "Juni", "Juli", "Agustus", "September", "Oktober", "November", "Desember")
    private val listTgl = (1..31).map { it.toString() }
    private val listThn = (1940..2026).map { it.toString() }.reversed()

    private val ringtonePickerLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == RESULT_OK) {
            val uri = result.data?.getParcelableExtra<android.net.Uri>(RingtoneManager.EXTRA_RINGTONE_PICKED_URI)
            if (uri != null) {
                val prefs = getSharedPreferences("AppSettings", Context.MODE_PRIVATE)
                prefs.edit().putString("ringtone_Puasa Weton", uri.toString()).apply()
                tvStatusNada.text = "Nada saat ini: Kustom dari HP"
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pengingat_weton)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbarWeton)
        toolbar.setNavigationOnClickListener { finish() }

        spinnerTgl = findViewById(R.id.spinnerTglLahir)
        spinnerBln = findViewById(R.id.spinnerBlnLahir)
        spinnerThn = findViewById(R.id.spinnerThnLahir)
        tvHasil = findViewById(R.id.tvHasilWeton)
        switchAktif = findViewById(R.id.switchAktifWeton)
        tvStatusNada = findViewById(R.id.tvStatusNadaWeton)

        spinnerTgl.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, listTgl)
        spinnerBln.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, listBulan)
        spinnerThn.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, listThn)

        val prefs = getSharedPreferences("AppSettings", Context.MODE_PRIVATE)
        val tglTersimpan = prefs.getInt("weton_tgl", 1)
        val blnTersimpan = prefs.getInt("weton_bln", 0)
        val thnTersimpan = prefs.getInt("weton_thn", 2000)

        spinnerTgl.setSelection(tglTersimpan - 1)
        spinnerBln.setSelection(blnTersimpan)
        spinnerThn.setSelection(listThn.indexOf(thnTersimpan.toString()).coerceAtLeast(0))

        val statusAktif = prefs.getBoolean("aktif_Puasa Weton", false)
        switchAktif.isChecked = statusAktif

        if (statusAktif) {
            tvHasil.text = "Weton Anda: ${prefs.getString("weton_hari", "")} ${prefs.getString("weton_pasaran", "")}"
        }

        val nadaKustom = prefs.getString("ringtone_Puasa Weton", null)
        if (nadaKustom != null) tvStatusNada.text = "Nada saat ini: Kustom dari HP"

        switchAktif.setOnCheckedChangeListener { _, isChecked ->
            prefs.edit().putBoolean("aktif_Puasa Weton", isChecked).apply()
            if (!isChecked) {
                batalkanWeton()
            }
        }

        findViewById<Button>(R.id.btnPilihNadaWeton).setOnClickListener {
            val intent = Intent(RingtoneManager.ACTION_RINGTONE_PICKER).apply {
                putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_NOTIFICATION)
                putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true)
                putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, true)
                putExtra(RingtoneManager.EXTRA_RINGTONE_TITLE, "Pilih Nada untuk Puasa Weton")
            }
            ringtonePickerLauncher.launch(intent)
        }

        findViewById<Button>(R.id.btnSimpanWeton).setOnClickListener {
            hitungDanSimpanWeton()
        }
    }

    private fun hitungDanSimpanWeton() {
        val tgl = spinnerTgl.selectedItemPosition + 1
        val bln = spinnerBln.selectedItemPosition
        val thn = listThn[spinnerThn.selectedItemPosition].toInt()

        val cal = Calendar.getInstance()
        cal.set(thn, bln, tgl)
        
        val a = (14 - (bln + 1)) / 12
        val y = thn + 4800 - a
        val m = (bln + 1) + 12 * a - 3
        val jd = tgl + (153 * m + 2) / 5 + 365 * y + y / 4 - y / 100 + y / 400 - 32045
        
        val indexPasaran = jd % 5
        val pasaran = arrayOf("Legi", "Pahing", "Pon", "Wage", "Kliwon")[indexPasaran]
        
        val indexHari = cal.get(Calendar.DAY_OF_WEEK) - 1
        val hari = arrayOf("Ahad", "Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu")[indexHari]

        val wetonLengkap = "$hari $pasaran"
        tvHasil.text = "Weton Anda: $wetonLengkap"

        val prefs = getSharedPreferences("AppSettings", Context.MODE_PRIVATE)
        prefs.edit().apply {
            putInt("weton_tgl", tgl)
            putInt("weton_bln", bln)
            putInt("weton_thn", thn)
            putString("weton_hari", hari)
            putString("weton_pasaran", pasaran)
            apply()
        }

        if (switchAktif.isChecked) {
            jadwalkanAlarmWeton(hari, pasaran)
        } else {
            Toast.makeText(this, "Pengingat dinonaktifkan", Toast.LENGTH_SHORT).show()
        }
    }

    private fun jadwalkanAlarmWeton(targetHari: String, targetPasaran: String) {
        val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(this, AlarmReceiver::class.java).apply {
            putExtra("NAMA_SALAT", "Puasa Weton")
        }
        val pendingIntent = PendingIntent.getBroadcast(this, 400, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

        val cal = Calendar.getInstance()
        for (i in 0..35) {
            val a = (14 - (cal.get(Calendar.MONTH) + 1)) / 12
            val y = cal.get(Calendar.YEAR) + 4800 - a
            val m = (cal.get(Calendar.MONTH) + 1) + 12 * a - 3
            val jd = cal.get(Calendar.DAY_OF_MONTH) + (153 * m + 2) / 5 + 365 * y + y / 4 - y / 100 + y / 400 - 32045
            val pasaranSekarang = arrayOf("Legi", "Pahing", "Pon", "Wage", "Kliwon")[jd % 5]
            val hariSekarang = arrayOf("Ahad", "Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu")[cal.get(Calendar.DAY_OF_WEEK) - 1]

            if (hariSekarang == targetHari && pasaranSekarang == targetPasaran) {
                cal.set(Calendar.HOUR_OF_DAY, 4)
                cal.set(Calendar.MINUTE, 0)
                cal.set(Calendar.SECOND, 0)
                
                if (cal.timeInMillis > System.currentTimeMillis()) {
                    try {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, cal.timeInMillis, pendingIntent)
                        } else {
                            alarmManager.setExact(AlarmManager.RTC_WAKEUP, cal.timeInMillis, pendingIntent)
                        }
                        Toast.makeText(this, "Pengingat $targetHari $targetPasaran disimpan", Toast.LENGTH_LONG).show()
                    } catch (e: SecurityException) {
                        Toast.makeText(this, "Gagal: Butuh izin Exact Alarm", Toast.LENGTH_SHORT).show()
                    }
                    return
                }
            }
            cal.add(Calendar.DAY_OF_MONTH, 1)
        }
    }

    private fun batalkanWeton() {
        val intent = Intent(this, AlarmReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(this, 400, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarmManager.cancel(pendingIntent)
        Toast.makeText(this, "Pengingat Weton dibatalkan", Toast.LENGTH_SHORT).show()
    }
}