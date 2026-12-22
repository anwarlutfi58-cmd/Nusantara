package com.lutfi.nusantaraai

import android.icu.util.Calendar as IcuCalendar
import android.icu.util.ULocale
import android.icu.util.TimeZone
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/**
 * Tanggal puasa menurut pilihan pengguna, tanpa isi manual:
 * Muhammadiyah disesuaikan hisab Kalender Hijriah Global
 * Tunggal (KHGT), NU disesuaikan rukyat dan sidang isbat
 * pemerintah. Tanggal ketetapan/kalender terbit ada di tabel
 * LogikaPuasa beserta sumbernya; di luar jangkauan tabel
 * memakai Umm al-Qura sebagai perkiraan, tidak mengarang
 * tanggal ketetapan. Sebelumnya Muhammadiyah dipetakan ke
 * kalender hitungan islamic-civil dan NU ke Umm al-Qura Arab
 * Saudi, dua-duanya bukan ketetapan ormasnya.
 */
object DataKalenderIslam {

    data class InfoPuasa(
        val namaHijriah: String,
        val tanggalMasehi: String,
        val tanggalMulai: Long,
        val tahunHijriah: Int = 0,
        val durasiHari: Int = 30
    )

    private fun hariEpochHariIni(): Long {
        val cal = Calendar.getInstance()
        return LogikaPuasa.hariEpoch(
            cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1, cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    private fun millisDariEpoch(hariEpoch: Long): Long {
        // Tanggal Masehi dari hari epoch, jam 03.00 waktu setempat.
        val utc = Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC"))
        utc.timeInMillis = hariEpoch * 24 * 60 * 60 * 1000L
        val cal = Calendar.getInstance()
        cal.clear()
        cal.set(
            utc.get(Calendar.YEAR), utc.get(Calendar.MONTH),
            utc.get(Calendar.DAY_OF_MONTH), 3, 0, 0
        )
        return cal.timeInMillis
    }

    private fun formatMasehi(millis: Long): String =
        SimpleDateFormat("d MMMM yyyy", Locale("id", "ID")).format(millis)

    // Mendapatkan tanggal 1 Ramadan (Masehi) menurut pilihan ormas
    fun getRamadanStartDate(mazhab: String): InfoPuasa {
        val ramadan = LogikaPuasa.ramadanTerdekat(mazhab, hariEpochHariIni())
        if (ramadan != null) {
            val mulai = millisDariEpoch(ramadan.mulaiEpoch)
            return InfoPuasa(
                namaHijriah = "1 Ramadan ${ramadan.tahunHijriah} H",
                tanggalMasehi = formatMasehi(mulai),
                tanggalMulai = mulai,
                tahunHijriah = ramadan.tahunHijriah,
                durasiHari = ramadan.durasiHari
            )
        }
        // Di luar tabel ketetapan: perkiraan Umm al-Qura.
        val icuCal = IcuCalendar.getInstance(
            TimeZone.getDefault(),
            ULocale.forLanguageTag("id-ID-u-ca-islamic-umalqura")
        )
        var targetYear = icuCal.get(IcuCalendar.YEAR)
        if (icuCal.get(IcuCalendar.MONTH) > 8) targetYear += 1
        icuCal.set(IcuCalendar.YEAR, targetYear)
        icuCal.set(IcuCalendar.MONTH, 8) // 8 = Ramadan
        icuCal.set(IcuCalendar.DAY_OF_MONTH, 1)
        icuCal.set(IcuCalendar.HOUR_OF_DAY, 3)
        icuCal.set(IcuCalendar.MINUTE, 0)
        return InfoPuasa(
            namaHijriah = "1 Ramadan $targetYear H",
            tanggalMasehi = formatMasehi(icuCal.timeInMillis),
            tanggalMulai = icuCal.timeInMillis,
            tahunHijriah = targetYear,
            durasiHari = 30
        )
    }

    // Mendapatkan info untuk puasa lainnya menurut pilihan ormas.
    // Masa tiap puasa sesuai ketetapan: Rajab 1-10, Sya'ban 1-15,
    // Syawal 2-7, Dzulhijjah Tarwiyah/Arafah 8-9, Muharram
    // Tasu'a/Asyura 9-10. Bila masa tahun ini sudah lewat,
    // yang ditampilkan masa berikutnya, bukan tanggal lampau.
    fun getInfoPuasa(namaPuasa: String, mazhab: String): InfoPuasa? {
        val (bulanIndex, hariMulai, akhirMasa, label) = when {
            namaPuasa.contains("Rajab", true) -> Quad(6, 1, 10, "1 Rajab")
            namaPuasa.contains("Sya'ban", true) -> Quad(7, 1, 15, "1 Sya'ban")
            namaPuasa.contains("Syawal", true) -> Quad(9, 2, 7, "2 Syawal")
            namaPuasa.contains("Dzulhijjah", true) -> Quad(11, 8, 9, "8 Dzulhijjah")
            namaPuasa.contains("Muharram", true) -> Quad(0, 9, 10, "9 Muharram")
            else -> return null
        }

        val awal = LogikaPuasa.awalPuasaBerikutnya(
            mazhab, bulanIndex, akhirMasa, hariEpochHariIni()
        )
        if (awal != null) {
            val mulai = millisDariEpoch(awal.hariEpoch + (hariMulai - 1))
            return InfoPuasa(
                namaHijriah = "$label ${awal.tahunHijriah} H",
                tanggalMasehi = formatMasehi(mulai),
                tanggalMulai = mulai,
                tahunHijriah = awal.tahunHijriah
            )
        }

        // Di luar tabel ketetapan: perkiraan Umm al-Qura, tetap
        // bergeser ke tahun berikutnya bila masanya sudah lewat.
        val icuCal = IcuCalendar.getInstance(
            TimeZone.getDefault(),
            ULocale.forLanguageTag("id-ID-u-ca-islamic-umalqura")
        )
        val bulanSekarang = icuCal.get(IcuCalendar.MONTH)
        val hariSekarang = icuCal.get(IcuCalendar.DAY_OF_MONTH)
        var targetYear = icuCal.get(IcuCalendar.YEAR)
        if (bulanSekarang > bulanIndex ||
            (bulanSekarang == bulanIndex && hariSekarang > akhirMasa)
        ) targetYear += 1
        icuCal.set(IcuCalendar.YEAR, targetYear)
        icuCal.set(IcuCalendar.MONTH, bulanIndex)
        icuCal.set(IcuCalendar.DAY_OF_MONTH, hariMulai)
        icuCal.set(IcuCalendar.HOUR_OF_DAY, 3)
        icuCal.set(IcuCalendar.MINUTE, 0)
        return InfoPuasa(
            namaHijriah = "$label $targetYear H",
            tanggalMasehi = formatMasehi(icuCal.timeInMillis),
            tanggalMulai = icuCal.timeInMillis,
            tahunHijriah = targetYear
        )
    }

    private data class Quad(val a: Int, val b: Int, val c: Int, val d: String)

    // Mendapatkan tanggal sesudah mulai (untuk akhir puasa)
    fun getEndDate(startDate: Long, durasiHari: Int): Long {
        val cal = Calendar.getInstance()
        cal.timeInMillis = startDate
        cal.add(Calendar.DAY_OF_MONTH, durasiHari)
        return cal.timeInMillis
    }
}
