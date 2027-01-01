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
 * - NU: ketetapan Lembaga Falakiyah PBNU dan sidang isbat
 *   Kemenag. 1447 H: 1 Ramadan 19 Feb 2026, 1 Syawal 21 Mar
 *   2026, 1 Dzulhijjah 18 Mei 2026 (isbat/ikhbar PBNU).
 *   1448 H: 1 Muharram 17 Jun 2026 (LF PBNU, istikmal,
 *   berbeda dari Kemenag/KHGT 16 Jun), 1 Rajab 11 Des 2026
 *   (Pengumuman LF PBNU Nomor
 *   169/PB.08/A.II.11.13/13/12/2026, istikmal, berbeda dari
 *   Kemenag/KHGT 10 Des). Tanggal NU sesudah ketetapan LF
 *   PBNU/sidang isbat adalah ketetapan resmi. 1 Sya'ban
 *   9 Jan 2027, 1 Ramadan 8 Feb 2027, 1 Syawal 10 Mar 2027
 *   dan 1 Dzulhijjah 8 Mei 2027 masih acuan Kalender Hijriah
 *   Indonesia Kemenag/Almanak NU sebelum rukyat dan sidang
 *   isbat, bisa bergeser; tabel diperbarui pada paket update
 *   bulanan. Pilihan Muhammadiyah/NU di Pengaturan (Bos
 *   1 Jan 2027) menentukan semua tanggal Hijriah aplikasi,
 *   karena ketetapan yang beredar memang bisa berbeda juga
 *   di bulan biasa, bukan hanya Ramadan dan hari raya.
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

    /**
     * Pilihan pengguna 23 Des 2026: tiap puasa ada menu
     * Aktifkan/Nonaktifkan dan yang ada pilihan jumlah harinya
     * dikasih pilihan hari. Pengingat/notifikasi hanya untuk
     * puasa yang diaktifkan, jumlah hari mengikuti pilihan:
     * Rajab 3 atau 10 hari mulai 1 Rajab (pilihan amalan pengguna;
     * tidak ada hadis sahih khusus 3/10 Rajab, hadis keutamaan
     * Rajab dhaif/palsu menurut Ibnu Hajar), Dzulhijjah 2 hari
     * (Tarwiyah 8 dan Arafah 9) atau 9 hari mulai 1 Dzulhijjah
     * (HR Abu Dawud 2437 puasa sembilan hari Dzulhijjah, Arafah
     * HR Muslim; hadis khusus Tarwiyah maudhu), Sya'ban 1-15
     * (Nabi paling banyak berpuasa di Sya'ban HR Bukhari 1969
     * Muslim 1156; hadis khusus Nisfu dhaif), Muharram 1 hari (Asyura) atau
     * 2 hari (Tasu'a dan Asyura). Senin Kamis berlaku untuk
     * semua pengguna, jadi bawaannya aktif. Nilai bawaan di
     * sini semua aktif masa penuh untuk uji logika; aplikasi
     * selalu mengirim pilihan tersimpan pengguna.
     */
    data class PilihanPuasa(
        val aktifSeninKamis: Boolean = true,
        val aktifAyyamulBidh: Boolean = true,
        val aktifRajab: Boolean = true,
        val hariRajab: Int = 10,
        val aktifSyaban: Boolean = true,
        
        val aktifSyawal: Boolean = true,
        val aktifDzulhijjah: Boolean = true,
        val hariDzulhijjah: Int = 9,
        val aktifMuharram: Boolean = true,
        val hariMuharram: Int = 2
    )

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
        AwalBulan("NU", 1448, 0, 2026, 6, 17),
        AwalBulan("Muhammadiyah", 1448, 6, 2026, 12, 10),
        AwalBulan("NU", 1448, 6, 2026, 12, 11),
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
     * Daftar puasa sunnah besok menurut pilihan pengguna.
     * Tiap puasa hanya di masanya dan hanya bila diaktifkan:
     * - Senin dan Kamis: tiap pekan untuk semua pengguna
     *   (bawaan aktif), kecuali hari haram puasa dan kecuali
     *   Ramadan karena puasanya wajib.
     * - Ayyamul Bidh: 13, 14, 15 tiap bulan, kecuali Ramadan
     *   dan 13 Dzulhijjah yang termasuk hari tasyrik.
     * - Rajab: pilihan 3 hari (1-3) atau 10 hari (1-10);
     *   sesudah pilihan itu berhenti, di 15 Rajab tidak ada
     *   keterangan Puasa Rajab pada pilihan mana pun.
     * - Sya'ban: 1 sampai 15; Nabi paling banyak berpuasa di
     *   Sya'ban (HR Bukhari Muslim), hadis khusus Nisfu dhaif
     *   jadi tidak dijadikan pilihan 1 hari.
     * - Syawal: 6 hari, 2 sampai 7 Syawal.
     * - Dzulhijjah: pilihan 2 hari (Tarwiyah 8 dan Arafah 9,
     *   yang biasa disebut puasa haji) atau 9 hari mulai
     *   1 Dzulhijjah; Arafah sahih HR Muslim, sembilan hari
     *   HR Abu Dawud 2437, hadis khusus Tarwiyah maudhu.
     * - Muharram: pilihan 1 hari (Asyura 10) atau 2 hari
     *   (Tasu'a 9 dan Asyura 10).
     * Hari haram puasa tidak dinotifikasikan puasa apa pun:
     * 1 Syawal, 10 Dzulhijjah, dan 11 sampai 13 Dzulhijjah.
     */
    fun daftarPuasaBesok(
        bulanHijriah: Int, hariHijriah: Int, hariMasehi: Int,
        pilihan: PilihanPuasa = PilihanPuasa()
    ): List<String> {
        val haramPuasa = (bulanHijriah == 9 && hariHijriah == 1) ||
            (bulanHijriah == 11 && hariHijriah in 10..13)
        if (haramPuasa) return emptyList()

        val daftar = mutableListOf<String>()
        if (bulanHijriah != 8) {
            if (pilihan.aktifSeninKamis && hariMasehi == 2) daftar.add("Puasa Senin")
            if (pilihan.aktifSeninKamis && hariMasehi == 5) daftar.add("Puasa Kamis")
            if (pilihan.aktifAyyamulBidh && hariHijriah in 13..15) {
                daftar.add("Puasa Ayyamul Bidh")
            }
        }
        when (bulanHijriah) {
            0 -> if (pilihan.aktifMuharram) {
                if (pilihan.hariMuharram >= 2 && hariHijriah == 9) daftar.add("Puasa Tasu'a")
                if (hariHijriah == 10) daftar.add("Puasa Asyura")
            }
            6 -> if (pilihan.aktifRajab && hariHijriah in 1..pilihan.hariRajab.coerceIn(1, 10)) {
                daftar.add("Puasa Rajab")
            }
            7 -> if (pilihan.aktifSyaban && hariHijriah in 1..15) {
                daftar.add("Puasa Sya'ban")
            }
            9 -> if (pilihan.aktifSyawal && hariHijriah in 2..7) {
                daftar.add("Puasa Syawal")
            }
            11 -> if (pilihan.aktifDzulhijjah && (
                (pilihan.hariDzulhijjah <= 2 && hariHijriah in 8..9) ||
                (pilihan.hariDzulhijjah > 2 && hariHijriah in 1..9)
            )) {
                daftar.add(
                    when (hariHijriah) {
                        8 -> "Puasa Tarwiyah"
                        9 -> "Puasa Arafah"
                        else -> "Puasa Dzulhijjah"
                    }
                )
            }
        }
        return daftar.distinct()
    }

    /**
     * Keterangan puasa yang bersamaan ditulis rapi sekali:
     * "Puasa Kamis dan Ayyamul Bidh", bukan bertumpuk
     * "Puasa Kamis, Puasa Ayyamul Bidh, Puasa Rajab".
     */
    val namaBulanHijriah: List<String> = listOf(
        "Muharram", "Safar", "Rabiul Awal", "Rabiul Akhir",
        "Jumadil Awal", "Jumadil Akhir", "Rajab", "Sya'ban",
        "Ramadhan", "Syawal", "Dzulqa'dah", "Dzulhijjah"
    )

    /** Format tanggal Hijriah satu-satunya: "10 Rajab 1448 H". */
    fun formatTanggalHijriah(tanggal: TanggalHijriah): String =
        "${tanggal.hari} ${namaBulanHijriah.getOrElse(tanggal.bulanIndex) { "Bulan" }} ${tanggal.tahun} H"

    /**
     * Tanggal yang berlaku di Beranda dan notifikasi, satu
     * sumber hitung yang sama. Aturan Bos sejak awal: tanggal
     * Hijriah dan tanggal Jawa berubah sesudah azan Maghrib,
     * bukan tengah malam; yang berubah tengah malam hanya
     * tanggal Masehi. Jadi sebelum Maghrib tanggalnya masih
     * tanggal hari ini, sesudah Maghrib sudah tanggal baru
     * (hari Masehi berikutnya), dan tanggal sesudah Maghrib
     * itu sama persis dengan tanggal pada notifikasi
     * "Telah masuk tanggal Hijriah ...".
     * [cadanganHijriah] hanya dipakai di luar jangkauan tabel
     * ketetapan (perkiraan Umm al-Qura dari pemanggil, dihitung
     * pada tanggal efektif yang sama), sama seperti notifikasi.
     */
    data class TanggalBeranda(
        val hijriah: TanggalHijriah,
        val pasaran: String,
        val hariJawa: Int,
        val bulanJawa: String,
        val tahunJawa: Int,
        val windu: String
    ) {
        val teksHijriah: String get() = formatTanggalHijriah(hijriah)
        val teksJawa: String get() = "$hariJawa $bulanJawa $tahunJawa $windu"
    }

    fun tanggalBeranda(
        ormas: String,
        hariEpochHariIni: Long,
        sudahMaghrib: Boolean,
        cadanganHijriah: TanggalHijriah? = null
    ): TanggalBeranda? {
        val hariEfektif = hariEpochHariIni + if (sudahMaghrib) 1 else 0
        val hijriah = tanggalHijriah(ormas, hariEfektif) ?: cadanganHijriah ?: return null
        // Pasaran mengikuti tanggal efektif yang sama: sesudah
        // Maghrib pasaran hari berikutnya, sebelum Maghrib
        // pasaran hari ini. JD = hari epoch + 2440588.
        val pasaran = listOf("Legi", "Pahing", "Pon", "Wage", "Kliwon")[
            Math.floorMod(hariEfektif + 2440588L, 5L).toInt()
        ]
        val bulanJawa = listOf(
            "Sura", "Sapar", "Mulud", "Bakda Mulud", "Jumadil Awal",
            "Jumadil Akhir", "Rejeb", "Ruwah", "Pasa", "Sawal",
            "Sela", "Besar"
        ).getOrElse(hijriah.bulanIndex) { "Bulan" }
        val tahunJawa = hijriah.tahun + 512
        val windu = listOf(
            "Alip", "Ehe", "Jimawal", "Je", "Dal", "Be", "Wawu", "Jimakir"
        )[Math.floorMod(tahunJawa - 1, 8)]
        return TanggalBeranda(
            hijriah = hijriah,
            pasaran = pasaran,
            hariJawa = hijriah.hari,
            bulanJawa = bulanJawa,
            tahunJawa = tahunJawa,
            windu = windu
        )
    }

    /**
     * Teks notifikasi Masuk Tanggal Hijriah Baru. Aturan Bos
     * 25 Des 2026: notifikasi ini memberi tahu tanggal sudah
     * berubah, jadi selalu tampil; keterangan puasa hanya
     * ditambahkan bila puasanya dicentang/dinyalakan, yang
     * nonaktif tidak disebut sama sekali, karena sebagian
     * orang puasa sunnah sebagian tidak. Daftar yang masuk
     * sudah tersaring Aktifkan/Nonaktifkan di daftarPuasaBesok.
     * Notifikasi ini berbunyi sesudah Maghrib, saat tanggal
     * Hijriah sudah berganti, jadi bunyinya "Telah masuk
     * tanggal Hijriah ...", bukan "Besok ..." (Bos 1 Jan 2027:
     * contohnya "Telah masuk tanggal Hijriah 10 Rajab"; bila
     * tidak ada puasa yang dinyalakan, kalimat itu saja).
     * Mengembalikan pasangan (teks pendek, teks panjang).
     */
    fun teksNotifHijriah(tanggalHijriah: String, daftarPuasaAktif: List<String>): Pair<String, String> {
        val info = keteranganPuasa(daftarPuasaAktif)
        return if (info.isEmpty()) {
            "Telah masuk tanggal Hijriah $tanggalHijriah" to
                "Telah masuk tanggal Hijriah $tanggalHijriah."
        } else {
            "Telah masuk tanggal Hijriah $tanggalHijriah — $info" to
                "Telah masuk tanggal Hijriah $tanggalHijriah.\n\nDisunnahkan puasa:\n$info"
        }
    }

    fun keteranganPuasa(daftar: List<String>): String {
        val bersih = daftar.distinct()
        if (bersih.isEmpty()) return ""
        val nama = bersih.mapIndexed { i, n ->
            if (i == 0) n else n.removePrefix("Puasa ")
        }
        return when (nama.size) {
            1 -> nama[0]
            2 -> "${nama[0]} dan ${nama[1]}"
            else -> nama.dropLast(1).joinToString(", ") + " dan " + nama.last()
        }
    }

    /** Keterangan masa tiap puasa untuk layar pengingat. */
    fun keteranganMasa(namaPuasa: String): String? = when {
        namaPuasa.contains("Rajab", true) ->
            "Pilihan amalan puasa Rajab: 3 hari (1 sampai 3 Rajab) atau 10 hari (1 sampai 10 Rajab). Terus terang: tidak ada hadis sahih khusus puasa 3 atau 10 Rajab, hadis keutamaan Rajab dhaif atau palsu; Rajab bulan haram, puasa umumnya dianjurkan. Sesudah pilihan itu pengingat berhenti."
        namaPuasa.contains("Sya'ban", true) ->
            "Masa puasa Sya'ban: 1 sampai 15 Sya'ban. Nabi paling banyak berpuasa di bulan Sya'ban (HR Bukhari dan Muslim); hadis khusus puasa Nisfu Sya'ban dhaif, jadi tidak dijadikan pilihan tersendiri."
        namaPuasa.contains("Syawal", true) ->
            "Masa puasa Syawal: 6 hari, 2 sampai 7 Syawal."
        namaPuasa.contains("Dzulhijjah", true) ->
            "Pilihan masa puasa Dzulhijjah: 2 hari (Tarwiyah tanggal 8 dan Arafah tanggal 9) atau 9 hari mulai tanggal 1 Dzulhijjah. Puasa Arafah sahih (HR Muslim), puasa sembilan hari Dzulhijjah HR Abu Dawud; hadis khusus keutamaan Tarwiyah maudhu, tanggal 8 masuk sebagai bagian sembilan hari atau pasangan Arafah."
        namaPuasa.contains("Muharram", true) ->
            "Pilihan masa puasa Muharram: 1 hari (Asyura, 10 Muharram) atau 2 hari (Tasu'a 9 dan Asyura 10 Muharram), berdasarkan hadis sahih HR Muslim."
        namaPuasa.contains("Senin", true) ->
            "Puasa Senin dan Kamis setiap pekan untuk semua pengguna, kecuali hari raya dan hari tasyrik. Bisa dinonaktifkan di menu ini."
        namaPuasa.contains("Ayyamul", true) ->
            "Puasa Ayyamul Bidh tanggal 13, 14, dan 15 tiap bulan Hijriah, kecuali Ramadan dan 13 Dzulhijjah."
        else -> null
    }
}
