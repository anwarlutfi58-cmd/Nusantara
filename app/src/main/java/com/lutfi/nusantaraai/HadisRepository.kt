package com.lutfi.nusantaraai

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import java.util.concurrent.TimeUnit

/**
 * Mengambil hadis dari data terbuka gadingnst/hadith-api (terjemahan
 * Indonesia, lisensi MIT) di GitHub. Sumber lama
 * (pijatlutfianwar0601-art/Muslim) sudah menjawab 404 sehingga menu
 * Hadis kosong; sumber ini terverifikasi hidup.
 */
class HadisRepository {
    private val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    private fun namaBerkas(idKitab: String): String = when (idKitab.lowercase()) {
        "bukhari" -> "bukhari"
        "muslim" -> "muslim"
        "abudawud", "abu-daud", "abudaud" -> "abu-daud"
        "tirmidzi", "tirmidhi" -> "tirmidzi"
        "nasai", "nasa'i" -> "nasai"
        "ibnmajah", "ibnu-majah" -> "ibnu-majah"
        else -> idKitab.lowercase()
    }

    suspend fun ambilDaftarHadis(idKitab: String): List<ModelHadis> = withContext(Dispatchers.IO) {
        val listHadis = mutableListOf<ModelHadis>()
        try {
            val url = "https://raw.githubusercontent.com/gadingnst/hadith-api/master/books/" +
                namaBerkas(idKitab) + ".json"
            val request = Request.Builder().url(url).build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@use
                val body = response.body?.string() ?: return@use
                val array = JSONArray(body)
                // 300 hadis pertama supaya daftar ringan dijelajahi
                // pembaca layar; nomor aslinya tetap ditampilkan.
                val batas = minOf(array.length(), 300)
                for (i in 0 until batas) {
                    val item = array.optJSONObject(i) ?: continue
                    val arab = item.optString("arab")
                    val terjemahan = item.optString("id", "Teks tidak tersedia")
                    if (arab.isBlank() && terjemahan.isBlank()) continue
                    listHadis.add(ModelHadis(item.optInt("number", i + 1), arab, terjemahan))
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        listHadis
    }
}
