package com.lutfi.nusantaraai

import android.content.Context

object ModelAiManager {
    val daftarModel = listOf(
        "gemini-3.8-flash",
        "gemini-3.6-flash",
        "gemini-3.5-flash-lite",
        "gemini-3.1-pro",
        "gemini-3.0-flash",
        "gemini-2.0-flash"
    )

    private const val PREF_NAME = "AppSettings"
    private const val PREF_MODEL_KEY = "model_ai_terpilih"

    fun getModelTerpilih(context: Context): String {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        return prefs.getString(PREF_MODEL_KEY, daftarModel.first()) ?: daftarModel.first()
    }

    fun simpanModelTerpilih(context: Context, model: String) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit().putString(PREF_MODEL_KEY, model).apply()
    }
}