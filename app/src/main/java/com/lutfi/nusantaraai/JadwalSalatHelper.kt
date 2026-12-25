package com.lutfi.nusantaraai

import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.location.Geocoder
import android.location.Location
import android.os.Build
import com.batoulapps.adhan.CalculationMethod
import com.batoulapps.adhan.Coordinates
import com.batoulapps.adhan.PrayerTimes
import com.batoulapps.adhan.data.DateComponents
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.text.SimpleDateFormat
import java.util.*
import kotlin.coroutines.resume

data class HasilJadwalSalat(val lokasi: String, val jadwal: List<ModelJadwalSalat>)

class JadwalSalatHelper(private val context: Context) {
    private val fusedLocationClient: FusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(context)

    @SuppressLint("MissingPermission")
    suspend fun ambilLokasiDanWaktuSalat(): HasilJadwalSalat {
        val prefs = context.getSharedPreferences("AppSettings", Context.MODE_PRIVATE)
        var lat = prefs.getString("saved_lat", "-7.2504")!!.toDouble()
        var lng = prefs.getString("saved_lng", "112.7688")!!.toDouble()
        var namaLokasi = prefs.getString("saved_nama_lokasi", "Lokasi Default (Surabaya)") ?: "Lokasi Default (Surabaya)"

        val location = withTimeoutOrNull(5000L) {
            suspendCancellableCoroutine<Location?> { continuation ->
                fusedLocationClient.lastLocation.addOnSuccessListener { loc -> continuation.resume(loc) }
                    .addOnFailureListener { continuation.resume(null) }
            }
        }

        if (location != null) {
            lat = location.latitude
            lng = location.longitude
            namaLokasi = withContext(Dispatchers.IO) {
                try {
                    val geocoder = Geocoder(context, Locale.getDefault())
                    val addresses = geocoder.getFromLocation(lat, lng, 1)
                    if (!addresses.isNullOrEmpty()) {
                        val subAdmin = addresses[0].subAdminArea
                        val admin = addresses[0].adminArea
                        if (subAdmin != null) subAdmin else if (admin != null) admin else "Lokasi Anda"
                    } else "Lokasi Anda"
                } catch (e: Exception) { "Lokasi Anda" }
            }
            prefs.edit().apply {
                putString("saved_lat", lat.toString())
                putString("saved_lng", lng.toString())
                putString("saved_nama_lokasi", namaLokasi)
                apply()
            }
        }

        jadwalkanAlarm7Hari(lat, lng)

        val coordinates = Coordinates(lat, lng)
        val date = Date()
        val dateComponents = DateComponents.from(date)
        val params = CalculationMethod.SINGAPORE.parameters
        val prayerTimes = PrayerTimes(coordinates, dateComponents, params)

        val format = SimpleDateFormat("HH:mm", Locale.getDefault()).apply { timeZone = TimeZone.getDefault() }
        prefs.edit().putString("waktu_maghrib", format.format(prayerTimes.maghrib)).apply()

        val listJadwal = listOf(
            ModelJadwalSalat("Subuh", format.format(prayerTimes.fajr)),
            ModelJadwalSalat("Terbit", format.format(prayerTimes.sunrise)),
            ModelJadwalSalat("Dzuhur", format.format(prayerTimes.dhuhr)),
            ModelJadwalSalat("Ashar", format.format(prayerTimes.asr)),
            ModelJadwalSalat("Maghrib", format.format(prayerTimes.maghrib)),
            ModelJadwalSalat("Isya", format.format(prayerTimes.isha))
        )

        return HasilJadwalSalat(namaLokasi, listJadwal)
    }

    fun jadwalkanAlarm7Hari(lat: Double, lng: Double) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val coordinates = Coordinates(lat, lng)
        val params = CalculationMethod.SINGAPORE.parameters
        val hariIni = Calendar.getInstance()
        val prefs = context.getSharedPreferences("AppSettings", Context.MODE_PRIVATE)

        for (dayOffset in 0..6) {
            val tanggal = (hariIni.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, dayOffset) }
            val dateComponents = DateComponents.from(tanggal.time)
            val prayerTimes = PrayerTimes(coordinates, dateComponents, params)

            val waktuWajibMap = mapOf(
                "Subuh" to prayerTimes.fajr.time,
                "Dzuhur" to prayerTimes.dhuhr.time,
                "Ashar" to prayerTimes.asr.time,
                "Maghrib" to prayerTimes.maghrib.time,
                "Isya" to prayerTimes.isha.time
            )
            
            // 1. Jadwalkan Waktu Wajib & Pengingat Sebelumnya
            for ((nama, waktuMs) in waktuWajibMap) {
                if (prefs.getBoolean("aktif_$nama", true)) {
                    setAlarm(alarmManager, waktuMs, nama, (nama.hashCode() * 100) + dayOffset, "ADZAN")
                    
                    val menitPengingat = prefs.getInt("pengingat_$nama", 0)
                    if (menitPengingat > 0) {
                        val waktuPengingat = waktuMs - (menitPengingat * 60 * 1000L)
                        setAlarm(alarmManager, waktuPengingat, nama, (nama.hashCode() * 100) + dayOffset + 50, "PENGINGAT")
                    }
                }
            }

            // 2. Jadwalkan Waktu Sunnah / Terbit (Tanpa Pengingat Sebelum)
            // Waktunya menurut ketentuan hadis/ulama, lihat
            // LogikaSalatSunnah: dhuha 20 menit sesudah syuruq,
            // tahajud awal sepertiga malam terakhir (malam dari
            // Maghrib ke Subuh), witir sesudah tahajud sebagai
            // penutup, istikharah tengah malam.
            val subuhBesokMs = prayerTimes.fajr.time + 24 * 60 * 60 * 1000L
            val waktuSunnahMap = mapOf(
                "Terbit" to prayerTimes.sunrise.time,
                "Imsak" to prayerTimes.fajr.time - (10 * 60 * 1000L),
                "Dhuha" to LogikaSalatSunnah.waktuDhuha(prayerTimes.sunrise.time),
                "Tahajud" to LogikaSalatSunnah.waktuTahajud(prayerTimes.maghrib.time, subuhBesokMs),
                "Istikharah" to LogikaSalatSunnah.waktuIstikharah(prayerTimes.maghrib.time, subuhBesokMs),
                "Witir" to LogikaSalatSunnah.waktuWitir(prayerTimes.maghrib.time, subuhBesokMs)
            )
            for ((nama, waktuMs) in waktuSunnahMap) {
                // Hanya sholat sunnah yang diaktifkan pengguna;
                // nama menu "Salat Dhuha" dan nama kunci "Dhuha"
                // disamakan di PilihanIbadah.
                if (PilihanIbadah.aktifSalatSunnah(context, nama)) {
                    setAlarm(alarmManager, waktuMs, nama, (nama.hashCode() * 100) + dayOffset, "SUNNAH")
                }
            }

            // 2b. Salat Id hanya pada pagi hari rayanya menurut
            // pilihan NU atau Muhammadiyah pengguna, 20 menit
            // sesudah syuruq sampai menjelang Dzuhur.
            val hijriahHariIni = tanggalHijriahMenurutPilihan(tanggal)
            val namaSalatId = when {
                hijriahHariIni?.bulanIndex == 9 && hijriahHariIni.hari == 1 -> "Salat Idul Fitri"
                hijriahHariIni?.bulanIndex == 11 && hijriahHariIni.hari == 10 -> "Salat Idul Adha"
                else -> null
            }
            if (namaSalatId != null && PilihanIbadah.aktifSalatSunnah(context, namaSalatId)) {
                setAlarm(
                    alarmManager,
                    LogikaSalatSunnah.waktuSalatId(prayerTimes.sunrise.time),
                    namaSalatId, 6000 + dayOffset, "SUNNAH"
                )
            }

            // 3. Jadwalkan Notifikasi Hijriah (20 Menit setelah Maghrib)
            // Selalu dijadwalkan tiap hari: notifikasi ini memberi
            // tahu tanggal Hijriah sudah berubah. Keterangan puasa
            // di dalamnya hanya untuk puasa yang dinyalakan dan
            // dihitung ulang saat berbunyi di AlarmReceiver, jadi
            // mematikan puasa benar-benar menghilangkan keterangan
            // puasanya tanpa menghilangkan pemberitahuan tanggal.
            // Kode permintaan yang sama menimpa alarm lama.
            if (dayOffset < 7) {
                val waktuNotifHijriah = prayerTimes.maghrib.time + (20 * 60 * 1000L)
                setAlarm(alarmManager, waktuNotifHijriah, "Tanggal Hijriah", 5000 + dayOffset, "HIJRI_NOTIF")
            }
        }
    }

    private fun setAlarm(alarmManager: AlarmManager, timeMs: Long, nama: String, requestCode: Int, tipe: String) {
        if (timeMs > System.currentTimeMillis()) {
            val intent = Intent(context, AlarmReceiver::class.java).apply {
                putExtra("NAMA_SALAT", nama)
                putExtra("TIPE", tipe)
            }
            val pendingIntent = PendingIntent.getBroadcast(
                context, requestCode, intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                    val alarmInfo = AlarmManager.AlarmClockInfo(timeMs, pendingIntent)
                    alarmManager.setAlarmClock(alarmInfo, pendingIntent)
                } else {
                    alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, timeMs, pendingIntent)
                }
            } catch (e: SecurityException) {
                try {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, timeMs, pendingIntent)
                    } else {
                        alarmManager.set(AlarmManager.RTC_WAKEUP, timeMs, pendingIntent)
                    }
                } catch (e2: Exception) {}
            }
        }
    }

    /**
     * Tanggal Hijriah menurut pilihan pengguna: Muhammadiyah
     * disesuaikan KHGT, NU disesuaikan rukyat/sidang isbat
     * pemerintah, dari tabel ketetapan LogikaPuasa. Di luar
     * jangkauan tabel memakai Umm al-Qura sebagai perkiraan.
     */
    private fun tanggalHijriahMenurutPilihan(cal: Calendar): LogikaPuasa.TanggalHijriah? {
        val prefs = context.getSharedPreferences("AppSettings", Context.MODE_PRIVATE)
        val ormas = prefs.getString("ramadan_mazhab", "NU") ?: "NU"
        val hariEpoch = LogikaPuasa.hariEpoch(
            cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1, cal.get(Calendar.DAY_OF_MONTH)
        )
        LogikaPuasa.tanggalHijriah(ormas, hariEpoch)?.let { return it }
        val icuCal = android.icu.util.Calendar.getInstance(
            android.icu.util.TimeZone.getDefault(),
            android.icu.util.ULocale.forLanguageTag("id-ID-u-ca-islamic-umalqura")
        )
        icuCal.timeInMillis = cal.timeInMillis
        return LogikaPuasa.TanggalHijriah(
            icuCal.get(android.icu.util.Calendar.YEAR),
            icuCal.get(android.icu.util.Calendar.MONTH),
            icuCal.get(android.icu.util.Calendar.DAY_OF_MONTH)
        )
    }

    private fun cekPuasaSunnahBesok(cal: Calendar): String {
        val hijriah = tanggalHijriahMenurutPilihan(cal) ?: return ""
        // Satu sumber logika puasa yang sama untuk semua jalur:
        // hanya puasa yang diaktifkan pengguna, jumlah hari
        // mengikuti pilihan (Rajab 3/10, Dzulhijjah 8/9 mulai
        // tanggal 1), Senin Kamis berlaku untuk semua, dan
        // keterangan bersamaan ditulis rapi sekali.
        return LogikaPuasa.keteranganPuasa(
            LogikaPuasa.daftarPuasaBesok(
                hijriah.bulanIndex, hijriah.hari, cal.get(Calendar.DAY_OF_WEEK),
                PilihanIbadah.pilihanPuasa(context)
            )
        )
    }

}