package com.lutfi.nusantaraai

import android.content.Context

/**
 * Pilihan Aktifkan/Nonaktifkan dan jumlah hari puasa serta
 * sholat sunnah, tersimpan permanen di AppSettings dan dibaca
 * satu tempat ini oleh menu, penjadwal, dan notifikasi supaya
 * tidak ada jalur yang memakai daftar lama. Perintah Bos
 * 23 Des 2026: tiap puasa dan sholat sunnah ada tombol
 * aktif/nonaktif, pengingat hanya untuk yang diaktifkan,
 * jumlah hari mengikuti pilihan pengguna, Senin Kamis berlaku
 * untuk semua (bawaan aktif).
 */
object PilihanIbadah {

    private fun prefs(context: Context) =
        context.getSharedPreferences("AppSettings", Context.MODE_PRIVATE)

    fun pilihanPuasa(context: Context): LogikaPuasa.PilihanPuasa {
        val p = prefs(context)
        return LogikaPuasa.PilihanPuasa(
            aktifSeninKamis = p.getBoolean("aktif_Puasa Senin Kamis", true),
            aktifAyyamulBidh = p.getBoolean("aktif_Puasa Ayyamul Bidh", false),
            aktifRajab = p.getBoolean("aktif_Puasa Rajab", false),
            hariRajab = if (p.getInt("hari_puasa_rajab", 10) <= 3) 3 else 10,
            aktifSyaban = p.getBoolean("aktif_Puasa Sya'ban", false),
            aktifSyawal = p.getBoolean("aktif_Puasa Syawal", false),
            aktifDzulhijjah = p.getBoolean("aktif_Puasa Dzulhijjah", false),
            hariDzulhijjah = if (p.getInt("hari_puasa_dzulhijjah", 9) <= 2) 2 else 9,
            aktifMuharram = p.getBoolean("aktif_Puasa Muharram", false),
            hariMuharram = if (p.getInt("hari_puasa_muharram", 2) <= 1) 1 else 2
        )
    }

    /** Kunci pilihan jumlah hari untuk satu puasa, null bila tetap. */
    fun kunciHari(namaPuasa: String): String? = when {
        namaPuasa.contains("Rajab", true) -> "hari_puasa_rajab"
        namaPuasa.contains("Dzulhijjah", true) -> "hari_puasa_dzulhijjah"
        namaPuasa.contains("Muharram", true) -> "hari_puasa_muharram"
        else -> null
    }

    /** Pilihan jumlah hari: pasangan (jumlah hari, label TalkBack). */
    fun pilihanHari(namaPuasa: String): List<Pair<Int, String>> = when {
        namaPuasa.contains("Rajab", true) -> listOf(
            3 to "3 hari, tanggal 1 sampai 3 Rajab",
            10 to "10 hari, tanggal 1 sampai 10 Rajab"
        )
        namaPuasa.contains("Dzulhijjah", true) -> listOf(
            2 to "2 hari, Tarwiyah tanggal 8 dan Arafah tanggal 9 Dzulhijjah",
            9 to "9 hari, mulai tanggal 1 sampai 9 Dzulhijjah"
        )
        namaPuasa.contains("Muharram", true) -> listOf(
            1 to "1 hari, Asyura tanggal 10 Muharram",
            2 to "2 hari, Tasu'a tanggal 9 dan Asyura tanggal 10 Muharram"
        )
        else -> emptyList()
    }

    fun hariTerpilih(context: Context, namaPuasa: String): Int? {
        val kunci = kunciHari(namaPuasa) ?: return null
        val bawaan = pilihanHari(namaPuasa).lastOrNull()?.first ?: return null
        val tersimpan = prefs(context).getInt(kunci, bawaan)
        return pilihanHari(namaPuasa).map { it.first }
            .firstOrNull { it == tersimpan } ?: bawaan
    }

    fun aktifPuasa(context: Context, namaPuasa: String): Boolean {
        val bawaan = namaPuasa.contains("Senin", true)
        return prefs(context).getBoolean("aktif_$namaPuasa", bawaan)
    }

    /** Sholat sunnah hanya diingatkan bila diaktifkan pengguna. */
    fun aktifSalatSunnah(context: Context, namaSalat: String): Boolean {
        val p = prefs(context)
        val aktif = mapOf(
            namaSalat to p.getBoolean("aktif_$namaSalat", false),
            LogikaSalatSunnah.namaKunci(namaSalat) to
                p.getBoolean("aktif_${LogikaSalatSunnah.namaKunci(namaSalat)}", false)
        )
        return LogikaSalatSunnah.bolehDiingatkan(namaSalat, aktif)
    }

    /** Label status satu kali baca untuk tombol menu ibadah. */
    fun labelStatusPuasa(context: Context, namaPuasa: String): String {
        val status = if (aktifPuasa(context, namaPuasa)) "aktif" else "nonaktif"
        val hari = hariTerpilih(context, namaPuasa)
        val labelHari = pilihanHari(namaPuasa).firstOrNull { it.first == hari }?.second
        return if (labelHari != null) "$namaPuasa, $status, pilihan $labelHari"
        else "$namaPuasa, $status"
    }

    fun labelStatusSalat(context: Context, namaSalat: String): String {
        val status = if (aktifSalatSunnah(context, namaSalat)) "aktif" else "nonaktif"
        return "$namaSalat, $status"
    }
}
