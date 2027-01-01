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
        // Pilihan bawaan uji 9 hari mulai 1 Dzulhijjah.
        assertEquals(listOf("Puasa Dzulhijjah"), puasa(11, 1))
        assertEquals(listOf("Puasa Dzulhijjah"), puasa(11, 7))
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
        // Rajab 1448 H berbeda sehari: 1 Rajab Muhammadiyah
        // (KHGT) 10 Des 2026, NU (LF PBNU istikmal) 11 Des
        // 2026. Jadi 19 Des Muhammadiyah 10 Rajab masih masa
        // puasa Rajab, NU baru 9 Rajab; 20 Des Muhammadiyah
        // 11 Rajab berhenti, NU 10 Rajab hari terakhir;
        // 22 Des Muhammadiyah 13 Rajab tinggal Ayyamul Bidh,
        // NU 12 Rajab.
        assertEquals(1, LogikaPuasa.tanggalHijriah("Muhammadiyah", LogikaPuasa.hariEpoch(2026, 12, 10))?.hari)
        assertEquals(1, LogikaPuasa.tanggalHijriah("NU", LogikaPuasa.hariEpoch(2026, 12, 11))?.hari)
        assertEquals(10, LogikaPuasa.tanggalHijriah("Muhammadiyah", LogikaPuasa.hariEpoch(2026, 12, 19))?.hari)
        assertEquals(9, LogikaPuasa.tanggalHijriah("NU", LogikaPuasa.hariEpoch(2026, 12, 19))?.hari)
        assertEquals(11, LogikaPuasa.tanggalHijriah("Muhammadiyah", LogikaPuasa.hariEpoch(2026, 12, 20))?.hari)
        assertEquals(10, LogikaPuasa.tanggalHijriah("NU", LogikaPuasa.hariEpoch(2026, 12, 20))?.hari)
        // Hari ini contoh Bos 1 Jan 2027: Muhammadiyah
        // 23 Rajab, NU 22 Rajab.
        assertEquals(
            LogikaPuasa.TanggalHijriah(1448, 6, 23),
            LogikaPuasa.tanggalHijriah("Muhammadiyah", LogikaPuasa.hariEpoch(2027, 1, 1))
        )
        assertEquals(
            LogikaPuasa.TanggalHijriah(1448, 6, 22),
            LogikaPuasa.tanggalHijriah("NU", LogikaPuasa.hariEpoch(2027, 1, 1))
        )
        // Muharram 1448 H juga berbeda: Muhammadiyah/Kemenag
        // 1 Muharram 16 Jun 2026, LF PBNU 17 Jun 2026.
        assertEquals(1, LogikaPuasa.tanggalHijriah("Muhammadiyah", LogikaPuasa.hariEpoch(2026, 6, 16))?.hari)
        assertEquals(1, LogikaPuasa.tanggalHijriah("NU", LogikaPuasa.hariEpoch(2026, 6, 17))?.hari)
        assertEquals(10, LogikaPuasa.tanggalHijriah("Muhammadiyah", LogikaPuasa.hariEpoch(2026, 6, 25))?.hari)
        assertEquals(9, LogikaPuasa.tanggalHijriah("NU", LogikaPuasa.hariEpoch(2026, 6, 25))?.hari)
        val duaDuaDes = LogikaPuasa.tanggalHijriah("Muhammadiyah", LogikaPuasa.hariEpoch(2026, 12, 22))!!
        assertEquals(13, duaDuaDes.hari)
        assertFalse(
            "Puasa Rajab" in LogikaPuasa.daftarPuasaBesok(duaDuaDes.bulanIndex, duaDuaDes.hari, 3)
        )
    }

    @Test fun kasusBosLimaBelasRajabHariKamis() {
        // Kasus Bos 23 Des 2026: besok 15 Rajab 1448 H hari
        // Kamis. Keterangan lama bertumpuk "Puasa Kamis, Puasa
        // Ayyamul Bidh, Puasa Rajab" padahal Rajab sudah lewat
        // 10. Yang benar rapi dan tanpa Puasa Rajab, pada
        // pilihan Rajab 3 maupun 10.
        for (hariRajab in listOf(3, 10)) {
            val daftar = LogikaPuasa.daftarPuasaBesok(
                6, 15, 5, LogikaPuasa.PilihanPuasa(hariRajab = hariRajab)
            )
            assertFalse("Puasa Rajab" in daftar)
            assertEquals(
                "Puasa Kamis dan Ayyamul Bidh",
                LogikaPuasa.keteranganPuasa(daftar)
            )
        }
        // Tanggal Hijriahnya persis menurut Muhammadiyah:
        // 24 Des 2026 = 15 Rajab 1448; menurut NU hari yang
        // sama 14 Rajab (1 Rajab NU 11 Des).
        val besok = LogikaPuasa.tanggalHijriah(
            "Muhammadiyah", LogikaPuasa.hariEpoch(2026, 12, 24)
        )!!
        assertEquals(
            LogikaPuasa.TanggalHijriah(1448, 6, 14),
            LogikaPuasa.tanggalHijriah("NU", LogikaPuasa.hariEpoch(2026, 12, 24))
        )
        assertEquals(LogikaPuasa.TanggalHijriah(1448, 6, 15), besok)
    }

    @Test fun pilihanHariRajabTigaVsSepuluh() {
        val tiga = LogikaPuasa.PilihanPuasa(hariRajab = 3)
        val sepuluh = LogikaPuasa.PilihanPuasa(hariRajab = 10)
        assertTrue("Puasa Rajab" in LogikaPuasa.daftarPuasaBesok(6, 3, 4, tiga))
        assertFalse("Puasa Rajab" in LogikaPuasa.daftarPuasaBesok(6, 4, 4, tiga))
        assertTrue("Puasa Rajab" in LogikaPuasa.daftarPuasaBesok(6, 10, 4, sepuluh))
        assertFalse("Puasa Rajab" in LogikaPuasa.daftarPuasaBesok(6, 11, 4, sepuluh))
        assertFalse("Puasa Rajab" in LogikaPuasa.daftarPuasaBesok(6, 15, 4, tiga))
        assertFalse("Puasa Rajab" in LogikaPuasa.daftarPuasaBesok(6, 15, 4, sepuluh))
    }

    @Test fun pilihanHariDzulhijjahDuaVsSembilan() {
        // 2 hari: Tarwiyah 8 dan Arafah 9 saja. 9 hari: mulai
        // tanggal 1 sampai 9. Tanggal 10 haram puasa keduanya.
        val dua = LogikaPuasa.PilihanPuasa(hariDzulhijjah = 2)
        val sembilan = LogikaPuasa.PilihanPuasa(hariDzulhijjah = 9)
        assertEquals(emptyList<String>(), LogikaPuasa.daftarPuasaBesok(11, 1, 4, dua))
        assertEquals(emptyList<String>(), LogikaPuasa.daftarPuasaBesok(11, 7, 4, dua))
        assertEquals(listOf("Puasa Tarwiyah"), LogikaPuasa.daftarPuasaBesok(11, 8, 4, dua))
        assertEquals(listOf("Puasa Arafah"), LogikaPuasa.daftarPuasaBesok(11, 9, 4, dua))
        assertEquals(listOf("Puasa Dzulhijjah"), LogikaPuasa.daftarPuasaBesok(11, 1, 4, sembilan))
        assertEquals(listOf("Puasa Tarwiyah"), LogikaPuasa.daftarPuasaBesok(11, 8, 4, sembilan))
        assertEquals(listOf("Puasa Arafah"), LogikaPuasa.daftarPuasaBesok(11, 9, 4, sembilan))
        assertEquals(emptyList<String>(), LogikaPuasa.daftarPuasaBesok(11, 10, 4, dua))
        assertEquals(emptyList<String>(), LogikaPuasa.daftarPuasaBesok(11, 10, 4, sembilan))
    }

    @Test fun puasaNonaktifTidakDinotifikasikan() {
        val semuaNonaktif = LogikaPuasa.PilihanPuasa(
            aktifSeninKamis = false, aktifAyyamulBidh = false,
            aktifRajab = false, aktifSyaban = false, aktifSyawal = false,
            aktifDzulhijjah = false, aktifMuharram = false
        )
        assertEquals(emptyList<String>(), LogikaPuasa.daftarPuasaBesok(6, 15, 5, semuaNonaktif))
        assertEquals(emptyList<String>(), LogikaPuasa.daftarPuasaBesok(6, 1, 4, semuaNonaktif))
        assertEquals(emptyList<String>(), LogikaPuasa.daftarPuasaBesok(11, 9, 4, semuaNonaktif))
        // Rajab nonaktif tetapi Kamis dan Ayyamul Bidh aktif:
        // keterangan tanpa Rajab dan tidak bertumpuk.
        val tanpaRajab = LogikaPuasa.PilihanPuasa(aktifRajab = false)
        assertEquals(
            "Puasa Kamis dan Ayyamul Bidh",
            LogikaPuasa.keteranganPuasa(LogikaPuasa.daftarPuasaBesok(6, 15, 5, tanpaRajab))
        )
        // Keterangan rapi tidak dobel.
        assertEquals(
            "Puasa Kamis",
            LogikaPuasa.keteranganPuasa(listOf("Puasa Kamis", "Puasa Kamis"))
        )
    }

    @Test fun seninKamisBerlakuUntukSemua() {
        // Bawaan pilihan: Senin Kamis aktif untuk semua
        // pengguna tanpa harus mengaktifkan dulu.
        assertTrue(LogikaPuasa.PilihanPuasa().aktifSeninKamis)
        assertEquals(
            listOf("Puasa Kamis"),
            LogikaPuasa.daftarPuasaBesok(
                1, 5, 5,
                LogikaPuasa.PilihanPuasa(
                    aktifAyyamulBidh = false, aktifRajab = false,
                    aktifSyaban = false, aktifSyawal = false,
                    aktifDzulhijjah = false, aktifMuharram = false
                )
            )
        )
    }

    @Test fun salatSunnahNonaktifTidakDiingatkan() {
        // Bawaan nonaktif: tidak diingatkan.
        assertFalse(LogikaSalatSunnah.bolehDiingatkan("Salat Dhuha", emptyMap()))
        assertFalse(
            LogikaSalatSunnah.bolehDiingatkan(
                "Salat Tahajud", mapOf("Salat Tahajud" to false, "Tahajud" to false)
            )
        )
        // Nama menu dan nama kunci penjadwal sama-sama diakui.
        assertTrue(
            LogikaSalatSunnah.bolehDiingatkan("Salat Dhuha", mapOf("Salat Dhuha" to true))
        )
        assertTrue(
            LogikaSalatSunnah.bolehDiingatkan("Dhuha", mapOf("Salat Dhuha" to true))
        )
        assertEquals("Dhuha", LogikaSalatSunnah.namaKunci("Salat Dhuha"))
        assertEquals("Salat Idul Fitri", LogikaSalatSunnah.namaKunci("Salat Idul Fitri"))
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

    @Test
    fun notifHijriahTanggalSelaluTampilPuasaHanyaYangAktif() {
        // Aturan Bos 25 Des 2026: notifikasi Masuk Tanggal
        // Hijriah Baru memberi tahu tanggal berubah, keterangan
        // puasa hanya kalau dicentang/dinyalakan.
        // Semua puasa nonaktif, besok Kamis 15 Rajab: daftar
        // kosong, teks hanya menyebut tanggal, tanpa kata puasa.
        val semuaMati = LogikaPuasa.PilihanPuasa(
            aktifSeninKamis = false, aktifAyyamulBidh = false,
            aktifRajab = false
        )
        val daftarMati = LogikaPuasa.daftarPuasaBesok(6, 15, 5, semuaMati)
        assertTrue(daftarMati.isEmpty())
        val (pendekMati, panjangMati) =
            LogikaPuasa.teksNotifHijriah("15 Rajab 1448 H", daftarMati)
        assertEquals("Telah masuk tanggal Hijriah 15 Rajab 1448 H", pendekMati)
        assertTrue(panjangMati.contains("15 Rajab 1448 H"))
        assertFalse(panjangMati.contains("puasa", ignoreCase = true))

        // Alarm lama berbunyi sesudah puasa dimatikan: keterangan
        // dihitung ulang dari pilihan terbaru, jadi puasa yang
        // dimatikan tidak disebut walau alarmnya terjadwal saat
        // masih aktif. Rajab dimatikan, Senin Kamis aktif, besok
        // Kamis 5 Rajab: hanya Puasa Kamis, tanpa Puasa Rajab.
        val rajabMati = LogikaPuasa.PilihanPuasa(
            aktifSeninKamis = true, aktifRajab = false
        )
        val daftarSebagian = LogikaPuasa.daftarPuasaBesok(6, 5, 5, rajabMati)
        assertEquals(listOf("Puasa Kamis"), daftarSebagian)
        val (pendekSebagian, panjangSebagian) =
            LogikaPuasa.teksNotifHijriah("5 Rajab 1448 H", daftarSebagian)
        assertTrue(pendekSebagian.contains("Puasa Kamis"))
        assertFalse(panjangSebagian.contains("Rajab 1448 H.\n\nDisunnahkan puasa:\nPuasa Rajab"))
        assertFalse(LogikaPuasa.keteranganPuasa(daftarSebagian).contains("Puasa Rajab"))

        // Puasa dinyalakan: keterangan puasanya ada di notifikasi
        // tanggal. Kamis 15 Rajab, Senin Kamis dan Ayyamul Bidh
        // aktif, Rajab nonaktif: "Puasa Kamis dan Ayyamul Bidh".
        val aktif = LogikaPuasa.PilihanPuasa(
            aktifSeninKamis = true, aktifAyyamulBidh = true,
            aktifRajab = false
        )
        val daftarAktif = LogikaPuasa.daftarPuasaBesok(6, 15, 5, aktif)
        val (pendekAktif, panjangAktif) =
            LogikaPuasa.teksNotifHijriah("15 Rajab 1448 H", daftarAktif)
        assertEquals(
            "Telah masuk tanggal Hijriah 15 Rajab 1448 H — Puasa Kamis dan Ayyamul Bidh",
            pendekAktif
        )
        assertTrue(panjangAktif.contains("Disunnahkan puasa:"))
        assertFalse(pendekAktif.contains("Besok"))
        assertFalse(panjangAktif.contains("Besok"))
    }

    @Test
    fun berandaDanNotifSamaPersisSesudahMaghrib() {
        // Aturan Bos sejak awal (ditegaskan 1 Jan 2027):
        // tanggal Hijriah dan Jawa berubah sesudah azan
        // Maghrib, bukan tengah malam; Masehi saja yang
        // tengah malam. Contoh Bos: "Telah masuk tanggal
        // Hijriah 10 Rajab". Pilihan Muhammadiyah: 1 Rajab
        // 1448 H = 10 Des 2026, jadi 18 Des 2026 sebelum
        // Maghrib masih 9 Rajab, sesudah Maghrib sudah
        // masuk 10 Rajab.
        val epoch18Des = LogikaPuasa.hariEpoch(2026, 12, 18)

        // Sebelum Maghrib: Beranda tanggal lama.
        val sebelum = LogikaPuasa.tanggalBeranda("Muhammadiyah", epoch18Des, sudahMaghrib = false)!!
        assertEquals("9 Rajab 1448 H", sebelum.teksHijriah)
        assertEquals("9 Rejeb 1960 Jimakir", sebelum.teksJawa)
        assertEquals("Wage", sebelum.pasaran)

        // Sesudah Maghrib: Beranda tanggal baru, Hijriah dan
        // Jawa sama-sama sudah berganti.
        val sesudah = LogikaPuasa.tanggalBeranda("Muhammadiyah", epoch18Des, sudahMaghrib = true)!!
        assertEquals("10 Rajab 1448 H", sesudah.teksHijriah)
        assertEquals("10 Rejeb 1960 Jimakir", sesudah.teksJawa)
        assertEquals("Kliwon", sesudah.pasaran)

        // Tanggal notifikasi sama persis dengan Beranda
        // sesudah Maghrib, bunyinya "Telah masuk ...", dan
        // tanpa puasa dinyalakan kalimat itu saja.
        val semuaMati = LogikaPuasa.PilihanPuasa(
            aktifSeninKamis = false, aktifAyyamulBidh = false,
            aktifRajab = false
        )
        val daftarMati = LogikaPuasa.daftarPuasaBesok(
            sesudah.hijriah.bulanIndex, sesudah.hijriah.hari, 7, semuaMati
        )
        assertTrue(daftarMati.isEmpty())
        val (pendekMati, panjangMati) =
            LogikaPuasa.teksNotifHijriah(sesudah.teksHijriah, daftarMati)
        assertEquals("Telah masuk tanggal Hijriah 10 Rajab 1448 H", pendekMati)
        assertEquals("Telah masuk tanggal Hijriah 10 Rajab 1448 H.", panjangMati)
        assertFalse(pendekMati.contains("Besok"))
        assertFalse(panjangMati.contains("puasa", ignoreCase = true))

        // Puasa Rajab dinyalakan (10 hari): keterangan puasa
        // tanggal yang telah masuk menyusul, tanpa "besok".
        // Puasa Rajab dimatikan: tidak disebut sama sekali.
        val rajabAktif = LogikaPuasa.PilihanPuasa(
            aktifSeninKamis = false, aktifAyyamulBidh = false,
            aktifRajab = true, hariRajab = 10
        )
        val daftarAktif = LogikaPuasa.daftarPuasaBesok(
            sesudah.hijriah.bulanIndex, sesudah.hijriah.hari, 7, rajabAktif
        )
        assertEquals(listOf("Puasa Rajab"), daftarAktif)
        val (pendekAktif, panjangAktif) =
            LogikaPuasa.teksNotifHijriah(sesudah.teksHijriah, daftarAktif)
        assertEquals(
            "Telah masuk tanggal Hijriah 10 Rajab 1448 H — Puasa Rajab",
            pendekAktif
        )
        assertTrue(panjangAktif.contains("Disunnahkan puasa:\nPuasa Rajab"))
        assertFalse(panjangAktif.contains("Besok"))

        // Pilihan NU pada hari yang sama berbeda sehari
        // (1 Rajab NU 11 Des): sebelum Maghrib 8 Rajab,
        // sesudah Maghrib 9 Rajab, tanggal Jawanya mengikuti
        // tanggal Hijriah pilihan itu, dan notifikasinya
        // menyebut tanggal yang sama persis dengan Beranda
        // pilihan NU.
        val sebelumNU = LogikaPuasa.tanggalBeranda("NU", epoch18Des, sudahMaghrib = false)!!
        assertEquals("8 Rajab 1448 H", sebelumNU.teksHijriah)
        assertEquals("8 Rejeb 1960 Jimakir", sebelumNU.teksJawa)
        val sesudahNU = LogikaPuasa.tanggalBeranda("NU", epoch18Des, sudahMaghrib = true)!!
        assertEquals("9 Rajab 1448 H", sesudahNU.teksHijriah)
        assertEquals("9 Rejeb 1960 Jimakir", sesudahNU.teksJawa)
        assertEquals("Kliwon", sesudahNU.pasaran)
        val (pendekNU, _) = LogikaPuasa.teksNotifHijriah(sesudahNU.teksHijriah, emptyList())
        assertEquals("Telah masuk tanggal Hijriah 9 Rajab 1448 H", pendekNU)
        assertFalse(pendekNU.contains("Besok"))

        // Mengganti pilihan mengubah tanggal pada hari yang
        // sama: 1 Jan 2027 sebelum Maghrib Muhammadiyah
        // 23 Rajab, NU 22 Rajab; sesudah Maghrib masing-
        // masing naik sehari.
        val epoch1Jan = LogikaPuasa.hariEpoch(2027, 1, 1)
        assertEquals(
            "23 Rajab 1448 H",
            LogikaPuasa.tanggalBeranda("Muhammadiyah", epoch1Jan, sudahMaghrib = false)!!.teksHijriah
        )
        assertEquals(
            "22 Rajab 1448 H",
            LogikaPuasa.tanggalBeranda("NU", epoch1Jan, sudahMaghrib = false)!!.teksHijriah
        )
        assertEquals(
            "24 Rajab 1448 H",
            LogikaPuasa.tanggalBeranda("Muhammadiyah", epoch1Jan, sudahMaghrib = true)!!.teksHijriah
        )
        assertEquals(
            "23 Rajab 1448 H",
            LogikaPuasa.tanggalBeranda("NU", epoch1Jan, sudahMaghrib = true)!!.teksHijriah
        )
    }
}
