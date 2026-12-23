package com.lutfi.nusantaraai

/**
 * Jendela waktu salat sunnah yang ada di aplikasi, murni tanpa
 * Android supaya bisa diuji waktunya di komputer dan di CI.
 *
 * Perintah Lutfi 22 Des 2026: jadwal salat sunnah harus sesuai
 * waktu dan ketentuan hadis Nabi atau perkataan ulama terdahulu,
 * tidak asal muncul di luar waktunya. Ketentuan yang dipakai:
 * - Dhuha: sesudah matahari naik setinggi tombak, kira-kira
 *   15 sampai 20 menit sesudah terbit, sampai menjelang zawal
 *   atau masuk Dzuhur; paling utama ketika panas mulai terasa
 *   (HR Muslim dari Zaid bin Arqam, salat awwabin ketika anak
 *   unta kepanasan). Pengingat ditaruh 20 menit sesudah syuruq,
 *   awal waktunya yang sah.
 * - Tahajud: sesudah Isya sampai terbit fajar, paling utama
 *   sepertiga malam terakhir (HR Bukhari, Allah turun ke langit
 *   dunia pada sepertiga malam terakhir). Malam dihitung dari
 *   Maghrib sampai Subuh menurut jumhur ulama, pengingat pada
 *   awal sepertiga malam terakhir.
 * - Witir: sesudah Isya sampai terbit fajar dan dijadikan
 *   penutup salat malam (HR Bukhari, jadikan akhir salat malam
 *   kalian witir). Pengingat sesudah tahajud, masih jauh
 *   sebelum fajar, tidak lagi bersamaan menitnya dengan tahajud.
 * - Istikharah: tidak terikat waktu khusus, dikerjakan ketika
 *   berkeinginan suatu urusan (HR Bukhari dari Jabir), selain
 *   waktu terlarang salat. Pengingat yang dihidupkan pengguna
 *   ditaruh tengah malam, di dalam waktu yang boleh.
 * - Salat Idul Fitri dan Idul Adha: pagi hari raya sesudah
 *   matahari naik setinggi tombak sampai zawal; Nabi
 *   mengakhirkan Idul Fitri dan menyegerakan Idul Adha
 *   (riwayat Jundub, matahari setinggi dua tombak untuk
 *   Idul Fitri dan setinggi satu tombak untuk Idul Adha).
 *   Pengingat 20 menit sesudah syuruq pada tanggal hari raya
 *   menurut pilihan NU atau Muhammadiyah pengguna.
 * Salat sunnah lain seperti rawatib, tarawih, gerhana, istisqa,
 * dan tasbih tidak ada menunya di aplikasi, jadi tidak
 * dijadwalkan dan tidak dikarang waktunya.
 */
object LogikaSalatSunnah {

    private const val MENIT = 60 * 1000L

    fun waktuDhuha(syuruqMs: Long): Long = syuruqMs + 20 * MENIT

    fun dalamWaktuDhuha(syuruqMs: Long, dzuhurMs: Long, waktuMs: Long): Boolean =
        waktuMs >= syuruqMs + 15 * MENIT && waktuMs < dzuhurMs

    /** Awal sepertiga malam terakhir, malam dari Maghrib ke Subuh. */
    fun awalSepertigaMalamTerakhir(maghribMs: Long, subuhBesokMs: Long): Long =
        maghribMs + (subuhBesokMs - maghribMs) * 2 / 3

    fun waktuTahajud(maghribMs: Long, subuhBesokMs: Long): Long =
        awalSepertigaMalamTerakhir(maghribMs, subuhBesokMs)

    fun dalamWaktuTahajud(isyaMs: Long, subuhBesokMs: Long, waktuMs: Long): Boolean =
        waktuMs > isyaMs && waktuMs < subuhBesokMs

    /** Witir penutup salat malam: sesudah tahajud, sebelum fajar. */
    fun waktuWitir(maghribMs: Long, subuhBesokMs: Long): Long =
        awalSepertigaMalamTerakhir(maghribMs, subuhBesokMs) + 45 * MENIT

    fun dalamWaktuWitir(isyaMs: Long, subuhBesokMs: Long, waktuMs: Long): Boolean =
        waktuMs > isyaMs && waktuMs < subuhBesokMs

    /** Tengah malam, di dalam waktu yang boleh untuk istikharah. */
    fun waktuIstikharah(maghribMs: Long, subuhBesokMs: Long): Long =
        maghribMs + (subuhBesokMs - maghribMs) / 2

    fun waktuSalatId(syuruqMs: Long): Long = syuruqMs + 20 * MENIT

    fun dalamWaktuSalatId(syuruqMs: Long, dzuhurMs: Long, waktuMs: Long): Boolean =
        waktuMs >= syuruqMs + 15 * MENIT && waktuMs < dzuhurMs

    /**
     * Nama kunci aktif yang sama untuk menu dan penjadwal.
     * Menu menulis "Salat Dhuha" sedangkan penjadwal memakai
     * "Dhuha"; tanpa penyamaan ini pengingat sholat sunnah
     * yang diaktifkan pengguna tidak pernah terjadwal.
     */
    fun namaKunci(namaSalat: String): String = when (namaSalat) {
        "Salat Dhuha" -> "Dhuha"
        "Salat Tahajud" -> "Tahajud"
        "Salat Witir" -> "Witir"
        "Salat Istikharah" -> "Istikharah"
        else -> namaSalat
    }

    /**
     * Sholat sunnah hanya diingatkan bila diaktifkan pengguna.
     * Peta aktif boleh memakai nama menu ("Salat Dhuha") atau
     * nama kunci ("Dhuha"); bawaannya nonaktif.
     */
    fun bolehDiingatkan(namaSalat: String, aktif: Map<String, Boolean>): Boolean =
        aktif[namaSalat] == true || aktif[namaKunci(namaSalat)] == true ||
            aktif["Salat ${namaKunci(namaSalat)}"] == true

    /** Keterangan waktu tiap salat sunnah untuk layar pengingat. */
    fun keteranganWaktu(namaSalat: String): String? = when (namaSalat) {
        "Dhuha", "Salat Dhuha" ->
            "Waktunya sesudah matahari naik, kira-kira 20 menit sesudah terbit, sampai menjelang Dzuhur."
        "Tahajud", "Salat Tahajud" ->
            "Waktunya sesudah Isya sampai sebelum Subuh, paling utama sepertiga malam terakhir. Pengingat berbunyi pada awal sepertiga malam terakhir."
        "Witir", "Salat Witir" ->
            "Waktunya sesudah Isya sampai sebelum Subuh, dijadikan penutup salat malam. Pengingat berbunyi sesudah tahajud."
        "Istikharah", "Salat Istikharah" ->
            "Tidak terikat waktu khusus, dikerjakan ketika berkeinginan suatu urusan, selain waktu terlarang salat. Pengingat berbunyi tengah malam."
        "Salat Idul Fitri" ->
            "Waktunya pagi 1 Syawal sesudah matahari naik sampai menjelang Dzuhur, mengikuti pilihan NU atau Muhammadiyah."
        "Salat Idul Adha" ->
            "Waktunya pagi 10 Dzulhijjah sesudah matahari naik sampai menjelang Dzuhur, mengikuti pilihan NU atau Muhammadiyah."
        else -> null
    }
}
