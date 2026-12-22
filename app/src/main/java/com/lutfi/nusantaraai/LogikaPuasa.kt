package com.lutfi.nusantaraai

/**
 * Logika puasa sunnah dan penanggalan awal bulan, murni tanpa
 * Android supaya bisa diuji tanggalnya di komputer dan di CI.
 *
 * Perintah Lutfi 22 Des 2026: notifikasi puasa harus profesional
 * dan cerdas, tiap puasa hanya muncul di masanya sesuai
 * ketetapan, tidak jalan melewati masa. Puasa Rajab biasanya
 * 3 hari atau 10 hari, jadi notifikasinya hanya 1 sampai
 * 10 Rajab. Ramadan mengikuti pilihan pengguna: Muhammadiyah
 * disesuaikan Muhammadiyah (hisab Kalender Hijriah Global
 * Tunggal/KHGT), NU disesuaikan NU (rukyat dan sidang isbat
 * pemerintah), tanpa pengguna mengisi tanggal manual.
 *
 * Sumber tabel awal bulan di bawah, dicek 22 Des 2026:
 * - Muhammadiyah: Maklumat PP Muhammadiyah tentang hasil hisab
 *   Ramadan, Syawal, dan Zulhijah 1447 H (1 Ramadan 18 Feb 2026,
 *   1 Syawal 20 Mar 2026) dan putusan Tarjih KHGT 1448 H
 *   (1 Ramadan 8 Feb 2027, 1 Syawal 9 Mar 2027), kalender KHGT
 *   1449 H (1 Ramadan 28 Jan 2028, 1 Syawal 26 Feb 2028).
 * - NU/Pemerintah: hasil sidang isbat Kemenag 1447 H
 *   (1 Ramadan 19 Feb 2026, 1 Syawal 21 Mar 2026) dan Kalender
 *   Hijriah Indonesia terbitan Kemenag 2027 (1 Rajab 1448 H
 *   10 Des 2026, 1 Sya'ban 9 Jan 2027, 1 Ramadan 8 Feb 2027,
 *   1 Syawal 10 Mar 2027, 1 Dzulhijjah 8 Mei 2027). Tanggal NU
 *   sesudah sidang isbat adalah ketetapan resmi; tanggal
 *   kalender Kemenag sebelum sidang isbat adalah acuan hisab
 *   pemerintah dan bisa bergeser oleh hasil rukyat, karena itu
 *   tabel ini diperbarui pada paket update bulanan.
 * Di luar jangkauan tabel, aplikasi memakai kalender Umm al-Qura
 * sebagai perkiraan dan tidak mengarang tanggal ketetapan.
 */
object LogikaPuasa {

    // Indeks bulan Hijriah: 0 Muharram, 6 Rajab, 7 Sya'ban,
    // 8 Ramadan, 9 Syawal, 11 Dzulhijjah.
    // Hari Masehi mengikuti Calendar.DAY_OF_WEEK:
    // 1 Ahad, 2 Senin, 3 Selasa, 4 Rabu, 5 Kamis, 6 Jumat, 7 Sabtu.

    data class AwalBulan(
        val ormas: String, // "NU" atau "Muhammadiyah"
        val tahunHijriah: Int,
        val bulanIndex: Int,
        val tahunMasehi: Int,
        val bulanMasehi: Int, // 1-12
        val tanggalMasehi: Int
    ) {
        val hariEpoch: Long get() = hariEpoch(tahunMasehi, bulanMasehi, tanggalMasehi)
    }

    data class TanggalHijriah(val tahun: Int, val bulanIndex: Int, val hari: Int)

    data class RamadanInfo(
        val tahunHijriah: Int,
        val mulaiEpoch: Long,
        val syawalEpoch: Long? // null bila belum ada ketetapan/kalender terbit
    ) {
        // Lama Ramadan dari jarak 1 Ramadan ke 1 Syawal menurut
        // ketetapan masing-masing, bukan dikunci menurut ormas.
        val durasiHari: Int get() = syawalEpoch?.let { (it - mulaiEpoch).toInt() } ?: 30
    }

    val tabelAwalBulan: List<AwalBulan> = listOf(
        // 1447 H: tahun yang awal Ramadannya berbeda.
        AwalBulan("Muhammadiyah", 1447, 8, 2026, 2, 18),
        AwalBulan("Muhammadiyah", 1447, 9, 2026, 3, 20),
        AwalBulan("NU", 1447, 8, 2026, 2, 19),
        AwalBulan("NU", 1447, 9, 2026, 3, 21),
        AwalBulan("Muhammadiyah", 1447, 11, 2026, 5, 18),
        AwalBulan("NU", 1447, 11, 2026, 5, 18),
        // 1448 H.
        AwalBulan("Muhammadiyah", 1448, 0, 2026, 6, 16),
        AwalBulan("NU", 1448, 0, 2026, 6, 16),
        AwalBulan("Muhammadiyah", 1448, 6, 2026, 12, 10),
        AwalBulan("NU", 1448, 6, 2026, 12, 10),
        AwalBulan("Muhammadiyah", 1448, 7, 2027, 1, 9),
        AwalBulan("NU", 1448, 7, 2027, 1, 9),
        AwalBulan("Muhammadiyah", 1448, 8, 2027, 2, 8),
        AwalBulan("NU", 1448, 8, 2027, 2, 8),
        AwalBulan("Muhammadiyah", 1448, 9, 2027, 3, 9),
        AwalBulan("NU", 1448, 9, 2027, 3, 10),
        AwalBulan("Muhammadiyah", 1448, 11, 2027, 5, 7),
        AwalBulan("NU", 1448, 11, 2027, 5, 8),
        // 1449 H: awal Ramadan sama; 1 Syawal NU belum ada
        // kalender terbit/sidang isbat, jadi tidak dikarang.
        AwalBulan("Muhammadiyah", 1449, 7, 2027, 12, 29),
        AwalBulan("Muhammadiyah", 1449, 8, 2028, 1, 28),
        AwalBulan("NU", 1449, 8, 2028, 1, 28),
        AwalBulan("Muhammadiyah", 1449, 9, 2028, 2, 26)
    )

    /** Hari sejak 1 Jan 1970 untuk tanggal Masehi (algoritma civil). */
    fun hariEpoch(tahun: Int, bulan: Int, tanggal: Int): Long {
        val y = if (bulan <= 2) tahun - 1 else tahun
        val era = Math.floorDiv(y, 400)
        val yoe = y - era * 400
        val mp = Math.floorMod(bulan + 9, 12)
        val doy = (153 * mp + 2) / 5 + tanggal - 1
        val doe = yoe * 365 + yoe / 4 - yoe / 100 + doy
        return era * 146097L + doe - 719468L
    }

    /**
     * Tanggal Hijriah menurut pilihan ormas dari tabel ketetapan.
     * Null bila tanggal di luar jangkauan tabel, supaya pemanggil
     * memakai perkiraan kalender dan tidak mengarang ketetapan.
     */
    fun tanggalHijriah(ormas: String, hariEpoch: Long): TanggalHijriah? {
        val awal = tabelAwalBulan
            .filter { it.ormas == ormas && it.hariEpoch <= hariEpoch }
            .maxByOrNull { it.hariEpoch } ?: return null
        val selisih = (hariEpoch - awal.hariEpoch).toInt()
        if (selisih >= 30) return null
        return TanggalHijriah(awal.tahunHijriah, awal.bulanIndex, selisih + 1)
    }

    /** Ramadan yang sedang berjalan atau berikutnya menurut ormas. */
    fun ramadanTerdekat(ormas: String, hariEpochHariIni: Long): RamadanInfo? {
        val daftar = tabelAwalBulan
            .filter { it.ormas == ormas && it.bulanIndex == 8 }
            .sortedBy { it.hariEpoch }
        for (awal in daftar) {
            val syawal = tabelAwalBulan.firstOrNull {
                it.ormas == ormas && it.bulanIndex == 9 && it.tahunHijriah == awal.tahunHijriah
            }?.hariEpoch
            val akhir = syawal ?: (awal.hariEpoch + 30)
            if (hariEpochHariIni < akhir) {
                return RamadanInfo(awal.tahunHijriah, awal.hariEpoch, syawal)
            }
        }
        return null
    }

    /** Awal bulan berikutnya untuk puasa tertentu yang masanya belum lewat. */
    fun awalPuasaBerikutnya(
        ormas: String, bulanIndex: Int, akhirMasaHari: Int, hariEpochHariIni: Long
    ): AwalBulan? = tabelAwalBulan
        .filter { it.ormas == ormas && it.bulanIndex == bulanIndex }
        .filter { hariEpochHariIni <= it.hariEpoch + (akhirMasaHari - 1) }
        .minByOrNull { it.hariEpoch }

    /**
     * Daftar puasa sunnah besok. Tiap puasa hanya di masanya:
     * - Senin dan Kamis: tiap pekan, kecuali hari haram puasa
     *   dan kecuali Ramadan karena puasanya wajib.
     * - Ayyamul Bidh: 13, 14, 15 tiap bulan, kecuali Ramadan
     *   dan 13 Dzulhijjah yang termasuk hari tasyrik.
     * - Tasu'a 9 Muharram, Asyura 10 Muharram.
     * - Rajab: 1 sampai 10 Rajab saja, sesudah itu berhenti.
     * - Sya'ban: 1 sampai 15 Sya'ban (Nisfu Sya'ban), sesudah
     *   itu berhenti.
     * - Syawal: 6 hari, 2 sampai 7 Syawal.
     * - Tarwiyah 8 Dzulhijjah, Arafah 9 Dzulhijjah.
     * Hari haram puasa tidak dinotifikasikan puasa apa pun:
     * 1 Syawal, 10 Dzulhijjah, dan 11 sampai 13 Dzulhijjah.
     */
    fun daftarPuasaBesok(bulanHijriah: Int, hariHijriah: Int, hariMasehi: Int): List<String> {
        val haramPuasa = (bulanHijriah == 9 && hariHijriah == 1) ||
            (bulanHijriah == 11 && hariHijriah in 10..13)
        if (haramPuasa) return emptyList()

        val daftar = mutableListOf<String>()
        if (bulanHijriah != 8) {
            if (hariMasehi == 2) daftar.add("Puasa Senin")
            if (hariMasehi == 5) daftar.add("Puasa Kamis")
            if (hariHijriah in 13..15) daftar.add("Puasa Ayyamul Bidh")
        }
        when (bulanHijriah) {
            0 -> {
                if (hariHijriah == 9) daftar.add("Puasa Tasu'a")
                if (hariHijriah == 10) daftar.add("Puasa Asyura")
            }
            6 -> if (hariHijriah in 1..10) daftar.add("Puasa Rajab")
            7 -> if (hariHijriah in 1..15) daftar.add("Puasa Sya'ban")
            9 -> if (hariHijriah in 2..7) daftar.add("Puasa Syawal")
            11 -> {
                if (hariHijriah == 8) daftar.add("Puasa Tarwiyah")
                if (hariHijriah == 9) daftar.add("Puasa Arafah")
            }
        }
        return daftar
    }

    /** Keterangan masa tiap puasa untuk layar pengingat. */
    fun keteranganMasa(namaPuasa: String): String? = when {
        namaPuasa.contains("Rajab", true) ->
            "Masa puasa Rajab: 1 sampai 10 Rajab. Sesudah 10 Rajab pengingat berhenti."
        namaPuasa.contains("Sya'ban", true) ->
            "Masa puasa Sya'ban: 1 sampai 15 Sya'ban. Sesudah 15 Sya'ban pengingat berhenti."
        namaPuasa.contains("Syawal", true) ->
            "Masa puasa Syawal: 6 hari, 2 sampai 7 Syawal."
        namaPuasa.contains("Dzulhijjah", true) ->
            "Puasa Tarwiyah 8 Dzulhijjah dan puasa Arafah 9 Dzulhijjah."
        namaPuasa.contains("Muharram", true) ->
            "Puasa Tasu'a 9 Muharram dan puasa Asyura 10 Muharram."
        namaPuasa.contains("Senin", true) ->
            "Puasa Senin dan Kamis setiap pekan, kecuali hari raya dan hari tasyrik."
        else -> null
    }
}
