package com.lutfi.nusantaraai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class IngatanLaguTest {

    private fun laguLama() = ModelLagu("Lagu Lama", "telegram:F1", "telegram")

    @Test fun laguTersimpanLaluDimuatUlangTetapAda() {
        val ingatan = LinkedHashMap<String, MutableList<ModelLagu>>()
        IngatanLagu.tambah(ingatan, "Dari Telegram", laguLama())
        IngatanLagu.tambah(
            ingatan, "Albumku",
            ModelLagu("Lagu Drive", "https://drive.google.com/file/d/ABCDEFGHIJ123/view", "drive")
        )
        // Seolah aplikasi ditutup lalu dibuka lagi: simpan JSON, baca kembali.
        val dimuatUlang = IngatanLagu.baca(IngatanLagu.tulis(ingatan))
        assertEquals(1, dimuatUlang["Dari Telegram"]!!.size)
        assertEquals("Lagu Lama", dimuatUlang["Dari Telegram"]!![0].judul)
        assertEquals(1, dimuatUlang["Albumku"]!!.size)
    }

    @Test fun pesanBotBaruTidakMenghapusDanTidakMenggandakanLaguLama() {
        val ingatan = IngatanLagu.baca(
            IngatanLagu.tulis(
                linkedMapOf("Dari Telegram" to mutableListOf(laguLama()))
            )
        )
        // Pesan lama terambil lagi (file_id sama) -> tidak dobel.
        assertFalse(IngatanLagu.tambah(ingatan, "Dari Telegram", laguLama()))
        // Lagu baru masuk, lagu lama tetap ada.
        assertTrue(
            IngatanLagu.tambah(
                ingatan, "Dari Telegram",
                ModelLagu("Lagu Baru", "telegram:F9", "telegram")
            )
        )
        assertEquals(
            listOf("Lagu Lama", "Lagu Baru"),
            ingatan["Dari Telegram"]!!.map { it.judul }
        )
    }

    @Test fun tautanDriveBentukLainDianggapLaguSama() {
        val ingatan = LinkedHashMap<String, MutableList<ModelLagu>>()
        assertTrue(
            IngatanLagu.tambah(
                ingatan, "Dari Telegram",
                ModelLagu("A", "https://drive.google.com/file/d/ABCDEFGHIJ123/view", "drive")
            )
        )
        assertFalse(
            IngatanLagu.tambah(
                ingatan, "Dari Telegram",
                ModelLagu("A lagi", "https://drive.google.com/open?id=ABCDEFGHIJ123", "drive")
            )
        )
        assertEquals(1, ingatan["Dari Telegram"]!!.size)
    }

    @Test fun cacheLamaFormatSebelumnyaTetapTerbaca() {
        val cacheLama = """[{"album":"Dari Telegram","lagu":[{"judul":"Lagu Lama","link":"telegram:F1","tipe":"telegram"}]}]"""
        val ingatan = IngatanLagu.baca(cacheLama)
        assertEquals("Lagu Lama", ingatan["Dari Telegram"]!![0].judul)
    }

    @Test fun ingatanRusakTidakMembuatCrash() {
        assertTrue(IngatanLagu.baca("bukan json").isEmpty())
        assertTrue(IngatanLagu.baca(null).isEmpty())
        assertTrue(IngatanLagu.baca("").isEmpty())
    }

    @Test fun tunaijiAdaDiModeSuratDanModeAyat() {
        val ayat = DataQori.QORI_AYAT_ONLY.first { it.nama.contains("Tunaiji") }
        assertEquals("https://everyayah.com/data/khalefa_al_tunaiji_64kbps/", ayat.linkPerAyat)
        val surat = DataQori.QORI_SURAT_ONLY.first { it.nama.contains("Tunaiji") }
        assertEquals("https://cdn.mp3quran.net/audio/khalifa-tunaiji/r1/", surat.linkPerSurat)
        assertEquals(ayat.id, surat.id)
    }
}
