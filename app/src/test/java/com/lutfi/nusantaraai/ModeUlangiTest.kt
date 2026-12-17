package com.lutfi.nusantaraai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * Bukti menu ulangi persis per tempat (koreksi Lutfi 17 Des 2026):
 * per ayat (TEKS) hanya ulangi ayat dan surat, tanpa juz;
 * per juz (JUZ) ulangi ayat dan juz; surat penuh (FULL) hanya
 * ulangi surat. Putar semua dan putar normal di ketiga tempat.
 */
class ModeUlangiTest {

    private fun daftarPerAyat(): List<TrekQuran> =
        DataQuran.ambilDataSurah().flatMap { s ->
            (1..s.jumlahAyat).map { a -> TrekQuran(s.nomor, a, LogikaUlangi.juzDari(s.nomor, a)) }
        }

    private fun daftarSuratPenuh(): List<TrekQuran> =
        DataQuran.ambilDataSurah().map { TrekQuran(it.nomor, 0, LogikaUlangi.juzDari(it.nomor, 1)) }

    @Test fun pilihanKontekstualDanLabelnya() {
        // Audio per ayat: pengulangan hanya dua, ulangi ayat ini
        // dan ulangi surat ini. Tidak ada ulangi juz di situ.
        assertEquals(
            listOf(
                "Putar normal, tanpa mengulang", "Ulangi ayat ini",
                "Ulangi surat ini", "Putar semua"
            ),
            LogikaUlangi.pilihan("TEKS").map { it.label }
        )
        assertEquals(false, ModeUlangi.JUZ in LogikaUlangi.pilihan("TEKS"))
        // Putar per juz: baru ada ulangi ayat ini dan ulangi juz
        // ini. Tidak ada ulangi surat di situ.
        assertEquals(
            listOf(
                "Putar normal, tanpa mengulang", "Ulangi ayat ini",
                "Ulangi juz ini", "Putar semua"
            ),
            LogikaUlangi.pilihan("JUZ").map { it.label }
        )
        assertEquals(false, ModeUlangi.SURAT in LogikaUlangi.pilihan("JUZ"))
        // Putar full surah: ulangi surat ini saja, tidak ada
        // ayat, tidak ada juz.
        assertEquals(
            listOf(
                "Putar normal, tanpa mengulang", "Ulangi surat ini",
                "Putar semua"
            ),
            LogikaUlangi.pilihan("FULL").map { it.label }
        )
        assertEquals(false, ModeUlangi.AYAT in LogikaUlangi.pilihan("FULL"))
        assertEquals(false, ModeUlangi.JUZ in LogikaUlangi.pilihan("FULL"))
    }

    @Test fun tiapTempatMenuUlangiSendiriSendiri() {
        // Kunci simpanan terpisah per tempat, tidak jadi satu.
        assertEquals("mode_ulangi_quran", LogikaUlangi.kunciSimpan("TEKS"))
        assertEquals("mode_ulangi_juz", LogikaUlangi.kunciSimpan("JUZ"))
        assertEquals("mode_ulangi_audio", LogikaUlangi.kunciSimpan("FULL"))
        // Pilihan tersimpan yang tidak berlaku di tempat itu
        // kembali normal di sana: ulangi juz tidak berlaku di
        // tempat per ayat, ulangi surat tidak berlaku di tempat
        // per juz, ayat/juz tidak berlaku di surat penuh.
        assertEquals(ModeUlangi.NORMAL, LogikaUlangi.yangBerlaku("TEKS", ModeUlangi.JUZ))
        assertEquals(ModeUlangi.NORMAL, LogikaUlangi.yangBerlaku("JUZ", ModeUlangi.SURAT))
        assertEquals(ModeUlangi.NORMAL, LogikaUlangi.yangBerlaku("FULL", ModeUlangi.JUZ))
        assertEquals(ModeUlangi.NORMAL, LogikaUlangi.yangBerlaku("FULL", ModeUlangi.AYAT))
        assertEquals(ModeUlangi.SURAT, LogikaUlangi.yangBerlaku("TEKS", ModeUlangi.SURAT))
        assertEquals(ModeUlangi.JUZ, LogikaUlangi.yangBerlaku("JUZ", ModeUlangi.JUZ))
        assertEquals(ModeUlangi.AYAT, LogikaUlangi.yangBerlaku("TEKS", ModeUlangi.AYAT))
        assertEquals(ModeUlangi.AYAT, LogikaUlangi.yangBerlaku("JUZ", ModeUlangi.AYAT))
        assertEquals(ModeUlangi.SURAT, LogikaUlangi.yangBerlaku("FULL", ModeUlangi.SURAT))
        // Label dialog persis, yang aktif terbaca dipilih sekali.
        assertEquals(
            listOf(
                "Putar normal, tanpa mengulang", "Ulangi ayat ini, dipilih",
                "Ulangi surat ini", "Putar semua"
            ),
            LogikaUlangi.labelPilihan("TEKS", ModeUlangi.AYAT)
        )
        assertEquals(
            listOf(
                "Putar normal, tanpa mengulang", "Ulangi ayat ini",
                "Ulangi juz ini, dipilih", "Putar semua"
            ),
            LogikaUlangi.labelPilihan("JUZ", ModeUlangi.JUZ)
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
        // Ulangi juz hanya ada di tempat per juz; tempat per ayat
        // dan surat penuh tidak punya pilihan itu sama sekali.
        assertEquals(false, ModeUlangi.JUZ in LogikaUlangi.pilihan("TEKS"))
        assertEquals(false, ModeUlangi.JUZ in LogikaUlangi.pilihan("FULL"))
        assertEquals(true, ModeUlangi.JUZ in LogikaUlangi.pilihan("JUZ"))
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
