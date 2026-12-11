package com.lutfi.nusantaraai

import android.content.Context
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

object KalenderHelper {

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

        val hijriahCal = now.clone() as Calendar
        if (sudahMaghrib) {
            hijriahCal.add(Calendar.DAY_OF_MONTH, 1)
        }

        val masehiTgl = now.get(Calendar.DAY_OF_MONTH)
        val masehiBulan = SimpleDateFormat("MMMM", Locale("id", "ID")).format(now.time)
        val masehiTahun = now.get(Calendar.YEAR)

        val hijri = konversiKeHijriah(hijriahCal.timeInMillis)
        val jawa = konversiKeJawa(hijriahCal.timeInMillis, hijri["tahun"]!!.toInt())

        val pilihan = prefs.getString("kalender_beranda", "opsi1") ?: "opsi1"

        return when (pilihan) {
            "opsi2" -> "$namaHari, ${hijri["tanggal"]} ${hijri["bulan"]} ${hijri["tahun"]} H | $masehiTgl $masehiBulan $masehiTahun"
            "opsi3" -> "$namaHari, $masehiTgl $masehiBulan $masehiTahun"
            "opsi4" -> "${jawa["pasaran"]}, $masehiTgl ${jawa["bulan"]} ${jawa["tahun"]} ${jawa["windu"]}"
            "opsi5" -> "$namaHari, ${hijri["tanggal"]} ${hijri["bulan"]} ${hijri["tahun"]} H"
            else -> "${jawa["pasaran"]}, ${hijri["tanggal"]} ${hijri["bulan"]} ${hijri["tahun"]} H | $masehiTgl ${jawa["bulan"]} ${jawa["tahun"]} ${jawa["windu"]}"
        }
    }

    private fun konversiKeHijriah(waktuMs: Long): Map<String, String> {
        // MENGGUNAKAN MESIN ICU UMM AL-QURA (Sangat Akurat)
        val icuCal = android.icu.util.Calendar.getInstance(
            android.icu.util.TimeZone.getDefault(),
            android.icu.util.ULocale.forLanguageTag("id-ID-u-ca-islamic-umalqura")
        )
        icuCal.setTimeInMillis(waktuMs)
        
        val hHari = icuCal.get(android.icu.util.Calendar.DAY_OF_MONTH)
        val hBulanIndex = icuCal.get(android.icu.util.Calendar.MONTH)
        val hTahun = icuCal.get(android.icu.util.Calendar.YEAR)
        
        val namaBulan = arrayOf(
            "Muharram", "Safar", "Rabiul Awal", "Rabiul Akhir",
            "Jumadil Awal", "Jumadil Akhir", "Rajab", "Sya'ban",
            "Ramadhan", "Syawal", "Dzulqa'dah", "Dzulhijjah"
        )
        
        return mapOf(
            "tanggal" to hHari.toString(),
            "bulan" to namaBulan[hBulanIndex],
            "tahun" to hTahun.toString()
        )
    }

    private fun konversiKeJawa(waktuMs: Long, hijriahTahun: Int): Map<String, String> {
        val kal = Calendar.getInstance().apply { timeInMillis = waktuMs }
        val day = kal.get(Calendar.DAY_OF_MONTH)
        val month = kal.get(Calendar.MONTH) + 1
        val year = kal.get(Calendar.YEAR)

        val a = (14 - month) / 12
        val y = year + 4800 - a
        val m = month + 12 * a - 3
        val jd = day + (153 * m + 2) / 5 + 365 * y + y / 4 - y / 100 + y / 400 - 32045
        
        val pasaranIndex = jd % 5
        val hariPasaran = arrayOf("Legi", "Pahing", "Pon", "Wage", "Kliwon")[pasaranIndex]

        val tahunJawa = hijriahTahun + 512
        val winduIndex = (tahunJawa - 1) % 8
        val namaWindu = arrayOf("Alip", "Ehe", "Jimawal", "Je", "Dal", "Be", "Wawu", "Jimakir")[winduIndex]
        
        val namaBulanJawa = arrayOf("Sura", "Sapar", "Mulud", "Bakda Mulud", "Jumadil Awal", "Jumadil Akhir", "Rejeb", "Ruwah", "Pasa", "Sawal", "Sela", "Besar")[month - 1]

        return mapOf(
            "pasaran" to hariPasaran,
            "bulan" to namaBulanJawa,
            "tahun" to tahunJawa.toString(),
            "windu" to namaWindu
        )
    }
}