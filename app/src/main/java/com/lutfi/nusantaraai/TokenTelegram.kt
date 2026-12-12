package com.lutfi.nusantaraai

import android.content.Context

/**
 * Token bot Telegram manual milik pengguna, disimpan di pengaturan
 * aplikasi (SharedPreferences privat aplikasi). Ini hanya cadangan
 * eksplisit: secara bawaan Musik Karya Saya mengambil daftar lagu
 * dari repo GitHub (diambil GitHub Actions memakai rahasia Actions),
 * jadi token tidak perlu diisi dan tidak pernah tertanam di APK.
 */
object TokenTelegram {
    private const val KUNCI = "tg_bot_token"

    fun ambil(context: Context): String =
        context.getSharedPreferences("AppSettings", Context.MODE_PRIVATE)
            .getString(KUNCI, "")?.trim().orEmpty()

    fun simpan(context: Context, token: String) {
        context.getSharedPreferences("AppSettings", Context.MODE_PRIVATE)
            .edit().putString(KUNCI, token.trim()).commit()
        ServerPerantara.aturMode(context, ServerPerantara.MODE_TOKEN)
    }

    fun hapus(context: Context) {
        context.getSharedPreferences("AppSettings", Context.MODE_PRIVATE)
            .edit().remove(KUNCI).commit()
        if (ServerPerantara.mode(context) == ServerPerantara.MODE_TOKEN) {
            ServerPerantara.aturMode(
                context,
                if (ServerPerantara.url(context).isNotBlank())
                    ServerPerantara.MODE_SERVER else ServerPerantara.MODE_GITHUB
            )
        }
    }

    fun sudahDiisi(context: Context): Boolean = ambil(context).isNotBlank()
}
