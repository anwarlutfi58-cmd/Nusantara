package com.lutfi.nusantaraai

import android.content.Context

/**
 * Alamat server perantara Musik Karya Saya (bila sudah dipasang).
 *
 * Dengan server perantara, token bot Telegram dipegang server sebagai
 * rahasia server, jadi pemakai aplikasi tidak perlu memasukkan token
 * dan token tidak ada di APK. Alamat server diisi sekali di
 * Pengaturan -> Token Bot Telegram. Bila kosong, aplikasi memakai
 * token manual seperti sebelumnya.
 */
object ServerPerantara {
    private const val KUNCI_URL = "server_perantara_url"

    // Kunci aplikasi sederhana untuk mengurangi penyalahgunaan server.
    // Ini BUKAN rahasia mutlak (ada di dalam APK); perlindungan utama
    // server adalah hanya melayani lagu yang sudah dikenalnya.
    const val KUNCI_APLIKASI = "nusantara-ai-pla"

    fun url(context: Context): String =
        context.getSharedPreferences("AppSettings", Context.MODE_PRIVATE)
            .getString(KUNCI_URL, "")?.trim()?.trimEnd('/').orEmpty()

    fun simpan(context: Context, url: String) {
        context.getSharedPreferences("AppSettings", Context.MODE_PRIVATE)
            .edit().putString(KUNCI_URL, url.trim().trimEnd('/')).commit()
    }

    fun sudahDiisi(context: Context): Boolean = url(context).isNotBlank()

    /** Alamat unduh berkas lagu Telegram lewat server (untuk pemutar). */
    fun urlBerkas(context: Context, fileId: String): String? {
        val dasar = url(context)
        if (dasar.isBlank()) return null
        return "$dasar/berkas?file_id=${android.net.Uri.encode(fileId)}&kunci=$KUNCI_APLIKASI"
    }
}
