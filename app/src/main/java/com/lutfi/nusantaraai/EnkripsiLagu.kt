package com.lutfi.nusantaraai

import android.util.Base64
import org.json.JSONObject
import java.security.MessageDigest
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

/**
 * Dekripsi daftar dan berkas lagu (AES-256-GCM), pasangan
 * server-perantara-github/enkripsi.mjs.
 *
 * Anti-penyalahgunaan, bukan menyembunyikan karya dari pendengar:
 * lagu tetap mudah didengar lewat aplikasi, tetapi daftar lagu di
 * repo publik tidak berisi tautan/nama terbaca dan berkas lagu
 * terbitan tidak bisa diputar di luar aplikasi. Kunci dirakit dari
 * potongan terobfuskasi; batas jujurnya, orang sangat ahli yang
 * membongkar aplikasi tetap bisa merakitnya.
 */
object EnkripsiLagu {
    private val TOPENG = intArrayOf(139, 108, 120, 19, 222, 78, 48, 20, 217, 66, 157, 128, 201, 29, 255, 83, 57, 249, 41, 192, 55, 137, 71, 44, 181, 43, 1, 253, 178, 44, 24, 57, 118, 104, 185, 50, 221, 87, 253, 26, 8, 9, 196)
    private val POTONGAN = arrayOf(
        intArrayOf(233, 172, 176, 248, 114, 78, 141, 212, 68, 144, 98),
        intArrayOf(53, 23, 50, 36, 159, 216, 124, 122, 49, 58, 99),
        intArrayOf(61, 104, 215, 174, 24, 34, 99, 94, 138, 164, 167),
        intArrayOf(84, 113, 238, 43, 171, 120, 167, 72, 84, 104)
    )

    private fun rakitFrasa(): String {
        val gabung = mutableListOf<Int>()
        val maks = POTONGAN.maxOf { it.size }
        for (i in 0 until maks) for (p in POTONGAN) if (i < p.size) gabung.add(p[i])
        val byte = ByteArray(gabung.size) { i ->
            (gabung[i] xor TOPENG[i % TOPENG.size]).toByte()
        }
        return String(byte, Charsets.UTF_8)
    }

    private fun kunci(): SecretKeySpec {
        val ringkas = MessageDigest.getInstance("SHA-256")
            .digest(("nusantara-lagu-v1:" + rakitFrasa()).toByteArray(Charsets.UTF_8))
        return SecretKeySpec(ringkas, "AES")
    }

    /** Mengembalikan JSON daftar polos, atau null bila bukan format terenkripsi/gagal. */
    fun dekripsiDaftar(json: String?): String? {
        if (json.isNullOrBlank()) return null
        return try {
            val obj = JSONObject(json.trim())
            if (obj.optString("format") != "terenkripsi-v1") return null
            val iv = Base64.decode(obj.getString("iv"), Base64.DEFAULT)
            val data = Base64.decode(obj.getString("data"), Base64.DEFAULT)
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, kunci(), GCMParameterSpec(128, iv))
            String(cipher.doFinal(data), Charsets.UTF_8)
        } catch (e: Exception) {
            null
        }
    }

    fun adalahBerkasTerenkripsi(isi: ByteArray): Boolean =
        isi.size > 32 && isi[0] == 'N'.code.toByte() && isi[1] == 'U'.code.toByte() &&
            isi[2] == 'S'.code.toByte() && isi[3] == '1'.code.toByte()

    fun dekripsiBerkas(isi: ByteArray): ByteArray {
        require(adalahBerkasTerenkripsi(isi)) { "bukan berkas terenkripsi" }
        val iv = isi.copyOfRange(4, 16)
        val data = isi.copyOfRange(16, isi.size)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, kunci(), GCMParameterSpec(128, iv))
        return cipher.doFinal(data)
    }

    /** Untuk uji bolak-balik. */
    fun enkripsiBerkas(isi: ByteArray, iv: ByteArray): ByteArray {
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, kunci(), GCMParameterSpec(128, iv))
        return "NUS1".toByteArray(Charsets.US_ASCII) + iv + cipher.doFinal(isi)
    }
}
