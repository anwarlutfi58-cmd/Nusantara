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
            val waktuSunnahMap = mapOf(
                "Terbit" to prayerTimes.sunrise.time,
                "Imsak" to prayerTimes.fajr.time - (10 * 60 * 1000L),
                "Dhuha" to prayerTimes.sunrise.time + (20 * 60 * 1000L),
                "Tahajud" to hitungWaktuMalam(prayerTimes.isha.time, prayerTimes.fajr.time, 2.0/3.0),
                "Istikharah" to hitungWaktuMalam(prayerTimes.isha.time, prayerTimes.fajr.time, 1.0/2.0),
                "Witir" to hitungWaktuMalam(prayerTimes.isha.time, prayerTimes.fajr.time, 2.0/3.0)
            )
            for ((nama, waktuMs) in waktuSunnahMap) {
                if (prefs.getBoolean("aktif_$nama", false)) {
                    setAlarm(alarmManager, waktuMs, nama, (nama.hashCode() * 100) + dayOffset, "SUNNAH")
                }
            }

            // 3. Jadwalkan Notifikasi Hijriah (20 Menit setelah Maghrib)
            val besokCal = (tanggal.clone() as Calendar).apply { add(Calendar.DAY_OF_MONTH, 1) }
            val infoPuasaBesok = cekPuasaSunnahBesok(besokCal)
            
            if (infoPuasaBesok.isNotEmpty() && dayOffset < 7) {
                val waktuNotifHijriah = prayerTimes.maghrib.time + (20 * 60 * 1000L)
                setAlarm(alarmManager, waktuNotifHijriah, infoPuasaBesok, 5000 + dayOffset, "HIJRI_NOTIF")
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

    private fun cekPuasaSunnahBesok(cal: Calendar): String {
        val icuCal = android.icu.util.Calendar.getInstance(
            android.icu.util.TimeZone.getDefault(),
            android.icu.util.ULocale.forLanguageTag("id-ID-u-ca-islamic-umalqura")
        )
        icuCal.timeInMillis = cal.timeInMillis

        val hHari = icuCal.get(android.icu.util.Calendar.DAY_OF_MONTH)
        val hBulanIndex = icuCal.get(android.icu.util.Calendar.MONTH)
        val masehiHari = cal.get(Calendar.DAY_OF_WEEK)

        val listPuasa = mutableListOf<String>()

        if (masehiHari == Calendar.MONDAY) listPuasa.add("Puasa Senin")
        if (masehiHari == Calendar.THURSDAY) listPuasa.add("Puasa Kamis")
        if (hHari == 13 || hHari == 14 || hHari == 15) listPuasa.add("Puasa Ayyamul Bidh")

        when (hBulanIndex) {
            0 -> if (hHari == 9) listPuasa.add("Puasa Tasu'a") else if (hHari == 10) listPuasa.add("Puasa Asyura")
            6 -> listPuasa.add("Puasa Rajab")
            7 -> listPuasa.add("Puasa Sya'ban")
            9 -> if (hHari in 2..7) listPuasa.add("Puasa Syawal")
            11 -> if (hHari == 8) listPuasa.add("Puasa Tarwiyah") else if (hHari == 9) listPuasa.add("Puasa Arafah")
        }

        return listPuasa.joinToString(", ")
    }

    private fun hitungWaktuMalam(isyaMs: Long, subuhMs: Long, pembagi: Double): Long {
        var subuh = subuhMs
        if (subuh < isyaMs) subuh += 24 * 60 * 60 * 1000
        val durasiMalam = subuh - isyaMs
        return isyaMs + (durasiMalam * pembagi).toLong()
    }
}