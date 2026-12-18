package com.lutfi.nusantaraai

import android.content.Context

/**
 * Favorit dan Terakhir Kali Didengar (perintah Lutfi 18 Des 2026).
 *
 * Favorit berdasarkan tempatnya masing-masing, tidak dicampur:
 * - Favorit Ayat: ayat tertentu, misalnya Al-Baqarah ayat 255.
 * - Favorit Surat: surat utuh, semua ayatnya tersimpan sebagai
 *   satu favorit surat.
 * - Favorit Juz: juz utuh.
 * Ketuk tombol Favorit sekali menyimpan, ketuk lagi membatalkan.
 * Menyimpan yang sudah favorit tidak menggandakan.
 *
 * Terakhir Kali Didengar juga dua mode terpisah:
 * - Mode teks (per ayat): sampai surat apa ayat berapa.
 * - Mode audio (per surat penuh atau per juz): surat/juz
 *   terakhir beserta posisinya sejauh pemutar mendukung.
 * Posisi dicatat pemutar setiap trek berganti dan berkala saat
 * surat penuh berjalan, bukan hanya saat berhenti, supaya tidak
 * hilang bila aplikasi ditutup mendadak.
 *
 * Semuanya tersimpan permanen di penyimpanan aplikasi:
 * memperbarui aplikasi tidak menghapusnya, menghapus aplikasi
 * (uninstall) menghapusnya.
 */

data class FavoritAyat(val surat: Int, val ayat: Int)

data class PosisiTerakhir(
    /** "TEKS" (per ayat), "FULL" (surat penuh), atau "JUZ". */
    val mode: String,
    val surat: Int,
    /** Ayat terakhir; 0 bila berkas surat penuh. */
    val ayat: Int,
    val juz: Int,
    val qoriId: String,
    /** Posisi dalam berkas surat penuh, milidetik; 0 bila tidak ada. */
    val posisiMs: Int
) {
    /** Label satu baris, jelas mode dan sampai mana. */
    fun label(): String = when {
        mode == "TEKS" ->
            "Mode teks: sampai ${LogikaFavorit.namaSurat(surat)} ayat $ayat"
        mode == "JUZ" ->
            "Mode audio: sampai juz $juz, " +
                "${LogikaFavorit.namaSurat(surat)} ayat $ayat"
        ayat > 0 ->
            "Mode audio: sampai ${LogikaFavorit.namaSurat(surat)} ayat $ayat"
        else ->
            "Mode audio: sampai surat ${LogikaFavorit.namaSurat(surat)}"
    }
}

object LogikaFavorit {

    fun namaSurat(nomor: Int): String =
        DataQuran.ambilDataSurah().firstOrNull { it.nomor == nomor }?.nama
            ?: "Surat $nomor"

    fun kunciAyat(surat: Int, ayat: Int): String = "$surat:$ayat"

    /** Urai simpanan favorit ayat, buang yang tidak sah, urut. */
    fun uraiAyat(simpanan: Set<String>): List<FavoritAyat> =
        simpanan.mapNotNull { kunci ->
            val bagian = kunci.split(":")
            val surat = bagian.getOrNull(0)?.toIntOrNull()
            val ayat = bagian.getOrNull(1)?.toIntOrNull()
            if (surat == null || ayat == null) null
            else if (surat !in 1..114 || ayat < 1) null
            else FavoritAyat(surat, ayat)
        }.distinct()
            .sortedWith(compareBy({ it.surat }, { it.ayat }))

    /** Urai simpanan favorit surat/juz, buang yang tidak sah, urut. */
    fun uraiNomor(simpanan: Set<String>, maks: Int): List<Int> =
        simpanan.mapNotNull { it.toIntOrNull() }
            .filter { it in 1..maks }
            .distinct()
            .sorted()

    /**
     * Alihkan satu kunci: belum ada jadi tersimpan, sudah ada
     * jadi terhapus. Mengembalikan simpanan baru dan keadaan
     * sesudahnya (true berarti sekarang favorit). Tidak pernah
     * menggandakan karena simpanan berupa himpunan.
     */
    fun alihkan(simpanan: Set<String>, kunci: String): Pair<Set<String>, Boolean> =
        if (kunci in simpanan) (simpanan - kunci) to false
        else (simpanan + kunci) to true

    /**
     * Pilihan yang muncul saat tombol Favorit diketuk, persis
     * per tempat: di dalam surat "Favorit surat ini" dan
     * "Favorit ayat"; di juz "Favorit juz ini" dan "Favorit
     * ayat"; surat penuh hanya "Favorit surat ini".
     */
    fun pilihanFavorit(mode: String): List<String> = when (mode) {
        "JUZ" -> listOf("Favorit juz ini", "Favorit ayat")
        "FULL" -> listOf("Favorit surat ini")
        else -> listOf("Favorit surat ini", "Favorit ayat")
    }

    /** Semua ayat di dalam satu juz, urut surat lalu ayat. */
    fun daftarAyatJuz(juz: Int): List<FavoritAyat> {
        val batas = DataQuran.DAFTAR_BATAS_JUZ.getOrNull(juz - 1)
            ?: return emptyList()
        val daftarSurah = DataQuran.ambilDataSurah()
        val hasil = mutableListOf<FavoritAyat>()
        for (s in batas.s..batas.sEnd) {
            val mulai = if (s == batas.s) batas.a else 1
            val akhir = if (s == batas.sEnd) batas.aEnd
                else daftarSurah[s - 1].jumlahAyat
            for (a in mulai..akhir) hasil.add(FavoritAyat(s, a))
        }
        return hasil
    }

    /**
     * Terapkan centang favorit ayat satu surat sesudah tombol
     * Simpan diketuk: ayat tercentang tersimpan semua, ayat
     * surat itu yang tidak tercentang terhapus, favorit ayat
     * surat lain tidak disentuh.
     */
    fun terapkanPilihanAyat(
        simpanan: Set<String>, surat: Int, terpilih: Set<Int>
    ): Set<String> {
        val lain = simpanan.filter {
            it.substringBefore(":").toIntOrNull() != surat
        }.toSet()
        return lain + terpilih.map { kunciAyat(surat, it) }
    }

    /**
     * Terapkan centang favorit ayat di dalam satu juz sesudah
     * Simpan: yang tercentang tersimpan semua, yang tidak
     * tercentang di dalam juz itu terhapus, di luar juz tidak
     * disentuh.
     */
    fun terapkanPilihanAyatJuz(
        simpanan: Set<String>,
        ayatJuz: List<FavoritAyat>,
        terpilih: Set<FavoritAyat>
    ): Set<String> {
        val kunciJuz = ayatJuz.map { kunciAyat(it.surat, it.ayat) }.toSet()
        val lain = simpanan - kunciJuz
        return lain + terpilih.map { kunciAyat(it.surat, it.ayat) }
    }

    fun labelAyat(favorit: FavoritAyat): String =
        "${namaSurat(favorit.surat)} ayat ${favorit.ayat}"

    fun labelSurat(nomor: Int): String = "Surat ${namaSurat(nomor)}"

    fun labelJuz(nomor: Int): String = "Juz $nomor"
}

object PenyimpananFavorit {

    private const val NAMA = "favorit_quran"
    private const val KUNCI_AYAT = "favorit_ayat"
    private const val KUNCI_SURAT = "favorit_surat"
    private const val KUNCI_JUZ = "favorit_juz"

    private fun baca(context: Context, kunci: String): Set<String> =
        context.getSharedPreferences(NAMA, Context.MODE_PRIVATE)
            .getStringSet(kunci, emptySet())?.toSet() ?: emptySet()

    private fun simpan(context: Context, kunci: String, isi: Set<String>) {
        context.getSharedPreferences(NAMA, Context.MODE_PRIVATE)
            .edit().putStringSet(kunci, isi).apply()
    }

    fun daftarAyat(context: Context): List<FavoritAyat> =
        LogikaFavorit.uraiAyat(baca(context, KUNCI_AYAT))

    fun daftarSurat(context: Context): List<Int> =
        LogikaFavorit.uraiNomor(baca(context, KUNCI_SURAT), 114)

    fun daftarJuz(context: Context): List<Int> =
        LogikaFavorit.uraiNomor(baca(context, KUNCI_JUZ), 30)

    fun ayatFavorit(context: Context, surat: Int, ayat: Int): Boolean =
        LogikaFavorit.kunciAyat(surat, ayat) in baca(context, KUNCI_AYAT)

    fun suratFavorit(context: Context, surat: Int): Boolean =
        surat.toString() in baca(context, KUNCI_SURAT)

    fun juzFavorit(context: Context, juz: Int): Boolean =
        juz.toString() in baca(context, KUNCI_JUZ)

    /** True bila sesudah diketuk ayat itu jadi favorit. */
    fun alihkanAyat(context: Context, surat: Int, ayat: Int): Boolean {
        val (baru, sekarang) = LogikaFavorit.alihkan(
            baca(context, KUNCI_AYAT), LogikaFavorit.kunciAyat(surat, ayat)
        )
        simpan(context, KUNCI_AYAT, baru)
        return sekarang
    }

    /** Simpan hasil centang favorit ayat satu surat. */
    fun simpanPilihanAyatSurat(
        context: Context, surat: Int, terpilih: Set<Int>
    ) {
        simpan(
            context, KUNCI_AYAT,
            LogikaFavorit.terapkanPilihanAyat(
                baca(context, KUNCI_AYAT), surat, terpilih
            )
        )
    }

    /** Simpan hasil centang favorit ayat di dalam satu juz. */
    fun simpanPilihanAyatJuz(
        context: Context, juz: Int, terpilih: Set<FavoritAyat>
    ) {
        simpan(
            context, KUNCI_AYAT,
            LogikaFavorit.terapkanPilihanAyatJuz(
                baca(context, KUNCI_AYAT),
                LogikaFavorit.daftarAyatJuz(juz),
                terpilih
            )
        )
    }

    /** True bila sesudah diketuk surat utuh itu jadi favorit. */
    fun alihkanSurat(context: Context, surat: Int): Boolean {
        val (baru, sekarang) = LogikaFavorit.alihkan(
            baca(context, KUNCI_SURAT), surat.toString()
        )
        simpan(context, KUNCI_SURAT, baru)
        return sekarang
    }

    /** True bila sesudah diketuk juz itu jadi favorit. */
    fun alihkanJuz(context: Context, juz: Int): Boolean {
        val (baru, sekarang) = LogikaFavorit.alihkan(
            baca(context, KUNCI_JUZ), juz.toString()
        )
        simpan(context, KUNCI_JUZ, baru)
        return sekarang
    }
}

object PenyimpananTerakhir {

    private const val NAMA = "terakhir_didengar"

    /**
     * Catat posisi terakhir. Mode TEKS masuk catatan teks,
     * mode FULL/JUZ masuk catatan audio; keduanya tidak saling
     * menimpa.
     */
    fun catat(context: Context, posisi: PosisiTerakhir) {
        val awalan = if (posisi.mode == "TEKS") "teks" else "audio"
        context.getSharedPreferences(NAMA, Context.MODE_PRIVATE).edit()
            .putString("${awalan}_mode", posisi.mode)
            .putInt("${awalan}_surat", posisi.surat)
            .putInt("${awalan}_ayat", posisi.ayat)
            .putInt("${awalan}_juz", posisi.juz)
            .putString("${awalan}_qori", posisi.qoriId)
            .putInt("${awalan}_posisi_ms", posisi.posisiMs)
            .apply()
    }

    /** Perbarui hanya posisi berkas audio yang sedang berjalan. */
    fun catatPosisiAudio(context: Context, posisiMs: Int) {
        val prefs = context.getSharedPreferences(NAMA, Context.MODE_PRIVATE)
        if (!prefs.contains("audio_surat")) return
        prefs.edit().putInt("audio_posisi_ms", posisiMs).apply()
    }

    private fun baca(context: Context, awalan: String): PosisiTerakhir? {
        val prefs = context.getSharedPreferences(NAMA, Context.MODE_PRIVATE)
        if (!prefs.contains("${awalan}_surat")) return null
        return PosisiTerakhir(
            mode = prefs.getString("${awalan}_mode", "TEKS") ?: "TEKS",
            surat = prefs.getInt("${awalan}_surat", 1),
            ayat = prefs.getInt("${awalan}_ayat", 0),
            juz = prefs.getInt("${awalan}_juz", 1),
            qoriId = prefs.getString("${awalan}_qori", "") ?: "",
            posisiMs = prefs.getInt("${awalan}_posisi_ms", 0)
        )
    }

    fun teks(context: Context): PosisiTerakhir? = baca(context, "teks")

    fun audio(context: Context): PosisiTerakhir? = baca(context, "audio")
}
