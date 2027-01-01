package com.lutfi.nusantaraai

import android.content.Context
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

object KalenderHelper {

    /**
     * Tanggal Beranda. Aturan Bos sejak awal: tanggal Hijriah
     * dan tanggal Jawa berubah sesudah azan Maghrib, bukan
     * tengah malam; yang berubah tengah malam hanya tanggal
     * Masehi. Hitungannya satu sumber yang sama dengan
     * notifikasi "Telah masuk tanggal Hijriah ..."
     * (LogikaPuasa.tanggalBeranda, tabel ketetapan menurut
     * pilihan NU/Muhammadiyah), jadi tanggal di Beranda
     * sesudah Maghrib sama persis dengan tanggal notifikasi.
     */
    fun getTanggalLengkap(context: Context): String {
        val prefs = context.getSharedPreferences("AppSettings", Context.MODE_PRIVATE)

        val maghribStr = prefs.getString("waktu_maghrib", "18:00") ?: "18:00"
        val parts = maghribStr.split(":")
        val jamMaghrib = parts[0].toIntOrNull() ?: 18
        val menitMaghrib = parts.getOrNull(1)?.toIntOrNull() ?: 0

        val now = Calendar.getInstance()
        val currentHour = now.get(Calendar.HOUR_OF_DAY)
        val currentMinute = now.get(Calendar.MINUTE)

        val sudahMaghrib = (currentHour > jamMaghrib) || (currentHour == jamMaghrib && currentMinute >= menitMaghrib)

        val formatHari = SimpleDateFormat("EEEE", Locale("id", "ID"))
        val namaHari = formatHari.format(now.time)

        // Masehi tetap tanggal hari ini, berubah tengah malam.
        val masehiTgl = now.get(Calendar.DAY_OF_MONTH)
        val masehiBulan = SimpleDateFormat("MMMM", Locale("id", "ID")).format(now.time)
        val masehiTahun = now.get(Calendar.YEAR)

        val ormas = prefs.getString("ramadan_mazhab", "NU") ?: "NU"
        val hariEpochHariIni = LogikaPuasa.hariEpoch(
            now.get(Calendar.YEAR),
            now.get(Calendar.MONTH) + 1,
            now.get(Calendar.DAY_OF_MONTH)
        )
        // Cadangan Umm al-Qura hanya di luar jangkauan tabel,
        // dihitung pada tanggal efektif yang sama dengan
        // notifikasi: sesudah Maghrib tanggal baru.
        val cadangan = if (LogikaPuasa.tanggalHijriah(
                ormas, hariEpochHariIni + if (sudahMaghrib) 1 else 0
            ) == null
        ) {
            val efektif = now.clone() as Calendar
            if (sudahMaghrib) efektif.add(Calendar.DAY_OF_MONTH, 1)
            konversiKeHijriah(efektif.timeInMillis)
        } else {
            null
        }
        val tanggal = LogikaPuasa.tanggalBeranda(
            ormas, hariEpochHariIni, sudahMaghrib, cadangan
        ) ?: return "$namaHari, $masehiTgl $masehiBulan $masehiTahun"

        val pilihan = prefs.getString("kalender_beranda", "opsi1") ?: "opsi1"

        return when (pilihan) {
            "opsi2" -> "$namaHari, ${tanggal.teksHijriah} | $masehiTgl $masehiBulan $masehiTahun"
            "opsi3" -> "$namaHari, $masehiTgl $masehiBulan $masehiTahun"
            "opsi4" -> "${tanggal.pasaran}, ${tanggal.teksJawa}"
            "opsi5" -> "$namaHari, ${tanggal.teksHijriah}"
            else -> "${tanggal.pasaran}, ${tanggal.teksHijriah} | ${tanggal.teksJawa}"
        }
    }

    private fun konversiKeHijriah(waktuMs: Long): LogikaPuasa.TanggalHijriah {
        // Perkiraan Umm al-Qura, hanya cadangan di luar
        // jangkauan tabel ketetapan NU/Muhammadiyah.
        val icuCal = android.icu.util.Calendar.getInstance(
            android.icu.util.TimeZone.getDefault(),
            android.icu.util.ULocale.forLanguageTag("id-ID-u-ca-islamic-umalqura")
        )
        icuCal.setTimeInMillis(waktuMs)

        return LogikaPuasa.TanggalHijriah(
            icuCal.get(android.icu.util.Calendar.YEAR),
            icuCal.get(android.icu.util.Calendar.MONTH),
            icuCal.get(android.icu.util.Calendar.DAY_OF_MONTH)
        )
    }
}
