package com.lutfi.nusantaraai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * Bukti transisi menu ulangi/putar semua di kedua konteks:
 * Al-Qur'an per ayat (TEKS/JUZ) dan Audio Al-Qur'an surat penuh (FULL).
 */
class ModeUlangiTest {

    private fun daftarPerAyat(): List<TrekQuran> =
        DataQuran.ambilDataSurah().flatMap { s ->
            (1..s.jumlahAyat).map { a -> TrekQuran(s.nomor, a, LogikaUlangi.juzDari(s.nomor, a)) }
        }

    private fun daftarSuratPenuh(): List<TrekQuran> =
        DataQuran.ambilDataSurah().map { TrekQuran(it.nomor, 0, LogikaUlangi.juzDari(it.nomor, 1)) }

    @Test fun pilihanKontekstualDanLabelnya() {
        assertEquals(
            listOf(
                "Putar normal, tanpa mengulang", "Ulangi ayat ini",
                "Ulangi surat ini", "Ulangi juz ini", "Putar semua"
            ),
            LogikaUlangi.pilihan("TEKS").map { it.label }
        )
        assertEquals(
            LogikaUlangi.pilihan("TEKS").map { it.label },
            LogikaUlangi.pilihan("JUZ").map { it.label }
        )
        // Audio Al-Qur'an hanya surat penuh: tidak ada ayat,
        // tidak ada juz. Hanya ulangi surat, putar semua, normal.
        assertEquals(
            listOf(
                "Putar normal, tanpa mengulang", "Ulangi surat ini",
                "Putar semua"
            ),
            LogikaUlangi.pilihan("FULL").map { it.label }
        )
    }

    @Test fun tiapTempatMenuUlangiSendiriSendiri() {
        // Kunci simpanan terpisah per tempat, tidak jadi satu.
        assertEquals("mode_ulangi_quran", LogikaUlangi.kunciSimpan("TEKS"))
        assertEquals("mode_ulangi_juz", LogikaUlangi.kunciSimpan("JUZ"))
        assertEquals("mode_ulangi_audio", LogikaUlangi.kunciSimpan("FULL"))
        // Pilihan ayat/juz dari menu Al-Qur'an tidak berlaku di
        // Audio surat penuh: kembali normal, bukan mengulang juz.
        assertEquals(ModeUlangi.NORMAL, LogikaUlangi.yangBerlaku("FULL", ModeUlangi.JUZ))
        assertEquals(ModeUlangi.NORMAL, LogikaUlangi.yangBerlaku("FULL", ModeUlangi.AYAT))
        assertEquals(ModeUlangi.SURAT, LogikaUlangi.yangBerlaku("FULL", ModeUlangi.SURAT))
        assertEquals(ModeUlangi.JUZ, LogikaUlangi.yangBerlaku("TEKS", ModeUlangi.JUZ))
        assertEquals(ModeUlangi.AYAT, LogikaUlangi.yangBerlaku("JUZ", ModeUlangi.AYAT))
        // Label dialog persis, yang aktif terbaca dipilih sekali.
        assertEquals(
            listOf(
                "Putar normal, tanpa mengulang", "Ulangi ayat ini, dipilih",
                "Ulangi surat ini", "Ulangi juz ini", "Putar semua"
            ),
            LogikaUlangi.labelPilihan("TEKS", ModeUlangi.AYAT)
        )
        assertEquals(
            listOf(
                "Putar normal, tanpa mengulang", "Ulangi surat ini",
                "Putar semua, dipilih"
            ),
            LogikaUlangi.labelPilihan("FULL", ModeUlangi.SEMUA)
        )
    }

    @Test fun ulangiAyatMengulangAyatYangSama() {
        val daftar = daftarPerAyat()
        val indeks = daftar.indexOf(TrekQuran(36, 58, LogikaUlangi.juzDari(36, 58)))
        assertEquals(indeks, LogikaUlangi.indeksBerikutnya(ModeUlangi.AYAT, daftar, indeks))
        // Ayat terakhir An-Nas pun diulang, bukan berhenti.
        assertEquals(
            daftar.lastIndex,
            LogikaUlangi.indeksBerikutnya(ModeUlangi.AYAT, daftar, daftar.lastIndex)
        )
    }

    @Test fun ulangiSuratKembaliKeAwalSuratItu() {
        val daftar = daftarPerAyat()
        val akhirFatihah = daftar.indexOf(TrekQuran(1, 7, 1))
        assertEquals(0, LogikaUlangi.indeksBerikutnya(ModeUlangi.SURAT, daftar, akhirFatihah))
        // Di tengah surat lanjut ke ayat berikutnya.
        assertEquals(
            akhirFatihah,
            LogikaUlangi.indeksBerikutnya(ModeUlangi.SURAT, daftar, akhirFatihah - 1)
        )
        // Surat penuh: berkas surat yang sama diulang.
        val penuh = daftarSuratPenuh()
        assertEquals(113, LogikaUlangi.indeksBerikutnya(ModeUlangi.SURAT, penuh, 113))
        assertEquals(35, LogikaUlangi.indeksBerikutnya(ModeUlangi.SURAT, penuh, 35))
    }

    @Test fun ulangiJuzKembaliKeAwalJuzItu() {
        val daftar = daftarPerAyat()
        // Akhir juz 30 (An-Nas ayat 6) kembali ke awal juz 30 (An-Naba ayat 1).
        val awalJuz30 = daftar.indexOfFirst { it.juz == 30 }
        assertEquals(TrekQuran(78, 1, 30), daftar[awalJuz30])
        assertEquals(
            awalJuz30,
            LogikaUlangi.indeksBerikutnya(ModeUlangi.JUZ, daftar, daftar.lastIndex)
        )
        // Akhir juz 1 (Al-Baqarah ayat 141) kembali ke Al-Fatihah ayat 1.
        val akhirJuz1 = daftar.indexOf(TrekQuran(2, 141, 1))
        assertEquals(0, LogikaUlangi.indeksBerikutnya(ModeUlangi.JUZ, daftar, akhirJuz1))
        // Audio surat penuh tidak punya pilihan ulangi juz sama
        // sekali, jadi transisi juz tidak pernah dipakai di sana.
        assertEquals(false, ModeUlangi.JUZ in LogikaUlangi.pilihan("FULL"))
        assertEquals(false, ModeUlangi.AYAT in LogikaUlangi.pilihan("FULL"))
    }

    @Test fun putarSemuaBerputarTerus() {
        val daftar = daftarPerAyat()
        // Sesudah An-Nas ayat 6 kembali ke Al-Fatihah ayat 1.
        assertEquals(TrekQuran(114, 6, 30), daftar.last())
        assertEquals(0, LogikaUlangi.indeksBerikutnya(ModeUlangi.SEMUA, daftar, daftar.lastIndex))
        assertEquals(TrekQuran(1, 1, 1), daftar[0])
        // Di tengah lanjut seperti biasa, melewati batas surat dan juz.
        val akhirFatihah = daftar.indexOf(TrekQuran(1, 7, 1))
        assertEquals(
            akhirFatihah + 1,
            LogikaUlangi.indeksBerikutnya(ModeUlangi.SEMUA, daftar, akhirFatihah)
        )
        // Surat penuh: sesudah An-Nas kembali ke Al-Fatihah.
        val penuh = daftarSuratPenuh()
        assertEquals(0, LogikaUlangi.indeksBerikutnya(ModeUlangi.SEMUA, penuh, 113))
        assertEquals(114, penuh[113].surat)
        assertEquals(1, penuh[0].surat)
    }

    @Test fun putarNormalBerhentiDiAkhir() {
        val daftar = daftarPerAyat()
        assertNull(LogikaUlangi.indeksBerikutnya(ModeUlangi.NORMAL, daftar, daftar.lastIndex))
        assertEquals(1, LogikaUlangi.indeksBerikutnya(ModeUlangi.NORMAL, daftar, 0))
        val penuh = daftarSuratPenuh()
        assertNull(LogikaUlangi.indeksBerikutnya(ModeUlangi.NORMAL, penuh, 113))
    }

    @Test fun juzDariBenarDiBatasBatasnya() {
        assertEquals(1, LogikaUlangi.juzDari(1, 1))
        assertEquals(1, LogikaUlangi.juzDari(2, 141))
        assertEquals(2, LogikaUlangi.juzDari(2, 142))
        assertEquals(30, LogikaUlangi.juzDari(78, 1))
        assertEquals(30, LogikaUlangi.juzDari(114, 6))
    }
}
