package com.lutfi.nusantaraai

import android.icu.util.Calendar as IcuCalendar
import android.icu.util.ULocale
import android.icu.util.TimeZone
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

object DataKalenderIslam {

    data class InfoPuasa(
        val namaHijriah: String,
        val tanggalMasehi: String,
        val tanggalMulai: Long
    )

    // Mendapatkan ID kalender berdasarkan mazhab
    private fun getCalendarId(mazhab: String): String {
        return if (mazhab == "Muhammadiyah")
            "id-ID-u-ca-islamic-civil"
        else
            "id-ID-u-ca-islamic-umalqura"
    }

    // Mendapatkan tahun Hijriah saat ini
    private fun getCurrentHijriYear(mazhab: String): Int {
        val icuCal = IcuCalendar.getInstance(
            TimeZone.getDefault(),
            ULocale.forLanguageTag(getCalendarId(mazhab))
        )
        return icuCal.get(IcuCalendar.YEAR)
    }

    // Mendapatkan tanggal 1 Ramadan (Masehi)
    fun getRamadanStartDate(mazhab: String): InfoPuasa {
        val icuCal = IcuCalendar.getInstance(
            TimeZone.getDefault(),
            ULocale.forLanguageTag(getCalendarId(mazhab))
        )
        val currentHijriMonth = icuCal.get(IcuCalendar.MONTH)
        var targetYear = icuCal.get(IcuCalendar.YEAR)
        
        // Kalau sudah lewat Ramadan (bulan > 8), pakai tahun depan
        if (currentHijriMonth > 8) targetYear += 1
        
        icuCal.set(IcuCalendar.YEAR, targetYear)
        icuCal.set(IcuCalendar.MONTH, 8) // 8 = Ramadan
        icuCal.set(IcuCalendar.DAY_OF_MONTH, 1)
        icuCal.set(IcuCalendar.HOUR_OF_DAY, 3)
        icuCal.set(IcuCalendar.MINUTE, 0)
        
        val formatMasehi = SimpleDateFormat("d MMMM yyyy", Locale("id", "ID"))
        val tanggalMasehi = formatMasehi.format(icuCal.time)
        
        return InfoPuasa(
            namaHijriah = "1 Ramadan $targetYear H",
            tanggalMasehi = tanggalMasehi,
            tanggalMulai = icuCal.timeInMillis
        )
    }

    // Mendapatkan info untuk puasa lainnya
    fun getInfoPuasa(namaPuasa: String, mazhab: String): InfoPuasa? {
        val icuCal = IcuCalendar.getInstance(
            TimeZone.getDefault(),
            ULocale.forLanguageTag(getCalendarId(mazhab))
        )
        val currentHijriMonth = icuCal.get(IcuCalendar.MONTH)
        var targetYear = icuCal.get(IcuCalendar.YEAR)

        var targetMonth = -1
        var targetDay = 1
        var hijriahName = ""

        when {
            namaPuasa.contains("Rajab", true) -> {
                targetMonth = 6; targetDay = 1; hijriahName = "1 Rajab"
                if (currentHijriMonth > 6) targetYear += 1
            }
            namaPuasa.contains("Sya'ban", true) -> {
                targetMonth = 7; targetDay = 1; hijriahName = "1 Sya'ban"
                if (currentHijriMonth > 7) targetYear += 1
            }
            namaPuasa.contains("Syawal", true) -> {
                targetMonth = 9; targetDay = 2; hijriahName = "2 Syawal"
                if (currentHijriMonth > 9) targetYear += 1
            }
            namaPuasa.contains("Dzulhijjah", true) -> {
                targetMonth = 11; targetDay = 8; hijriahName = "8 Dzulhijjah"
                if (currentHijriMonth > 11) targetYear += 1
            }
            namaPuasa.contains("Muharram", true) -> {
                targetMonth = 0; targetDay = 9; hijriahName = "9 Muharram"
            }
            else -> return null
        }

        icuCal.set(IcuCalendar.YEAR, targetYear)
        icuCal.set(IcuCalendar.MONTH, targetMonth)
        icuCal.set(IcuCalendar.DAY_OF_MONTH, targetDay)
        icuCal.set(IcuCalendar.HOUR_OF_DAY, 3)
        icuCal.set(IcuCalendar.MINUTE, 0)

        val formatMasehi = SimpleDateFormat("d MMMM yyyy", Locale("id", "ID"))
        val tanggalMasehi = formatMasehi.format(icuCal.time)

        return InfoPuasa(
            namaHijriah = "$hijriahName $targetYear H",
            tanggalMasehi = tanggalMasehi,
            tanggalMulai = icuCal.timeInMillis
        )
    }

    // Mendapatkan tanggal 30 hari setelah mulai (untuk akhir puasa)
    fun getEndDate(startDate: Long, durasiHari: Int): Long {
        val cal = Calendar.getInstance()
        cal.timeInMillis = startDate
        cal.add(Calendar.DAY_OF_MONTH, durasiHari)
        return cal.timeInMillis
    }
}