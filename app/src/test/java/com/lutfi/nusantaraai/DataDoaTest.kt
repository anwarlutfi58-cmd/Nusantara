package com.lutfi.nusantaraai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DataDoaTest {

    @Test fun kelompokRapiDanLengkap() {
        assertTrue(DataDoa.daftarKelompok.size >= 8)
        assertTrue(DataDoa.ambilDataDoa().size >= 100)
        for (kelompok in DataDoa.daftarKelompok) {
            assertTrue(kelompok, DataDoa.perKelompok(kelompok).isNotEmpty())
        }
    }

    @Test fun tidakAdaDoaDobelDanSemuaKolomTerisi() {
        val semua = DataDoa.ambilDataDoa()
        assertEquals(semua.size, semua.map { it.judul }.toSet().size)
        for (doa in semua) {
            assertTrue(doa.judul, doa.kelompok in DataDoa.daftarKelompok)
            assertTrue(doa.judul, doa.arab.isNotBlank())
            assertTrue(doa.judul, doa.latin.isNotBlank())
            assertTrue(doa.judul, doa.arti.isNotBlank())
            assertTrue(doa.judul, doa.sumber.isNotBlank())
        }
    }

    @Test fun doaLamaTetapAda() {
        val judul = DataDoa.ambilDataDoa().map { it.judul }
        for (lama in listOf(
            "Doa Bangun Tidur", "Doa Sebelum Tidur", "Doa Sebelum Makan",
            "Doa Sesudah Makan", "Doa Masuk Masjid", "Doa Keluar Masjid",
            "Doa Sapu Jagat", "Doa untuk Orang Tua"
        )) assertTrue(lama, lama in judul)
    }
}
