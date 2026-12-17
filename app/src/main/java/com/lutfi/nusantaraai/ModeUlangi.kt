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
     * Setiap tempat punya menu ulanginya sendiri-sendiri, persis
     * koreksi Lutfi 17 Des 2026:
     * - Audio per ayat (TEKS, teks per ayat): pengulangan hanya
     *   dua, ulangi ayat ini dan ulangi surat ini. Tidak ada
     *   ulangi juz di situ, karena juz berkelompok sendiri,
     *   beda pengulangan dan beda tampilannya.
     * - Putar per juz (JUZ): baru ada ulangi ayat ini dan
     *   ulangi juz ini. Tidak ada ulangi surat di situ.
     * - Putar per surat / full surah (FULL): ulangi surat ini
     *   saja, tidak ada ayat, tidak ada juz.
     * Putar semua tampil di ketiga tempat itu karena ketiganya
     * memutar daftar Al-Qur'an yang sama dari Al-Fatihah sampai
     * An-Nas lalu mengulang; putar normal berarti selesai di
     * An-Nas dan tidak lanjut.
     */
    fun pilihan(modePemutar: String): List<ModeUlangi> = when (modePemutar) {
        "FULL" -> listOf(ModeUlangi.NORMAL, ModeUlangi.SURAT, ModeUlangi.SEMUA)
        "JUZ" -> listOf(
            ModeUlangi.NORMAL, ModeUlangi.AYAT, ModeUlangi.JUZ, ModeUlangi.SEMUA
        )
        else -> listOf(
            ModeUlangi.NORMAL, ModeUlangi.AYAT, ModeUlangi.SURAT, ModeUlangi.SEMUA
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

// Menu ulangi persis per tempat (v1.0.41, koreksi Lutfi 17 Des 2026).
