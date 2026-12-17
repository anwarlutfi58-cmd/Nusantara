package com.lutfi.nusantaraai

import android.content.Context
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

/**
 * Pemanggil Gemini terpusat untuk semua menu AI Nusantara AI
 * (AiChat, AiGenerator, Novel, MusikPro, syarah hadis).
 *
 * Token bawaan: bundel terenkripsi AES-256-GCM data/token-ai.json di
 * repo (format terenkripsi-v1, kunci rakitan EnkripsiLagu yang sama
 * dengan daftar lagu), diisi Lutfi lewat bot Telegram dengan pesan
 * "TOKEN AI 1 <token>" sampai "TOKEN AI 3 <token>". Aplikasi
 * mengambil bundel itu, mendekripsinya, lalu mencoba token berurutan
 * 1, 2, 3 dalam satu permintaan: bila token pertama kena kuota atau
 * error yang layak diganti (429/403/5xx), lanjut token berikutnya.
 * Pemakai tidak mengisi token dan antarmuka tidak pernah menampilkan
 * token bawaan. Kunci manual di Pengaturan API tetap cadangan dan
 * didahulukan bila pemakai mengisi sendiri.
 *
 * Batas jujur: ini BUKAN server aman. Aplikasi mendekripsi bundelnya
 * sendiri, jadi pembongkar ahli bisa merakit kunci dan mengambil
 * token lalu menyalahgunakan kuotanya. Token tidak pernah ada
 * sebagai teks polos di repo, APK, log, atau antarmuka; salinan
 * singgahan di HP pun hanya bentuk terenkripsinya.
 */
object GeminiAi {

    const val URL_BUNDEL_TOKEN =
        "https://raw.githubusercontent.com/anwarlutfi58-cmd/Nusantara/main/data/token-ai.json"

    private const val PREF_SINGGAHAN = "bundel_token_ai_terenkripsi"

    const val PESAN_BELUM_SIAP =
        "AI belum siap: token bawaan belum terisi. Coba lagi nanti, " +
            "atau isi kunci API sendiri di Pengaturan API."
    const val PESAN_GAGAL =
        "Maaf, AI sedang tidak bisa menjawab. Coba lagi sebentar lagi."

    /** Hasil satu permintaan AI: teks jawaban, atau pesan jujur untuk pemakai. */
    data class Hasil(val teks: String?, val pesan: String)

    /** Hasil satu percobaan token: teks (bila sukses) dan kode HTTP (0 = jaringan). */
    data class Percobaan(val teks: String?, val kode: Int)

    /**
     * Urutan kunci yang dicoba: kunci manual pemakai didahulukan bila
     * ada; bila tidak ada, token bawaan berurutan 1 sampai 3.
     */
    fun urutanKunci(manual: List<String>, bawaan: List<String>): List<String> {
        val manualBersih = manual.map { it.trim() }.filter { it.isNotEmpty() }
        if (manualBersih.isNotEmpty()) return manualBersih
        return bawaan.map { it.trim() }.filter { it.isNotEmpty() }
    }

    /** Kode yang layak lanjut ke token berikutnya (kuota/kunci/server sibuk). */
    fun layakGantiToken(kode: Int): Boolean =
        kode == 0 || kode == 401 || kode == 403 || kode == 429 || kode in 500..599

    /**
     * Rotasi berurutan dalam satu permintaan: coba token pertama,
     * bila kuota/error yang layak lanjut token berikutnya, berhenti
     * pada jawaban pertama atau error yang tidak ada gunanya diganti
     * token (mis. permintaan salah).
     */
    fun jalankanRotasi(kunci: List<String>, coba: (String) -> Percobaan): String? {
        for (k in kunci) {
            val hasil = try {
                coba(k)
            } catch (e: Exception) {
                Percobaan(null, 0)
            }
            if (hasil.teks != null) return hasil.teks
            if (!layakGantiToken(hasil.kode)) return null
        }
        return null
    }

    /** Membaca bundel terenkripsi menjadi daftar token berurutan (slot kosong dilewati). */
    fun bacaBundelToken(jsonTerenkripsi: String?): List<String> {
        val polos = EnkripsiLagu.dekripsiDaftar(jsonTerenkripsi) ?: return emptyList()
        return try {
            val arr = JSONObject(polos).optJSONArray("token") ?: return emptyList()
            val hasil = mutableListOf<String>()
            for (i in 0 until arr.length()) {
                val t = arr.optString(i).trim()
                if (t.isNotEmpty()) hasil.add(t)
            }
            hasil
        } catch (e: Exception) {
            emptyList()
        }
    }

    /**
     * Mengambil bundel token terbaru dari repo; bila jaringan gagal,
     * memakai singgahan terenkripsi terakhir. Token polos tidak
     * pernah disimpan.
     */
    private fun ambilTokenBawaan(context: Context, client: OkHttpClient): List<String> {
        val prefs = context.getSharedPreferences("AppSettings", Context.MODE_PRIVATE)
        try {
            val klienCepat = client.newBuilder()
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(20, TimeUnit.SECONDS)
                .build()
            val request = Request.Builder().url(URL_BUNDEL_TOKEN).build()
            klienCepat.newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    val isi = response.body?.string().orEmpty()
                    val token = bacaBundelToken(isi)
                    // Simpan hanya bentuk terenkripsinya sebagai singgahan.
                    if (isi.isNotBlank()) {
                        prefs.edit().putString(PREF_SINGGAHAN, isi).apply()
                    }
                    return token
                }
            }
        } catch (e: Exception) {
            // Jatuh ke singgahan di bawah; jangan catat apa pun soal token.
        }
        return bacaBundelToken(prefs.getString(PREF_SINGGAHAN, null))
    }

    /**
     * Satu permintaan AI lengkap dengan rotasi token. Panggil dari
     * thread latar (Dispatchers.IO). Tidak pernah melempar dan tidak
     * pernah menampilkan token.
     */
    fun panggil(
        context: Context,
        client: OkHttpClient,
        prompt: String,
        systemPrompt: String? = null
    ): Hasil {
        val manual = ApiKeyManager.ambilKeys(context)
        val kunci = urutanKunci(manual, if (manual.isEmpty()) {
            ambilTokenBawaan(context, client)
        } else {
            emptyList()
        })
        if (kunci.isEmpty()) return Hasil(null, PESAN_BELUM_SIAP)

        val model = ModelAiManager.getModelTerpilih(context)
        val jsonBody = JSONObject().apply {
            put("contents", JSONArray().apply {
                put(JSONObject().apply {
                    put("parts", JSONArray().apply {
                        put(JSONObject().apply { put("text", prompt) })
                    })
                })
            })
            if (!systemPrompt.isNullOrBlank()) {
                put("systemInstruction", JSONObject().apply {
                    put("parts", JSONArray().apply {
                        put(JSONObject().apply { put("text", systemPrompt) })
                    })
                })
            }
        }.toString()

        val teks = jalankanRotasi(kunci) { k ->
            val url = "https://generativelanguage.googleapis.com/v1beta/models/" +
                "$model:generateContent?key=$k"
            val request = Request.Builder()
                .url(url)
                .post(jsonBody.toRequestBody("application/json".toMediaType()))
                .build()
            client.newCall(request).execute().use { response ->
                val body = response.body?.string() ?: ""
                if (!response.isSuccessful) {
                    Percobaan(null, response.code)
                } else {
                    val json = try { JSONObject(body) } catch (e: Exception) { null }
                    val jawaban = try {
                        json?.getJSONArray("candidates")?.getJSONObject(0)
                            ?.getJSONObject("content")?.getJSONArray("parts")
                            ?.getJSONObject(0)?.getString("text")
                    } catch (e: Exception) {
                        null
                    }
                    // Sukses tanpa kandidat (mis. terblokir filter):
                    // ganti token tidak menolong, berhenti jujur.
                    if (jawaban != null) Percobaan(jawaban, response.code)
                    else Percobaan(null, 400)
                }
            }
        }
        return if (teks != null) Hasil(teks, "") else Hasil(null, PESAN_GAGAL)
    }
}
