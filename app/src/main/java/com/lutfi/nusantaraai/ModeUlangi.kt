package com.lutfi.nusantaraai

/** Pilihan ulangi pada pemutar Al-Qur'an dan Audio Al-Qur'an. */
enum class ModeUlangi(val label: String) {
    NORMAL("Putar normal, tanpa mengulang"),
    AYAT("Ulangi ayat ini"),
    SURAT("Ulangi surat ini"),
    JUZ("Ulangi juz ini"),
    SEMUA("Putar semua")
}

/** Keterangan satu trek: surat, ayat (0 bila berkas surat penuh), juz. */
data class TrekQuran(val surat: Int, val ayat: Int, val juz: Int)

object LogikaUlangi {

    /**
     * Setiap tempat punya menu ulanginya sendiri-sendiri.
     * Menu Al-Qur'an (TEKS per ayat dan JUZ) punya ayat dan juz,
     * jadi pilihannya ulangi ayat, ulangi surat, ulangi juz,
     * putar semua, dan putar normal tanpa mengulang.
     * Audio Al-Qur'an (FULL) hanya surat penuh: tidak ada ayat,
     * tidak ada juz, jadi pilihannya HANYA ulangi surat ini,
     * putar semua, atau putar normal tanpa mengulang.
     */
    fun pilihan(modePemutar: String): List<ModeUlangi> =
        if (modePemutar == "FULL") {
            listOf(ModeUlangi.NORMAL, ModeUlangi.SURAT, ModeUlangi.SEMUA)
        } else {
            listOf(
                ModeUlangi.NORMAL, ModeUlangi.AYAT, ModeUlangi.SURAT,
                ModeUlangi.JUZ, ModeUlangi.SEMUA
            )
        }

    /** Kunci simpanan terpisah per tempat, tidak jadi satu. */
    fun kunciSimpan(modePemutar: String): String = when (modePemutar) {
        "FULL" -> "mode_ulangi_audio"
        "JUZ" -> "mode_ulangi_juz"
        else -> "mode_ulangi_quran"
    }

    /** Pilihan tersimpan yang tidak berlaku di tempat ini jadi normal. */
    fun yangBerlaku(modePemutar: String, mode: ModeUlangi): ModeUlangi =
        if (mode in pilihan(modePemutar)) mode else ModeUlangi.NORMAL

    /** Label dialog menu ulangi; yang aktif terbaca ", dipilih" sekali. */
    fun labelPilihan(modePemutar: String, aktif: ModeUlangi): List<String> =
        pilihan(modePemutar).map {
            if (it == aktif) "${it.label}, dipilih" else it.label
        }

    /** Juz yang memuat surat dan ayat tertentu (1..30). */
    fun juzDari(surat: Int, ayat: Int): Int {
        DataQuran.DAFTAR_BATAS_JUZ.forEachIndexed { i, b ->
            val sesudahAwal = surat > b.s || (surat == b.s && ayat >= b.a)
            val sebelumAkhir = surat < b.sEnd || (surat == b.sEnd && ayat <= b.aEnd)
            if (sesudahAwal && sebelumAkhir) return i + 1
        }
        return 30
    }

    /**
     * Indeks trek berikutnya sesudah trek sekarang selesai diputar,
     * atau null bila pemutaran harus berhenti.
     * - NORMAL: lanjut ke trek berikutnya, berhenti di akhir.
     * - AYAT: ayat yang sama diulang terus.
     * - SURAT: di dalam surat yang sama lanjut; di akhir surat
     *   kembali ke awal surat itu.
     * - JUZ: di dalam juz yang sama lanjut; di akhir juz kembali
     *   ke awal juz itu.
     * - SEMUA: lanjut terus berputar; sesudah trek terakhir
     *   (An-Nas ayat 6 / surat An-Nas / juz 30) kembali ke trek
     *   pertama (Al-Fatihah / juz 1), begitu seterusnya.
     */
    fun indeksBerikutnya(
        mode: ModeUlangi,
        daftar: List<TrekQuran>,
        indeks: Int
    ): Int? {
        if (daftar.isEmpty() || indeks !in daftar.indices) return null
        val sekarang = daftar[indeks]
        val berikutnya = daftar.getOrNull(indeks + 1)
        return when (mode) {
            ModeUlangi.NORMAL -> if (berikutnya != null) indeks + 1 else null
            ModeUlangi.AYAT -> indeks
            ModeUlangi.SURAT ->
                if (berikutnya != null && berikutnya.surat == sekarang.surat) indeks + 1
                else daftar.indexOfFirst { it.surat == sekarang.surat }
            ModeUlangi.JUZ ->
                if (berikutnya != null && berikutnya.juz == sekarang.juz) indeks + 1
                else daftar.indexOfFirst { it.juz == sekarang.juz }
            ModeUlangi.SEMUA -> if (berikutnya != null) indeks + 1 else 0
        }
    }
}

// Menu ulangi sendiri-sendiri per tempat (v1.0.40).
