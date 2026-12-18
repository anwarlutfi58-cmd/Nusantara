package com.lutfi.nusantaraai

/**
 * Pencarian sendiri-sendiri per mode (perintah Lutfi 18 Des 2026):
 * mode per ayat pencariannya berdasarkan ayat, mode per surat
 * pencariannya surat, mode per juz pencariannya juz. Isi hasil
 * pencarian tiap mode hanya isi mode itu sendiri. Ketuk hasil
 * langsung memutar. Logika murni tanpa Android supaya bisa diuji
 * otomatis; data surat dan batas juz diambil dari DataQuran
 * aplikasi sendiri, tidak mengarang data baru.
 */
object PencarianQuran {

    data class HasilAyat(
        val label: String,
        val nomorSurah: Int,
        val namaSurah: String,
        val ayat: Int
    )

    data class HasilSurat(val label: String, val surah: ModelSurah)

    data class HasilJuz(val label: String, val nomor: Int)

    /**
     * Nama ayat terkenal yang datanya pasti. Hanya yang benar-benar
     * dikenal luas dan tidak ambigu yang dimasukkan.
     */
    private data class AyatTerkenal(
        val namaCari: String,
        val label: String,
        val nomorSurah: Int,
        val ayat: Int
    )

    private val AYAT_TERKENAL = listOf(
        AyatTerkenal("ayat kursi", "Ayat Kursi, Al-Baqarah ayat 255", 2, 255),
        AyatTerkenal("ayat seribu dinar", "Ayat Seribu Dinar, At-Talaq ayat 2", 65, 2),
        AyatTerkenal("ayat puasa", "Ayat tentang puasa, Al-Baqarah ayat 183", 2, 183),
        AyatTerkenal("ayat tentang puasa", "Ayat tentang puasa, Al-Baqarah ayat 183", 2, 183),
        AyatTerkenal(
            "dua ayat terakhir al baqarah",
            "Dua ayat terakhir Al-Baqarah, mulai ayat 285", 2, 285
        ),
        AyatTerkenal("wahyu pertama", "Wahyu pertama, Al-'Alaq ayat 1", 96, 1),
        AyatTerkenal("ayat pertama turun", "Wahyu pertama, Al-'Alaq ayat 1", 96, 1)
    )

    /** Huruf kecil, tanda hubung/apostrof dibuang, spasi dirapikan. */
    fun normalisasi(teks: String): String =
        teks.lowercase()
            .replace(Regex("[^a-z0-9 ]"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()

    private fun tanpaAwalan(namaNormal: String): String {
        for (awalan in listOf("al ", "asy ", "as ", "an ", "at ", "ar ", "az ", "ad ")) {
            if (namaNormal.startsWith(awalan)) return namaNormal.removePrefix(awalan)
        }
        return namaNormal
    }

    /** Nama surat cocok bila kata cari ada di nama, dengan atau tanpa awalan Al-/Asy-/dst. */
    private fun namaCocok(kataCari: String, namaSurah: String): Boolean {
        if (kataCari.isBlank()) return false
        val nama = normalisasi(namaSurah)
        val inti = tanpaAwalan(nama)
        return nama.contains(kataCari) || inti.contains(kataCari) ||
            kataCari.contains(inti)
    }

    /**
     * Cari per ayat: nama ayat terkenal ("ayat kursi"), atau nama
     * surat + nomor ayat ("al-baqarah 255", "baqarah ayat 255").
     * Nama surat saja membuka ayat pertamanya.
     */
    fun cariAyat(
        kataCari: String,
        daftarSurah: List<ModelSurah> = DataQuran.ambilDataSurah()
    ): List<HasilAyat> {
        val q = normalisasi(kataCari)
        if (q.isBlank()) return emptyList()
        val hasil = LinkedHashMap<String, HasilAyat>()

        // Angka saja di mode per ayat berarti nomor ayat
        // (tambahan Lutfi 18 Des 2026): menulis 001 berarti
        // ayat 1. Hasilnya ayat bernomor itu di tiap surat yang
        // memilikinya, urut dari Al-Fatihah; ketuk langsung bunyi.
        if (q.all { it.isDigit() }) {
            val ayat = q.toIntOrNull() ?: return emptyList()
            if (ayat < 1) return emptyList()
            return daftarSurah.filter { ayat <= it.jumlahAyat }.map { surah ->
                HasilAyat("${surah.nama} ayat $ayat", surah.nomor, surah.nama, ayat)
            }
        }

        for (terkenal in AYAT_TERKENAL) {
            if (q.contains(terkenal.namaCari) ||
                (q.length >= 4 && terkenal.namaCari.contains(q))
            ) {
                val surah = daftarSurah.firstOrNull { it.nomor == terkenal.nomorSurah }
                if (surah != null) {
                    hasil["${terkenal.nomorSurah}-${terkenal.ayat}"] = HasilAyat(
                        terkenal.label, terkenal.nomorSurah, surah.nama, terkenal.ayat
                    )
                }
            }
        }

        val nomorAyat = Regex("ayat\\s*(\\d+)").find(q)?.groupValues?.get(1)?.toIntOrNull()
            ?: Regex("(\\d+)\\s*$").find(q)?.groupValues?.get(1)?.toIntOrNull()
        val bagianNama = q
            .replace(Regex("ayat\\s*\\d+"), " ")
            .replace(Regex("\\d+\\s*$"), " ")
            .replace(Regex("\\b(surat|surah|ayat)\\b"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
        if (bagianNama.isNotBlank()) {
            for (surah in daftarSurah) {
                if (!namaCocok(bagianNama, surah.nama)) continue
                val ayat = nomorAyat ?: 1
                if (ayat in 1..surah.jumlahAyat) {
                    hasil.putIfAbsent(
                        "${surah.nomor}-$ayat",
                        HasilAyat("${surah.nama} ayat $ayat", surah.nomor, surah.nama, ayat)
                    )
                }
            }
        }
        return hasil.values.toList()
    }

    /** Cari per surat: nama surat atau nomor surat. */
    fun cariSurat(
        kataCari: String,
        daftarSurah: List<ModelSurah> = DataQuran.ambilDataSurah()
    ): List<HasilSurat> {
        val q = normalisasi(kataCari)
        if (q.isBlank()) return emptyList()
        val bagianNama = q
            .replace(Regex("\\b(surat|surah)\\b"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
        val nomor = bagianNama.toIntOrNull()
        return daftarSurah.filter { surah ->
            (nomor != null && surah.nomor == nomor) ||
                (nomor == null && namaCocok(bagianNama, surah.nama))
        }.map { surah ->
            HasilSurat("${surah.nomor}. ${surah.nama}, ${surah.jumlahAyat} ayat", surah)
        }
    }

    /**
     * Cari per juz: nomor juz ("juz 30", "30"), Juz Amma, atau nama
     * surat awal juz dari data batas juz aplikasi sendiri.
     */
    fun cariJuz(
        kataCari: String,
        daftarSurah: List<ModelSurah> = DataQuran.ambilDataSurah(),
        daftarBatas: List<BatasJuz> = DataQuran.DAFTAR_BATAS_JUZ
    ): List<HasilJuz> {
        val q = normalisasi(kataCari)
        if (q.isBlank()) return emptyList()
        val nomor = Regex("\\d+").find(q)?.value?.toIntOrNull()
            ?: if (q.contains("amma")) 30 else null
        val bagianNama = q
            .replace(Regex("\\b(juz|amma)\\b"), " ")
            .replace(Regex("\\d+"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
        val hasil = mutableListOf<HasilJuz>()
        for ((indeks, batas) in daftarBatas.withIndex()) {
            val nomorJuz = indeks + 1
            val surahAwal = daftarSurah.firstOrNull { it.nomor == batas.s } ?: continue
            val cocokNomor = nomor != null && nomorJuz == nomor
            val cocokNama = nomor == null && bagianNama.isNotBlank() &&
                namaCocok(bagianNama, surahAwal.nama)
            if (cocokNomor || cocokNama) {
                val sebutan = if (nomorJuz == 30) "Juz 30 (Juz Amma)" else "Juz $nomorJuz"
                hasil.add(
                    HasilJuz(
                        "$sebutan, mulai ${surahAwal.nama} ayat ${batas.a}",
                        nomorJuz
                    )
                )
            }
        }
        return hasil
    }

    /**
     * Indeks trek per ayat untuk surat+ayat tertentu di daftar
     * putar per ayat (Al-Fatihah ayat 1 = indeks 0). Dipakai
     * pemutar supaya ketuk hasil pencarian ayat langsung bunyi
     * di ayat itu, bukan dari awal surat.
     */
    fun indeksMulaiAyat(
        nomorSurah: Int,
        ayat: Int,
        daftarSurah: List<ModelSurah> = DataQuran.ambilDataSurah()
    ): Int {
        var indeks = 0
        for (surah in daftarSurah) {
            if (surah.nomor < nomorSurah) {
                indeks += surah.jumlahAyat
            } else if (surah.nomor == nomorSurah) {
                indeks += (ayat - 1).coerceIn(0, surah.jumlahAyat - 1)
                break
            }
        }
        return indeks
    }
}
