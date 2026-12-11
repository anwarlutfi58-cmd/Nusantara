package com.lutfi.nusantaraai

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class TelegramRepository(private val context: Context) {
    private val TG_TOKEN get() = TokenTelegram.ambil(context)
    private val prefs = context.getSharedPreferences("AppSettings", Context.MODE_PRIVATE)
    private val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    suspend fun ambilDaftarAlbum(): List<ModelAlbum> = withContext(Dispatchers.IO) {
        val listAlbum = mutableMapOf<String, Int>()
        try {
            val request = Request.Builder().url("https://api.telegram.org/bot$TG_TOKEN/getUpdates?limit=100").build()
            val response = client.newCall(request).execute()
            
            if (response.isSuccessful) {
                val body = response.body?.string() ?: ""
                val json = JSONObject(body)
                val result = json.getJSONArray("result")
                
                // Baca cache lama terlebih dahulu
                val cacheJsonStr = prefs.getString("cache_daftar_lagu", "[]")
                val cacheJsonArray = JSONArray(cacheJsonStr)
                val tempCache = mutableMapOf<String, MutableList<ModelLagu>>()

                // Parse cache lama ke memori
                for (i in 0 until cacheJsonArray.length()) {
                    val albumObj = cacheJsonArray.getJSONObject(i)
                    val namaAlbum = albumObj.getString("album")
                    val laguArray = albumObj.getJSONArray("lagu")
                    val listLagu = mutableListOf<ModelLagu>()
                    for (j in 0 until laguArray.length()) {
                        val laguObj = laguArray.getJSONObject(j)
                        listLagu.add(ModelLagu(laguObj.getString("judul"), laguObj.getString("link"), laguObj.getString("tipe")))
                    }
                    tempCache[namaAlbum] = listLagu
                }

                // Parse data baru dari Telegram (audio dengan/tanpa caption diterima)
                for (i in 0 until result.length()) {
                    val hasil = TelegramParser.parseUpdate(result.getJSONObject(i)) ?: continue
                    val daftar = tempCache.getOrPut(hasil.album) { mutableListOf() }
                    if (daftar.none { it.link == hasil.lagu.link }) daftar.add(hasil.lagu)
                }

                // Simpan kembali ke Cache
                val newCacheArray = JSONArray()
                tempCache.forEach { (namaAlbum, listLagu) ->
                    val albumObj = JSONObject()
                    albumObj.put("album", namaAlbum)
                    val laguArr = JSONArray()
                    listLagu.forEach { lagu ->
                        val laguObj = JSONObject()
                        laguObj.put("judul", lagu.judul)
                        laguObj.put("link", lagu.link)
                        laguObj.put("tipe", lagu.tipe)
                        laguArr.put(laguObj)
                    }
                    albumObj.put("lagu", laguArr)
                    newCacheArray.put(albumObj)
                    
                    // Masukkan ke list untuk dikembalikan
                    listAlbum[namaAlbum] = listLagu.size
                }
                prefs.edit().putString("cache_daftar_lagu", newCacheArray.toString()).apply()
            }
        } catch (e: Exception) {
            e.printStackTrace()
            // Jika internet gagal, ambil dari Cache
            val cacheJsonStr = prefs.getString("cache_daftar_lagu", "[]")
            val cacheJsonArray = JSONArray(cacheJsonStr)
            for (i in 0 until cacheJsonArray.length()) {
                val albumObj = cacheJsonArray.getJSONObject(i)
                listAlbum[albumObj.getString("album")] = albumObj.getJSONArray("lagu").length()
            }
        }
        
        listAlbum.map { (nama, jumlah) -> ModelAlbum(nama, jumlah) }
    }

    suspend fun ambilDaftarLagu(namaAlbumTarget: String): List<ModelLagu> = withContext(Dispatchers.IO) {
        val listLagu = mutableListOf<ModelLagu>()
        // Selalu baca dari Cache yang sudah diperbarui
        val cacheJsonStr = prefs.getString("cache_daftar_lagu", "[]")
        val cacheJsonArray = JSONArray(cacheJsonStr)
        
        for (i in 0 until cacheJsonArray.length()) {
            val albumObj = cacheJsonArray.getJSONObject(i)
            if (albumObj.getString("album") == namaAlbumTarget) {
                val laguArray = albumObj.getJSONArray("lagu")
                for (j in 0 until laguArray.length()) {
                    val laguObj = laguArray.getJSONObject(j)
                    listLagu.add(ModelLagu(laguObj.getString("judul"), laguObj.getString("link"), laguObj.getString("tipe")))
                }
                break
            }
        }
        listLagu
    }
}