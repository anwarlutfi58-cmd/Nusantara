package com.lutfi.nusantaraai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Bukti perintah Lutfi 22 Des 2026: notifikasi puasa tiap puasa
 * hanya di masanya sesuai ketetapan (Rajab 1-10, tidak jalan
 * melewati 10 hari), Ramadan mengikuti pilihan Muhammadiyah
 * (KHGT) atau NU (rukyat/sidang isbat) tanpa isi manual, dan
 * jadwal salat sunnah sesuai jendela waktu hadis/ulama.
 * Hari Masehi: 2 Senin, 4 Rabu, 5 Kamis.
 */
class PuasaSalatSunnahTest {

    private fun puasa(bulan: Int, hari: Int, masehi: Int = 4) =
        LogikaPuasa.daftarPuasaBesok(bulan, hari, masehi)

    @Test fun rajabHanyaSatuSampaiSepuluh() {
        assertFalse("Puasa Rajab" in puasa(5, 29)) // sebelum Rajab
        assertTrue("Puasa Rajab" in puasa(6, 1))
        assertTrue("Puasa Rajab" in puasa(6, 3))
        assertTrue("Puasa Rajab" in puasa(6, 10)) // batas akhir
        assertFalse("Puasa Rajab" in puasa(6, 11)) // sesudah masa
        assertFalse("Puasa Rajab" in puasa(6, 13))
        assertFalse("Puasa Rajab" in puasa(6, 20))
        assertFalse("Puasa Rajab" in puasa(6, 29))
        // 13 Rajab yang masih sah hanya Ayyamul Bidh.
        assertEquals(listOf("Puasa Ayyamul Bidh"), puasa(6, 13))
    }

    @Test fun syabanHanyaSatuSampaiLimaBelas() {
        assertTrue("Puasa Sya'ban" in puasa(7, 1))
        assertTrue("Puasa Sya'ban" in puasa(7, 15))
        assertFalse("Puasa Sya'ban" in puasa(7, 16))
        assertFalse("Puasa Sya'ban" in puasa(7, 29))
    }

    @Test fun syawalEnamHariDuaSampaiTujuh() {
        assertEquals(emptyList<String>(), puasa(9, 1, 2)) // Idul Fitri haram puasa
        assertTrue("Puasa Syawal" in puasa(9, 2))
        assertTrue("Puasa Syawal" in puasa(9, 7))
        assertFalse("Puasa Syawal" in puasa(9, 8))
    }

    @Test fun muharramTasuaAsyuraSaja() {
        assertFalse("Puasa Tasu'a" in puasa(0, 8))
        assertEquals(listOf("Puasa Tasu'a"), puasa(0, 9))
        assertEquals(listOf("Puasa Asyura"), puasa(0, 10))
        assertEquals(emptyList<String>(), puasa(0, 11))
    }

    @Test fun dzulhijjahTarwiyahArafahDanHaramSesudahnya() {
        assertEquals(emptyList<String>(), puasa(11, 7))
        assertEquals(listOf("Puasa Tarwiyah"), puasa(11, 8))
        assertEquals(listOf("Puasa Arafah"), puasa(11, 9))
        // Idul Adha dan tasyrik haram puasa, termasuk Senin dan
        // Ayyamul Bidh 13 Dzulhijjah.
        assertEquals(emptyList<String>(), puasa(11, 10, 2))
        assertEquals(emptyList<String>(), puasa(11, 11, 5))
        assertEquals(emptyList<String>(), puasa(11, 13))
        assertEquals(listOf("Puasa Ayyamul Bidh"), puasa(11, 14))
        assertEquals(listOf("Puasa Ayyamul Bidh"), puasa(11, 15))
    }

    @Test fun ayyamulBidhTigaBelasSampaiLimaBelas() {
        assertFalse("Puasa Ayyamul Bidh" in puasa(1, 12))
        assertTrue("Puasa Ayyamul Bidh" in puasa(1, 13))
        assertTrue("Puasa Ayyamul Bidh" in puasa(1, 15))
        assertFalse("Puasa Ayyamul Bidh" in puasa(1, 16))
        // Di Ramadan puasanya wajib, bukan sunnah Ayyamul Bidh.
        assertEquals(emptyList<String>(), puasa(8, 13))
    }

    @Test fun seninKamisKecualiHaramDanRamadan() {
        assertEquals(listOf("Puasa Senin"), puasa(1, 5, 2))
        assertEquals(listOf("Puasa Kamis"), puasa(1, 5, 5))
        assertEquals(emptyList<String>(), puasa(1, 5, 4))
        assertEquals(emptyList<String>(), puasa(8, 10, 2)) // Ramadan wajib
        assertEquals(emptyList<String>(), puasa(9, 1, 5)) // Idul Fitri
    }

    @Test fun ramadanMengikutiPilihanOrmas() {
        // 1447 H berbeda: Muhammadiyah 18 Feb 2026 (KHGT),
        // NU/Pemerintah 19 Feb 2026 (sidang isbat).
        val sebelum = LogikaPuasa.hariEpoch(2026, 2, 1)
        val muh1447 = LogikaPuasa.ramadanTerdekat("Muhammadiyah", sebelum)!!
        val nu1447 = LogikaPuasa.ramadanTerdekat("NU", sebelum)!!
        assertEquals(LogikaPuasa.hariEpoch(2026, 2, 18), muh1447.mulaiEpoch)
        assertEquals(LogikaPuasa.hariEpoch(2026, 2, 19), nu1447.mulaiEpoch)
        assertEquals(30, muh1447.durasiHari) // 18 Feb ke 20 Mar
        assertEquals(30, nu1447.durasiHari) // 19 Feb ke 21 Mar

        // 1448 H awalnya sama 8 Feb 2027, Syawalnya berbeda:
        // Muhammadiyah 9 Mar (29 hari), NU kalender Kemenag
        // 10 Mar (30 hari). Lama tidak dikunci menurut ormas.
        val des2026 = LogikaPuasa.hariEpoch(2026, 12, 22)
        val muh1448 = LogikaPuasa.ramadanTerdekat("Muhammadiyah", des2026)!!
        val nu1448 = LogikaPuasa.ramadanTerdekat("NU", des2026)!!
        assertEquals(1448, muh1448.tahunHijriah)
        assertEquals(LogikaPuasa.hariEpoch(2027, 2, 8), muh1448.mulaiEpoch)
        assertEquals(LogikaPuasa.hariEpoch(2027, 2, 8), nu1448.mulaiEpoch)
        assertEquals(29, muh1448.durasiHari)
        assertEquals(30, nu1448.durasiHari)
    }

    @Test fun tanggalHijriahMengikutiPilihanOrmas() {
        // 9 Mar 2027: Muhammadiyah sudah 1 Syawal, NU masih
        // 30 Ramadan. 10 Mar 2027 NU 1 Syawal.
        val sembilanMaret = LogikaPuasa.hariEpoch(2027, 3, 9)
        assertEquals(
            LogikaPuasa.TanggalHijriah(1448, 9, 1),
            LogikaPuasa.tanggalHijriah("Muhammadiyah", sembilanMaret)
        )
        assertEquals(
            LogikaPuasa.TanggalHijriah(1448, 8, 30),
            LogikaPuasa.tanggalHijriah("NU", sembilanMaret)
        )
        assertEquals(
            LogikaPuasa.TanggalHijriah(1448, 9, 1),
            LogikaPuasa.tanggalHijriah("NU", LogikaPuasa.hariEpoch(2027, 3, 10))
        )
        // 15 Mei 2027: Muhammadiyah 9 Dzulhijjah (Arafah),
        // NU 8 Dzulhijjah (Tarwiyah).
        val limaBelasMei = LogikaPuasa.hariEpoch(2027, 5, 15)
        assertEquals(9, LogikaPuasa.tanggalHijriah("Muhammadiyah", limaBelasMei)?.hari)
        assertEquals(8, LogikaPuasa.tanggalHijriah("NU", limaBelasMei)?.hari)
        // Rajab 1448 H: 1 Rajab 10 Des 2026 kedua pilihan,
        // 19 Des 10 Rajab masih masa, 20 Des 11 Rajab berhenti,
        // 22 Des 13 Rajab tinggal Ayyamul Bidh.
        assertEquals(1, LogikaPuasa.tanggalHijriah("NU", LogikaPuasa.hariEpoch(2026, 12, 10))?.hari)
        assertEquals(10, LogikaPuasa.tanggalHijriah("NU", LogikaPuasa.hariEpoch(2026, 12, 19))?.hari)
        assertEquals(11, LogikaPuasa.tanggalHijriah("NU", LogikaPuasa.hariEpoch(2026, 12, 20))?.hari)
        val duaDuaDes = LogikaPuasa.tanggalHijriah("NU", LogikaPuasa.hariEpoch(2026, 12, 22))!!
        assertEquals(13, duaDuaDes.hari)
        assertFalse(
            "Puasa Rajab" in LogikaPuasa.daftarPuasaBesok(duaDuaDes.bulanIndex, duaDuaDes.hari, 3)
        )
    }

    @Test fun jendelaWaktuSalatSunnah() {
        val menit = 60 * 1000L
        val syuruq = 6 * 60 * menit
        val dzuhur = 12 * 60 * menit
        // Dhuha: sebelum matahari naik belum waktunya, 20 menit
        // sesudah syuruq di dalam waktu, sesudah Dzuhur lewat.
        assertFalse(LogikaSalatSunnah.dalamWaktuDhuha(syuruq, dzuhur, syuruq + 5 * menit))
        assertTrue(LogikaSalatSunnah.dalamWaktuDhuha(syuruq, dzuhur, LogikaSalatSunnah.waktuDhuha(syuruq)))
        assertFalse(LogikaSalatSunnah.dalamWaktuDhuha(syuruq, dzuhur, dzuhur + menit))

        // Malam Maghrib 18.00 ke Subuh 04.30: sepertiga terakhir
        // mulai 01.00. Tahajud di situ, witir sesudahnya sebagai
        // penutup, dua-duanya sesudah Isya 19.00 sebelum Subuh.
        val maghrib = 18 * 60 * menit
        val isya = 19 * 60 * menit
        val subuhBesok = 28 * 60 * menit + 30 * menit
        val tahajud = LogikaSalatSunnah.waktuTahajud(maghrib, subuhBesok)
        val witir = LogikaSalatSunnah.waktuWitir(maghrib, subuhBesok)
        assertEquals(25 * 60 * menit, tahajud) // 01.00
        assertTrue(witir > tahajud)
        assertTrue(LogikaSalatSunnah.dalamWaktuTahajud(isya, subuhBesok, tahajud))
        assertTrue(LogikaSalatSunnah.dalamWaktuWitir(isya, subuhBesok, witir))
        assertFalse(LogikaSalatSunnah.dalamWaktuWitir(isya, subuhBesok, isya - menit))
        assertFalse(LogikaSalatSunnah.dalamWaktuTahajud(isya, subuhBesok, subuhBesok + menit))
        // Istikharah tengah malam, di dalam waktu yang boleh.
        val istikharah = LogikaSalatSunnah.waktuIstikharah(maghrib, subuhBesok)
        assertTrue(istikharah > isya && istikharah < subuhBesok)

        // Salat Id: pagi hari raya sesudah matahari naik,
        // sebelum Dzuhur; sebelum naik belum waktunya.
        assertFalse(LogikaSalatSunnah.dalamWaktuSalatId(syuruq, dzuhur, syuruq + 5 * menit))
        assertTrue(LogikaSalatSunnah.dalamWaktuSalatId(syuruq, dzuhur, LogikaSalatSunnah.waktuSalatId(syuruq)))
        assertFalse(LogikaSalatSunnah.dalamWaktuSalatId(syuruq, dzuhur, dzuhur))
    }
}
