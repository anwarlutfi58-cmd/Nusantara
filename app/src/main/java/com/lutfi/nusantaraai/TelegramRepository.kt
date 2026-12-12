package com.lutfi.nusantaraai

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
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
            // Selalu jalur otomatis bawaan. Pengaturan token manual/server
            // tidak lagi ditampilkan ke pengguna, jadi mode lama yang
            // mungkin tersimpan tidak boleh menahan pengambilan otomatis.
            ambilDariRepo(ingatan)
        } catch (e: Exception) {
            // Gagal mengambil yang baru tidak boleh menghilangkan yang lama.
            e.printStackTrace()
        }
        simpanIngatan(ingatan)
        IngatanLagu.daftarAlbum(ingatan)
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

    suspend fun ambilDaftarLagu(namaAlbumTarget: String): List<ModelLagu> =
        withContext(Dispatchers.IO) {
            bacaIngatan()[namaAlbumTarget]?.toList() ?: emptyList()
        }
}
