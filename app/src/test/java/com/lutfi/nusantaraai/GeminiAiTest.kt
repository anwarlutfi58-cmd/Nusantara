package com.lutfi.nusantaraai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Bukti token AI bawaan: bundel contoh dibuat enkripsi.mjs (Node),
 * didekripsi aplikasi; rotasi token 1 kena kuota lanjut token 2.
 * Token di sini token uji palsu, bukan token sungguhan.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = android.app.Application::class)
class GeminiAiTest {

    // Bundel terenkripsi contoh dari buatBundelToken Node:
    // slot 1 dan 2 terisi token uji, slot 3 kosong.
    private val bundelContoh =
        "{\"format\":\"terenkripsi-v1\",\"iv\":\"2egutV8M6WDolr3T\",\"data\":\"HwYzQNfVqMXbdLfn06NCEgJzkjy3Y+G3KSlTXlRoeZEjsbtKZR+RAnOEkVaDZ5leAKBqYu53umwsiV+CR8X9z8d2ye6HZyqm4MuLMJq5cRTz9eRw1AU5BYQGxHAAEyFjz3eGPcqTANXWGdxTRp+q3QrUlJIeUfV7rQ==\"}"

    @Test fun bundelTerenkripsiNodeTerbacaAplikasiBerurutan() {
        assertFalse(bundelContoh.contains("token-uji"))
        assertEquals(
            listOf("token-uji-satu-1234567890abcdef", "token-uji-dua-1234567890abcdefg"),
            GeminiAi.bacaBundelToken(bundelContoh)
        )
        assertTrue(GeminiAi.bacaBundelToken(null).isEmpty())
        assertTrue(GeminiAi.bacaBundelToken("bukan json").isEmpty())
        assertTrue(GeminiAi.bacaBundelToken("{\"format\":\"lain\"}").isEmpty())
    }

    @Test fun rotasiKuotaTokenSatuLanjutTokenDuaSukses() {
        val dicoba = mutableListOf<String>()
        val hasil = GeminiAi.jalankanRotasi(listOf("t1", "t2", "t3")) { k ->
            dicoba.add(k)
            when (k) {
                "t1" -> GeminiAi.Percobaan(null, 429) // kuota habis
                "t2" -> GeminiAi.Percobaan("Siap.", 200)
                else -> GeminiAi.Percobaan(null, 500)
            }
        }
        assertEquals("Siap.", hasil)
        assertEquals(listOf("t1", "t2"), dicoba)
    }

    @Test fun rotasi403Dan5xxLanjutSampaiTokenTiga() {
        val dicoba = mutableListOf<String>()
        val hasil = GeminiAi.jalankanRotasi(listOf("t1", "t2", "t3")) { k ->
            dicoba.add(k)
            when (k) {
                "t1" -> GeminiAi.Percobaan(null, 403)
                "t2" -> GeminiAi.Percobaan(null, 503)
                else -> GeminiAi.Percobaan("Jawaban ketiga", 200)
            }
        }
        assertEquals("Jawaban ketiga", hasil)
        assertEquals(listOf("t1", "t2", "t3"), dicoba)
    }

    @Test fun rotasiBerhentiPadaErrorYangTidakLayakDiganti() {
        val dicoba = mutableListOf<String>()
        val hasil = GeminiAi.jalankanRotasi(listOf("t1", "t2")) { k ->
            dicoba.add(k)
            GeminiAi.Percobaan(null, 400) // permintaan salah, ganti token tidak menolong
        }
        assertNull(hasil)
        assertEquals(listOf("t1"), dicoba)
        assertNull(GeminiAi.jalankanRotasi(emptyList()) { GeminiAi.Percobaan("x", 200) })
    }

    @Test fun kunciManualDidahulukanBawaanBilaManualKosong() {
        assertEquals(
            listOf("manual-1", "manual-2"),
            GeminiAi.urutanKunci(listOf("manual-1", " manual-2 "), listOf("bawaan-1"))
        )
        assertEquals(
            listOf("bawaan-1", "bawaan-2", "bawaan-3"),
            GeminiAi.urutanKunci(emptyList(), listOf("bawaan-1", "bawaan-2", "bawaan-3"))
        )
        assertTrue(GeminiAi.urutanKunci(listOf("  "), listOf("")).isEmpty())
    }

    @Test fun modelHanyaYangTerbuktiHidup() {
        assertEquals(
            listOf("gemini-3.5-flash-lite", "gemini-3.6-flash"),
            ModelAiManager.daftarModel
        )
    }
}
