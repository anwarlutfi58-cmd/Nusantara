package com.lutfi.nusantaraai

import android.content.Context

object ModelAiManager {
    // Hanya model yang terbukti hidup untuk token Lutfi (diuji
    // 2026-12-17: gemini-3.5-flash-lite dan gemini-3.6-flash
    // menjawab 200). Model lama gemini-1.5-flash dan
    // gemini-2.5-flash sudah 404, jadi tidak ditawarkan lagi.
    val daftarModel = listOf(
        "gemini-3.5-flash-lite",
        "gemini-3.6-flash"
    )

    private const val PREF_NAME = "AppSettings"
    private const val PREF_MODEL_KEY = "model_ai_terpilih"

    fun getModelTerpilih(context: Context): String {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val tersimpan = prefs.getString(PREF_MODEL_KEY, daftarModel.first())
        // Pilihan lama yang modelnya sudah mati diganti model bawaan.
        return if (tersimpan in daftarModel) tersimpan!! else daftarModel.first()
    }

    fun simpanModelTerpilih(context: Context, model: String) {
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit().putString(PREF_MODEL_KEY, model).apply()
    }
}