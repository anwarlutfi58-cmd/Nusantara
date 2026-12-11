package com.lutfi.nusantaraai

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class HadisRepository {
    private val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    suspend fun ambilDaftarHadis(idKitab: String): List<ModelHadis> = withContext(Dispatchers.IO) {
        val listHadis = mutableListOf<ModelHadis>()
        try {
            val url = "https://raw.githubusercontent.com/pijatlutfianwar0601-art/Muslim/main/$idKitab/chapter1.json"
            val request = Request.Builder().url(url).build()
            val response = client.newCall(request).execute()
            
            if (response.isSuccessful) {
                val body = response.body?.string() ?: ""
                val json = JSONObject(body)
                val hadithList = json.optJSONArray("hadith_list") ?: json.optJSONArray("data")
                
                if (hadithList != null) {
                    for (i in 0 until hadithList.length()) {
                        val item = hadithList.getJSONObject(i)
                        val arab = item.optString("arabic_text", item.optString("arab", ""))
                        val terjemahan = item.optString("id", item.optString("english_text", "Teks tidak tersedia"))
                        listHadis.add(ModelHadis(i + 1, arab, terjemahan))
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        listHadis
    }
}