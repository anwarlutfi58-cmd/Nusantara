package com.lutfi.nusantaraai

import android.util.Base64
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Bukti silang: contoh terenkripsi dibuat oleh enkripsi.mjs (Node di
 * GitHub Actions), didekripsi di sini oleh aplikasi.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class)
class EnkripsiLaguTest {

    private val daftarTerenkripsi = "{\"format\":\"terenkripsi-v1\",\"iv\":\"WVZeFV7YSlqjLuss\",\"data\":\"rIHChAAGvEqz2cM08LE7d8/HDgT1GPOvvbGfFC85Z03IPfGkMx29ajnJCqpfGJxRK0cGQouzdW+vOfb7Wq8OV//K8BZb8scgEpi99FgRHT6TWHGlptrii4V/S2bfIqu21wLboxGLx7fmHGXuVQUsbR7UC+ajtUjzxm5yLJ4PcAMO5026zHMLkq6wAMtgS6oPo1JsPnayCdwYzkamQdjRJrSct45z9PzTMUsdpUgdl0uwgZrgPwC1IlXyS5wDSSQ7uoipErxLODnG5ick6UG24NZqlh0MZbHa7ZwlyPp87XacmheeggQ0W8c9PM4=\"}"
    private val berkasTerenkripsiBase64 = "TlVTMdWJ9qgUB8keE9XxLQxXmuyP7SFXo59pl4sNehOxTc5nlPYmAg20DVU6iHaW"

    @Test fun daftarTerenkripsiDariActionsTerbacaAplikasi() {
        assertFalse(daftarTerenkripsi.contains("Lagu Uji"))
        assertFalse(daftarTerenkripsi.contains("drive:"))
        val hasil = IngatanLagu.bacaDaftarRepo(daftarTerenkripsi)
        val lagu = hasil["Koleksi Lagu"]!!.single()
        assertEquals("Lagu Uji", lagu.judul)
        assertTrue(lagu.link.endsWith(".bin"))
        assertEquals("drive:ABCDEFGHIJ123", lagu.id)
    }

    @Test fun berkasTerenkripsiDariActionsTerbukaAplikasi() {
        val isi = Base64.decode(berkasTerenkripsiBase64, Base64.DEFAULT)
        assertTrue(EnkripsiLagu.adalahBerkasTerenkripsi(isi))
        assertEquals("ID3isi-audio-uji", String(EnkripsiLagu.dekripsiBerkas(isi)))
    }

    @Test fun bolakBalikBerkasDiAplikasi() {
        val polos = "isi-audio".toByteArray()
        val terenkripsi = EnkripsiLagu.enkripsiBerkas(polos, ByteArray(12) { it.toByte() })
        assertFalse(String(terenkripsi).contains("isi-audio"))
        assertEquals("isi-audio", String(EnkripsiLagu.dekripsiBerkas(terenkripsi)))
    }

    @Test fun laguLamaTautanPolosTidakDobelSaatLinkJadiTerenkripsi() {
        val ingatan = LinkedHashMap<String, MutableList<ModelLagu>>()
        IngatanLagu.tambah(
            ingatan, "Koleksi Lagu",
            ModelLagu("Lagu Uji", "https://drive.google.com/file/d/ABCDEFGHIJ123/view", "drive")
        )
        val dariRepo = IngatanLagu.bacaDaftarRepo(daftarTerenkripsi)
        for ((album, daftar) in dariRepo) for (lagu in daftar) {
            IngatanLagu.tambah(ingatan, album, lagu)
        }
        val semua = ingatan.values.flatten()
        assertEquals(1, semua.size)
        assertTrue(semua[0].link.endsWith(".bin"))
        assertEquals("Lagu Uji", semua[0].judul)
    }
}
