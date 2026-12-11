package com.lutfi.nusantaraai

import android.content.Context

/**
 * Token bot Telegram milik pengguna, disimpan di pengaturan aplikasi
 * (SharedPreferences privat aplikasi). Tidak pernah ditulis di kode/repo.
 */
object TokenTelegram {
    private const val KUNCI = "tg_bot_token"

    fun ambil(context: Context): String {
        val prefs = context.getSharedPreferences("AppSettings", Context.MODE_PRIVATE)
        val tersimpan = prefs.getString(KUNCI, "")?.trim().orEmpty()
        return tersimpan.ifBlank { BuildConfig.TG_BOT_TOKEN }
    }

    fun simpan(context: Context, token: String) {
        context.getSharedPreferences("AppSettings", Context.MODE_PRIVATE)
            .edit().putString(KUNCI, token.trim()).apply()
    }

    fun hapus(context: Context) {
        context.getSharedPreferences("AppSettings", Context.MODE_PRIVATE)
            .edit().remove(KUNCI).apply()
    }

    fun sudahDiisi(context: Context): Boolean = ambil(context).isNotBlank()
}
