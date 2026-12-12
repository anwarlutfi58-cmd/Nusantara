package com.lutfi.nusantaraai

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest
import java.util.concurrent.TimeUnit

/**
 * Mengambil lagu Musik Karya Saya dari bot Telegram (langsung dengan
 * token manual, atau lewat server perantara bila alamatnya diisi) dan
 * menggabungkannya ke ingatan permanen daftar lagu.
 *
 * Ingatan lagu lama selalu dibaca lebih dulu dan tidak pernah dihapus:
 * gagal jaringan, token kosong/salah, atau token diganti tidak membuat
 * daftar lagu hilang. Pesan bot diambil memakai offset getUpdates yang
 * disimpan, jadi walaupun pesan di Telegram sudah banyak bertumpuk,
 * lagu baru tetap terambil dan lagu lama tetap diingat aplikasi
 * tanpa perlu dikirim ulang.
 */
class TelegramRepository(private val context: Context) {
    private val prefs = context.getSharedPreferences("AppSettings", Context.MODE_PRIVATE)
    private val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    private fun bacaIngatan(): LinkedHashMap<String, MutableList<ModelLagu>> =
        IngatanLagu.baca(prefs.getString("cache_daftar_lagu", "[]"))

    private fun simpanIngatan(ingatan: Map<String, List<ModelLagu>>) {
        // commit() supaya ingatan benar-benar tertulis sebelum aplikasi ditutup.
        prefs.edit().putString("cache_daftar_lagu", IngatanLagu.tulis(ingatan)).commit()
    }

    suspend fun ambilDaftarAlbum(): List<ModelAlbum> = withContext(Dispatchers.IO) {
        val ingatan = bacaIngatan()
        try {
            when (ServerPerantara.mode(context)) {
                ServerPerantara.MODE_SERVER -> {
                    val server = ServerPerantara.url(context)
                    if (server.isNotBlank()) ambilDariServer(server, ingatan)
                    else ambilDariRepo(ingatan)
                }
                ServerPerantara.MODE_TOKEN -> ambilDariBotLangsung(ingatan)
                else -> ambilDariRepo(ingatan)
            }
        } catch (e: Exception) {
            // Gagal mengambil yang baru tidak boleh menghilangkan yang lama.
            e.printStackTrace()
        }
        simpanIngatan(ingatan)
        IngatanLagu.daftarAlbum(ingatan)
    }

    /** Server perantara memegang token bot dan ingatannya sendiri. */
    private fun ambilDariServer(
        server: String,
        ingatan: LinkedHashMap<String, MutableList<ModelLagu>>
    ) {
        val request = Request.Builder()
            .url("$server/lagu")
            .header("X-Kunci-Aplikasi", ServerPerantara.KUNCI_APLIKASI)
            .build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) return
            val body = response.body?.string().orEmpty()
            if (body.isBlank()) return
            val dariServer = IngatanLagu.baca(body)
            for ((album, daftar) in dariServer) {
                for (lagu in daftar) IngatanLagu.tambah(ingatan, album, lagu)
            }
        }
    }

    /**
     * Jalur bawaan: daftar lagu di repo GitHub yang ditulis GitHub
     * Actions terjadwal (token bot hanya ada sebagai rahasia Actions).
     * Lagu dari repo digabung ke ingatan; lagu lama tidak dihapus.
     */
    private fun ambilDariRepo(ingatan: LinkedHashMap<String, MutableList<ModelLagu>>) {
        val request = Request.Builder()
            .url(ServerPerantara.URL_DAFTAR_LAGU_BAWAAN)
            .header("Cache-Control", "no-cache")
            .build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) return
            val body = response.body?.string().orEmpty()
            if (body.isBlank()) return
            for ((album, daftar) in IngatanLagu.bacaDaftarRepo(body)) {
                for (lagu in daftar) IngatanLagu.tambah(ingatan, album, lagu)
            }
        }
    }

    /** Jalur token manual: ambil pesan bot baru sejak offset terakhir. */
    private fun ambilDariBotLangsung(ingatan: LinkedHashMap<String, MutableList<ModelLagu>>) {
        val token = TokenTelegram.ambil(context)
        if (token.isBlank()) return

        // Offset hanya berlaku untuk bot yang sama. Token diganti ->
        // offset mulai dari awal lagi, tetapi ingatan lagu tetap utuh.
        val sidikToken = MessageDigest.getInstance("SHA-256")
            .digest(token.toByteArray()).joinToString("") { "%02x".format(it) }
        var offset = if (prefs.getString("tg_offset_sidik_token", "") == sidikToken) {
            prefs.getLong("tg_update_offset", 0L)
        } else {
            0L
        }

        // Ambil bertahap sampai pesan bot habis, supaya tumpukan pesan
        // yang banyak tidak membuat lagu baru terlewat.
        repeat(20) {
            val url = "https://api.telegram.org/bot$token/getUpdates" +
                "?offset=$offset&limit=100&timeout=0"
            val request = Request.Builder().url(url).build()
            val hasil = client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return
                val body = response.body?.string().orEmpty()
                if (body.isBlank()) return
                val json = JSONObject(body)
                if (!json.optBoolean("ok", false)) return
                json.optJSONArray("result") ?: JSONArray()
            }
            if (hasil.length() == 0) return

            var offsetBaru = offset
            for (i in 0 until hasil.length()) {
                val update = hasil.optJSONObject(i) ?: continue
                val updateId = update.optLong("update_id", -1L)
                if (updateId >= offsetBaru) offsetBaru = updateId + 1
                val laguBaru = TelegramParser.parseUpdate(update) ?: continue
                IngatanLagu.tambah(ingatan, laguBaru.album, laguBaru.lagu)
            }

            // Simpan ingatan dan offset setiap tahap: lagu yang sudah
            // terambil tetap diingat walaupun aplikasi ditutup di tengah.
            simpanIngatan(ingatan)
            offset = offsetBaru
            prefs.edit()
                .putLong("tg_update_offset", offset)
                .putString("tg_offset_sidik_token", sidikToken)
                .commit()

            if (hasil.length() < 100) return
        }
    }

    suspend fun ambilDaftarLagu(namaAlbumTarget: String): List<ModelLagu> =
        withContext(Dispatchers.IO) {
            bacaIngatan()[namaAlbumTarget]?.toList() ?: emptyList()
        }
}
