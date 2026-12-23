package com.lutfi.nusantaraai

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.RadioButton
import android.widget.RadioGroup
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
        val statusAktif = PilihanIbadah.aktifPuasa(this, namaPuasa)
        switchAktif.isChecked = statusAktif
        perbaruiLabelSaklar(statusAktif)
        tampilkanPilihanHari()

        val nadaKustom = prefs.getString("ringtone_$namaPuasa", null)
        if (nadaKustom != null) tvStatusNada.text = "Nada saat ini: Kustom dari HP"

        switchAktif.setOnCheckedChangeListener { _, isChecked ->
            prefs.edit().putBoolean("aktif_$namaPuasa", isChecked).apply()
            perbaruiLabelSaklar(isChecked)
            if (isChecked) {
                jadwalkanPuasa(namaPuasa)
            } else {
                batalkanPuasa(namaPuasa)
            }
            jadwalkanUlangNotifikasi()
            Toast.makeText(
                this,
                if (isChecked) "Pengingat $namaPuasa aktif" else "Pengingat $namaPuasa nonaktif",
                Toast.LENGTH_SHORT
            ).show()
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

    private fun perbaruiLabelSaklar(aktif: Boolean) {
        // Satu label jelas untuk TalkBack: nama puasa dan
        // keadaannya, dibaca sekali bersama keadaan saklar.
        switchAktif.text = if (aktif) "Aktif" else "Nonaktif"
        switchAktif.contentDescription =
            "Aktifkan pengingat $namaPuasa, ${if (aktif) "aktif" else "nonaktif"}"
    }

    private fun tampilkanPilihanHari() {
        val card = findViewById<View>(R.id.cardPilihanHari)
        val grup = findViewById<RadioGroup>(R.id.grupPilihanHari)
        val pilihan = PilihanIbadah.pilihanHari(namaPuasa)
        if (pilihan.isEmpty()) {
            card.visibility = View.GONE
            return
        }
        card.visibility = View.VISIBLE
        val terpilih = PilihanIbadah.hariTerpilih(this, namaPuasa)
        grup.removeAllViews()
        for ((hari, label) in pilihan) {
            val tombol = RadioButton(this).apply {
                id = View.generateViewId()
                text = label
                contentDescription = "Pilihan jumlah hari $namaPuasa: $label"
                isChecked = hari == terpilih
                setTextColor(0xFFF8FAFC.toInt())
            }
            tombol.setOnCheckedChangeListener { _, dipilih ->
                if (dipilih) {
                    val kunci = PilihanIbadah.kunciHari(namaPuasa) ?: return@setOnCheckedChangeListener
                    getSharedPreferences("AppSettings", Context.MODE_PRIVATE)
                        .edit().putInt(kunci, hari).apply()
                    if (switchAktif.isChecked) jadwalkanPuasa(namaPuasa)
                    jadwalkanUlangNotifikasi()
                    Toast.makeText(
                        this, "Pilihan $namaPuasa: $label", Toast.LENGTH_SHORT
                    ).show()
                }
            }
            grup.addView(tombol)
        }
    }

    private fun jadwalkanUlangNotifikasi() {
        val prefs = getSharedPreferences("AppSettings", Context.MODE_PRIVATE)
        val lat = prefs.getString("saved_lat", "-7.2504")!!.toDouble()
        val lng = prefs.getString("saved_lng", "112.7688")!!.toDouble()
        JadwalSalatHelper(this).jadwalkanAlarm7Hari(lat, lng)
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
                    // Jumlah hari mengikuti pilihan pengguna:
                    // 3 hari berhenti sesudah 3 Rajab, 10 hari
                    // berhenti sesudah 10 Rajab.
                    val jumlahHari = PilihanIbadah.hariTerpilih(this, nama) ?: 10
                    for (i in 0 until jumlahHari) {
                        val targetCal = Calendar.getInstance().apply { timeInMillis = info.tanggalMulai }
                        targetCal.add(Calendar.DAY_OF_MONTH, i)
                        targetCal.set(Calendar.HOUR_OF_DAY, 3)
                        targetCal.set(Calendar.MINUTE, 0)
                        setAlarm(alarmManager, targetCal.timeInMillis, nama, 700 + i)
                    }
                }
                Toast.makeText(this, "Pengingat puasa Rajab ${PilihanIbadah.hariTerpilih(this, nama) ?: 10} hari dijadwalkan", Toast.LENGTH_SHORT).show()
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
                    // info.tanggalMulai adalah 8 Dzulhijjah.
                    // Pilihan 2 hari: Tarwiyah 8 dan Arafah 9.
                    // Pilihan 9 hari: mulai 1 Dzulhijjah.
                    val jumlahHari = PilihanIbadah.hariTerpilih(this, nama) ?: 9
                    val mulaiOffset = if (jumlahHari <= 2) 0 else -7
                    for (i in 0 until jumlahHari) {
                        val targetCal = Calendar.getInstance().apply { timeInMillis = info.tanggalMulai }
                        targetCal.add(Calendar.DAY_OF_MONTH, mulaiOffset + i)
                        targetCal.set(Calendar.HOUR_OF_DAY, 3)
                        targetCal.set(Calendar.MINUTE, 0)
                        setAlarm(alarmManager, targetCal.timeInMillis, nama, 900 + i)
                    }
                }
                Toast.makeText(this, "Pengingat puasa Dzulhijjah dijadwalkan", Toast.LENGTH_SHORT).show()
            }
            nama.contains("Ayyamul", true) -> {
                // Tanggal 13, 14, 15 tiap bulan; dijadwalkan
                // 31 hari ke depan menurut tanggal Hijriah
                // pilihan pengguna, sisanya lewat notifikasi
                // Hijriah yang dihitung ulang tiap berbunyi.
                for (i in 1..31) {
                    val targetCal = Calendar.getInstance()
                    targetCal.add(Calendar.DAY_OF_MONTH, i)
                    val epoch = LogikaPuasa.hariEpoch(
                        targetCal.get(Calendar.YEAR),
                        targetCal.get(Calendar.MONTH) + 1,
                        targetCal.get(Calendar.DAY_OF_MONTH)
                    )
                    val hijriah = LogikaPuasa.tanggalHijriah(ormasPilihan(), epoch)
                    if (hijriah != null && hijriah.hari in 13..15 && hijriah.bulanIndex != 8) {
                        targetCal.set(Calendar.HOUR_OF_DAY, 3)
                        targetCal.set(Calendar.MINUTE, 0)
                        setAlarm(alarmManager, targetCal.timeInMillis, nama, 1100 + i)
                    }
                }
                Toast.makeText(this, "Pengingat puasa Ayyamul Bidh dijadwalkan", Toast.LENGTH_SHORT).show()
            }
            nama.contains("Muharram", true) -> {
                val info = DataKalenderIslam.getInfoPuasa("Puasa Muharram", ormasPilihan())
                if (info != null) {
                    // Pilihan 1 hari: Asyura saja (info mulai
                    // 9 Muharram, jadi geser sehari). Pilihan
                    // 2 hari: Tasu'a dan Asyura.
                    val jumlahHari = PilihanIbadah.hariTerpilih(this, nama) ?: 2
                    val mulaiOffset = if (jumlahHari <= 1) 1 else 0
                    for (i in 0 until jumlahHari) {
                        val targetCal = Calendar.getInstance().apply { timeInMillis = info.tanggalMulai }
                        targetCal.add(Calendar.DAY_OF_MONTH, mulaiOffset + i)
                        targetCal.set(Calendar.HOUR_OF_DAY, 3)
                        targetCal.set(Calendar.MINUTE, 0)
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
        val rentang = when {
            nama.contains("Syawal", true) -> 500..505
            nama.contains("Senin", true) -> 600..614
            nama.contains("Rajab", true) -> 700..709
            nama.contains("Sya'ban", true) -> 800..814
            nama.contains("Dzulhijjah", true) -> 900..908
            nama.contains("Muharram", true) -> 1000..1001
            nama.contains("Ayyamul", true) -> 1100..1131
            else -> 500..1131
        }
        for (code in rentang) {
            val pendingIntent = PendingIntent.getBroadcast(this, code, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
            alarmManager.cancel(pendingIntent)
        }
        Toast.makeText(this, "Pengingat $nama dibatalkan", Toast.LENGTH_SHORT).show()
    }
}