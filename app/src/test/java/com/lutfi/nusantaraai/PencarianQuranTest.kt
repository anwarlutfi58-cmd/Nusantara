package com.lutfi.nusantaraai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Bukti pencarian sendiri-sendiri per mode (perintah Lutfi
 * 18 Des 2026, paket update bulanan): per ayat berdasarkan ayat
 * ("ayat kursi" langsung muncul, ketuk langsung bunyi), per
 * surat pencariannya sendiri, per juz pencariannya sendiri.
 * Tiap mode menerima nama maupun angka sesuai modenya:
 * per surat "01" = Al-Fatihah, per ayat "001" = ayat 1,
 * per juz "1" = juz 1 dan "2" = juz 2.
 */
class PencarianQuranTest {

    @Test fun ayatKursiDitemukanPerAyat() {
        for (kata in listOf("ayat kursi", "Ayat Kursi", "AYAT KURSI")) {
            val hasil = PencarianQuran.cariAyat(kata)
            assertTrue(kata, hasil.isNotEmpty())
            assertEquals(2, hasil[0].nomorSurah)
            assertEquals(255, hasil[0].ayat)
            assertEquals("Al-Baqarah", hasil[0].namaSurah)
        }
    }

    @Test fun namaSuratDanNomorAyatDitemukan() {
        for (kata in listOf(
            "al-baqarah 255", "Al Baqarah ayat 255", "baqarah 255",
            "surat al-baqarah ayat 255"
        )) {
            val hasil = PencarianQuran.cariAyat(kata)
            assertTrue(kata, hasil.any { it.nomorSurah == 2 && it.ayat == 255 })
        }
        // Apostrof dan tanda hubung tidak menghalangi.
        assertTrue(
            PencarianQuran.cariAyat("ali imran 1")
                .any { it.nomorSurah == 3 && it.ayat == 1 }
        )
        assertTrue(
            PencarianQuran.cariAyat("al-kahf 10")
                .any { it.nomorSurah == 18 && it.ayat == 10 }
        )
    }

    @Test fun angkaPerAyatBerartiNomorAyat() {
        // Menulis 001 di mode per ayat berarti ayat 1.
        val hasil = PencarianQuran.cariAyat("001")
        assertTrue(hasil.isNotEmpty())
        assertEquals(1, hasil[0].nomorSurah)
        assertEquals("Al-Fatihah", hasil[0].namaSurah)
        assertEquals(1, hasil[0].ayat)
        assertTrue(hasil.all { it.ayat == 1 })
        // Angka ayat besar hanya surat yang memilikinya.
        val hasil255 = PencarianQuran.cariAyat("255")
        assertTrue(hasil255.any { it.nomorSurah == 2 && it.ayat == 255 })
        assertTrue(hasil255.all { it.ayat == 255 })
    }

    @Test fun ketukAyatKursiMulaiDiAyatItu() {
        // Indeks trek ayat kursi di daftar putar per ayat, dan
        // judul trek pada indeks itu memang Al-Baqarah Ayat 255,
        // jadi ketuk hasil pencarian langsung bunyi di ayat itu.
        val indeks = PencarianQuran.indeksMulaiAyat(2, 255)
        assertEquals(7 + 254, indeks)
        val judulTrek = DataQuran.ambilDataSurah().flatMap { s ->
            (1..s.jumlahAyat).map { a -> "${s.nama} Ayat $a" }
        }
        assertEquals("Al-Baqarah Ayat 255", judulTrek[indeks])
        assertEquals(0, PencarianQuran.indeksMulaiAyat(1, 1))
    }

    @Test fun angkaDanNamaPerSurat() {
        // Menulis 01 di mode per surat berarti Al-Fatihah.
        val hasil01 = PencarianQuran.cariSurat("01")
        assertEquals(1, hasil01.size)
        assertEquals("Al-Fatihah", hasil01[0].surah.nama)
        assertEquals(36, PencarianQuran.cariSurat("36")[0].surah.nomor)
        assertEquals("Yasin", PencarianQuran.cariSurat("yasin")[0].surah.nama)
        assertTrue(
            PencarianQuran.cariSurat("al-kahf").any { it.surah.nomor == 18 }
        )
        assertTrue(
            PencarianQuran.cariSurat("kahf").any { it.surah.nomor == 18 }
        )
    }

    @Test fun angkaDanNamaPerJuz() {
        // Menulis 1 berarti juz 1, 2 berarti juz 2.
        assertEquals(listOf(1), PencarianQuran.cariJuz("1").map { it.nomor })
        assertEquals(listOf(2), PencarianQuran.cariJuz("2").map { it.nomor })
        assertEquals(listOf(30), PencarianQuran.cariJuz("juz 30").map { it.nomor })
        assertEquals(listOf(30), PencarianQuran.cariJuz("amma").map { it.nomor })
        // Nama surat awal juz dari data batas juz aplikasi.
        assertTrue(PencarianQuran.cariJuz("an naba").any { it.nomor == 30 })
        assertTrue(PencarianQuran.cariJuz("al fatihah").any { it.nomor == 1 })
    }

    @Test fun tiapModeHanyaIsiModenya() {
        // Pencarian ayat terkenal tidak muncul di mode surat/juz,
        // pencarian juz tidak muncul di mode ayat.
        assertTrue(PencarianQuran.cariSurat("ayat kursi").isEmpty())
        assertTrue(PencarianQuran.cariJuz("ayat kursi").isEmpty())
        assertTrue(PencarianQuran.cariAyat("juz 30").isEmpty())
        // Hasil per ayat selalu ayat, per surat selalu surat,
        // per juz selalu juz 1..30.
        assertTrue(PencarianQuran.cariAyat("baqarah").all { it.ayat >= 1 })
        assertTrue(PencarianQuran.cariJuz("2").all { it.nomor in 1..30 })
    }

    @Test fun tidakDitemukanJujurTidakCrash() {
        assertTrue(PencarianQuran.cariAyat("xyzqq").isEmpty())
        assertTrue(PencarianQuran.cariSurat("xyzqq").isEmpty())
        assertTrue(PencarianQuran.cariJuz("xyzqq").isEmpty())
        assertTrue(PencarianQuran.cariAyat("").isEmpty())
        assertTrue(PencarianQuran.cariSurat("").isEmpty())
        assertTrue(PencarianQuran.cariJuz("").isEmpty())
        // Ayat melebihi jumlah ayat suratnya: tidak ditemukan.
        assertTrue(PencarianQuran.cariAyat("al fatihah 99").isEmpty())
        assertTrue(PencarianQuran.cariJuz("31").isEmpty())
        assertTrue(PencarianQuran.cariSurat("115").isEmpty())
    }
}
