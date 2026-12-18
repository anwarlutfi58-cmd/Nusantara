package com.lutfi.nusantaraai

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Button
import android.widget.GridLayout
import android.widget.LinearLayout
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Bukti Favorit dan Terakhir Kali Didengar (perintah Lutfi
 * 18 Des 2026, paket bulanan sekitar 17 Jan 2027):
 * - Favorit berdasarkan tempatnya: ayat, surat utuh, juz.
 *   Ketuk lagi membatalkan, tidak pernah dobel.
 * - Menu Favorit di Beranda sebelah menu Al-Qur'an, urutan
 *   elemennya tepat sesudah Al-Qur'an.
 * - Terakhir Kali Didengar dua mode terpisah: teks mencatat
 *   surat dan ayat, audio mencatat surat/juz dan posisinya,
 *   keduanya tidak saling menimpa, labelnya menyebut sampai
 *   mana untuk diputar langsung dari sana.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class)
class FavoritTerakhirTest {

    private val konteks: android.content.Context
        get() = ApplicationProvider.getApplicationContext()

    @Test fun favoritAyatTersimpanDanMunculDiDaftarAyat() {
        assertTrue(PenyimpananFavorit.alihkanAyat(konteks, 2, 255))
        assertTrue(PenyimpananFavorit.ayatFavorit(konteks, 2, 255))
        assertEquals(
            listOf(FavoritAyat(2, 255)),
            PenyimpananFavorit.daftarAyat(konteks)
        )
        assertEquals(
            "Al-Baqarah ayat 255",
            LogikaFavorit.labelAyat(FavoritAyat(2, 255))
        )
    }

    @Test fun favoritSuratMenyimpanSuratUtuh() {
        // Ketuk surat Al-Fatihah: semua ayatnya tersimpan sebagai
        // satu favorit surat, bukan tujuh favorit ayat.
        assertTrue(PenyimpananFavorit.alihkanSurat(konteks, 1))
        assertEquals(listOf(1), PenyimpananFavorit.daftarSurat(konteks))
        assertTrue(PenyimpananFavorit.daftarAyat(konteks).isEmpty())
        assertEquals("Surat Al-Fatihah", LogikaFavorit.labelSurat(1))
    }

    @Test fun favoritJuzTersimpan() {
        assertTrue(PenyimpananFavorit.alihkanJuz(konteks, 30))
        assertEquals(listOf(30), PenyimpananFavorit.daftarJuz(konteks))
        assertEquals("Juz 30", LogikaFavorit.labelJuz(30))
    }

    @Test fun ketukLagiMembatalkanFavorit() {
        PenyimpananFavorit.alihkanAyat(konteks, 36, 1)
        assertFalse(PenyimpananFavorit.alihkanAyat(konteks, 36, 1))
        assertTrue(PenyimpananFavorit.daftarAyat(konteks).isEmpty())

        PenyimpananFavorit.alihkanSurat(konteks, 36)
        assertFalse(PenyimpananFavorit.alihkanSurat(konteks, 36))
        assertTrue(PenyimpananFavorit.daftarSurat(konteks).isEmpty())

        PenyimpananFavorit.alihkanJuz(konteks, 1)
        assertFalse(PenyimpananFavorit.alihkanJuz(konteks, 1))
        assertTrue(PenyimpananFavorit.daftarJuz(konteks).isEmpty())
    }

    @Test fun favoritTidakDobel() {
        // Himpunan simpanan: kunci yang sama tidak pernah ganda,
        // urutan daftar selalu urut surat lalu ayat.
        var simpanan = emptySet<String>()
        simpanan = LogikaFavorit.alihkan(simpanan, "2:255").first
        simpanan = simpanan + "2:255" + "1:1" + "2:255"
        assertEquals(
            listOf(FavoritAyat(1, 1), FavoritAyat(2, 255)),
            LogikaFavorit.uraiAyat(simpanan)
        )
        assertEquals(
            listOf(1, 36),
            LogikaFavorit.uraiNomor(setOf("36", "1", "36", "999", "x"), 114)
        )
    }

    @Test fun menuFavoritDiBerandaSebelahQuran() {
        val konteksTema = konteks
        konteksTema.setTheme(R.style.Theme_NusantaraAI)
        val tampilan = LayoutInflater.from(konteksTema)
            .inflate(R.layout.activity_main, null) as ViewGroup
        val grid = cariGrid(tampilan)
        val urutan = (0 until grid.childCount).map { grid.getChildAt(it).id }
        // Urutan elemen adalah urutan baca TalkBack: Favorit
        // tepat sesudah Al-Qur'an, lalu Terakhir Kali Didengar.
        assertEquals(
            urutan.indexOf(R.id.cardQuran) + 1,
            urutan.indexOf(R.id.cardFavorit)
        )
        assertEquals(
            urutan.indexOf(R.id.cardFavorit) + 1,
            urutan.indexOf(R.id.cardTerakhir)
        )
    }

    private fun cariGrid(induk: ViewGroup): GridLayout {
        for (i in 0 until induk.childCount) {
            val anak = induk.getChildAt(i)
            if (anak is GridLayout) return anak
            if (anak is ViewGroup) {
                try {
                    return cariGrid(anak)
                } catch (e: NoSuchElementException) {
                    // lanjut ke anak berikutnya
                }
            }
        }
        throw NoSuchElementException("GridLayout Beranda tidak ditemukan")
    }

    @Test fun terakhirTeksDanAudioTercatatTerpisah() {
        PenyimpananTerakhir.catat(
            konteks,
            PosisiTerakhir("TEKS", 2, 255, 3, "Alafasy_128kbps", 0)
        )
        PenyimpananTerakhir.catat(
            konteks,
            PosisiTerakhir(
                "FULL", 36, 0, 22, "Mishary_Rashid_Alafasy_128kbps", 45000
            )
        )

        val teks = PenyimpananTerakhir.teks(konteks)
        val audio = PenyimpananTerakhir.audio(konteks)
        assertEquals(2, teks?.surat)
        assertEquals(255, teks?.ayat)
        assertEquals(
            "Mode teks: sampai Al-Baqarah ayat 255", teks?.label()
        )
        assertEquals(36, audio?.surat)
        assertEquals(45000, audio?.posisiMs)
        assertEquals("Mode audio: sampai surat Yasin", audio?.label())

        // Mencatat teks lagi tidak menimpa catatan audio.
        PenyimpananTerakhir.catat(
            konteks,
            PosisiTerakhir("TEKS", 1, 7, 1, "Alafasy_128kbps", 0)
        )
        assertEquals(36, PenyimpananTerakhir.audio(konteks)?.surat)
        assertEquals(7, PenyimpananTerakhir.teks(konteks)?.ayat)
    }

    @Test fun terakhirAudioJuzMencatatSuratDanAyatDiDalamJuz() {
        PenyimpananTerakhir.catat(
            konteks,
            PosisiTerakhir("JUZ", 78, 5, 30, "Alafasy_128kbps", 0)
        )
        val audio = PenyimpananTerakhir.audio(konteks)
        assertEquals("JUZ", audio?.mode)
        assertEquals(30, audio?.juz)
        assertEquals(78, audio?.surat)
        assertEquals(5, audio?.ayat)
        assertEquals(
            "Mode audio: sampai juz 30, An-Naba' ayat 5",
            audio?.label()
        )
    }

    @Test fun posisiAudioDiperbaruiSelagiBerjalan() {
        PenyimpananTerakhir.catat(
            konteks,
            PosisiTerakhir(
                "FULL", 36, 0, 22, "Mishary_Rashid_Alafasy_128kbps", 0
            )
        )
        PenyimpananTerakhir.catatPosisiAudio(konteks, 123000)
        assertEquals(123000, PenyimpananTerakhir.audio(konteks)?.posisiMs)
        assertEquals(36, PenyimpananTerakhir.audio(konteks)?.surat)
    }

    @Test fun pilihanFavoritMunculPersisPerTempat() {
        // Rincian Lutfi 18 Des 2026 07.25 WIB: tombol Favorit
        // diketuk muncul pilihan ini, persis per tempatnya.
        assertEquals(
            listOf("Favorit surat ini", "Favorit ayat"),
            LogikaFavorit.pilihanFavorit("TEKS")
        )
        assertEquals(
            listOf("Favorit juz ini", "Favorit ayat"),
            LogikaFavorit.pilihanFavorit("JUZ")
        )
        assertEquals(
            listOf("Favorit surat ini"),
            LogikaFavorit.pilihanFavorit("FULL")
        )
    }

    @Test fun centangBeberapaAyatLaluSimpanTersimpanSemua() {
        // Centang ayat 1, 3, 5 Al-Fatihah lalu Simpan: ketiganya
        // tersimpan, yang tidak tercentang tidak ikut.
        PenyimpananFavorit.simpanPilihanAyatSurat(
            konteks, 1, setOf(1, 3, 5)
        )
        assertEquals(
            listOf(
                FavoritAyat(1, 1), FavoritAyat(1, 3), FavoritAyat(1, 5)
            ),
            PenyimpananFavorit.daftarAyat(konteks)
        )
        // Simpan lagi dengan centang berubah: daftar mengikuti
        // centang terakhir, favorit surat lain tidak disentuh.
        PenyimpananFavorit.alihkanAyat(konteks, 2, 255)
        PenyimpananFavorit.simpanPilihanAyatSurat(konteks, 1, setOf(2))
        assertEquals(
            listOf(FavoritAyat(1, 2), FavoritAyat(2, 255)),
            PenyimpananFavorit.daftarAyat(konteks)
        )
    }

    @Test fun centangAyatDiDalamJuzLaluSimpanTersimpanSemua() {
        val ayatJuz30 = LogikaFavorit.daftarAyatJuz(30)
        assertEquals(FavoritAyat(78, 1), ayatJuz30.first())
        assertEquals(FavoritAyat(114, 6), ayatJuz30.last())
        PenyimpananFavorit.simpanPilihanAyatJuz(
            konteks, 30,
            setOf(FavoritAyat(78, 1), FavoritAyat(112, 1))
        )
        assertEquals(
            listOf(FavoritAyat(78, 1), FavoritAyat(112, 1)),
            PenyimpananFavorit.daftarAyat(konteks)
        )
    }

    @Test fun tombolFavoritDiSebelahKembali() {
        // Favorit bukan menempel di sebelah tombol terjemahan:
        // di baris atas, sesudah toolbar yang memuat tombol
        // Kembali, di layar surat maupun pemutar.
        val konteksTema = konteks
        konteksTema.setTheme(R.style.Theme_NusantaraAI)
        for ((layout, idBaris, idToolbar) in listOf(
            Triple(R.layout.activity_surah, R.id.layoutAtasSurah, R.id.toolbarSurah),
            Triple(
                R.layout.activity_quran_player,
                R.id.layoutAtasPlayer, R.id.toolbarQuranPlayer
            )
        )) {
            val tampilan = LayoutInflater.from(konteksTema)
                .inflate(layout, null) as ViewGroup
            val barisAtas = tampilan.findViewById<LinearLayout>(idBaris)
            val urutan = (0 until barisAtas.childCount)
                .map { barisAtas.getChildAt(it).id }
            assertEquals(listOf(idToolbar, R.id.btnFavorit), urutan)
            assertEquals(
                "Favorit",
                barisAtas.findViewById<Button>(R.id.btnFavorit).text.toString()
            )
        }
    }
}
