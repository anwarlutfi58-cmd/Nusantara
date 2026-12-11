package com.lutfi.nusantaraai

import android.content.Context
import org.json.JSONArray

object ApiKeyManager {
    private const val PREF_KEY = "app_api_keys_v2"
    private const val PREF_FAILED = "failed_keys"

    fun simpanKeys(context: Context, keys: List<String>) {
        val filtered = keys.filter { it.isNotBlank() }
        val arr = JSONArray()
        filtered.forEach { arr.put(it) }
        context.getSharedPreferences("AppSettings", Context.MODE_PRIVATE)
            .edit().putString(PREF_KEY, arr.toString()).putString(PREF_FAILED, "[]").apply()
    }

    fun ambilKeys(context: Context): List<String> {
        val str = context.getSharedPreferences("AppSettings", Context.MODE_PRIVATE)
            .getString(PREF_KEY, "[]") ?: "[]"
        val arr = JSONArray(str)
        val list = mutableListOf<String>()
        for (i in 0 until arr.length()) list.add(arr.getString(i))
        return list
    }

    fun tandaiGagal(context: Context, key: String) {
        val prefs = context.getSharedPreferences("AppSettings", Context.MODE_PRIVATE)
        val current = prefs.getString(PREF_FAILED, "[]") ?: "[]"
        val arr = JSONArray(current)
        val list = mutableListOf<String>()
        for (i in 0 until arr.length()) list.add(arr.getString(i))
        if (!list.contains(key)) list.add(key)
        val newArr = JSONArray()
        list.forEach { newArr.put(it) }
        prefs.edit().putString(PREF_FAILED, newArr.toString()).apply()
    }

    fun resetStatusGagal(context: Context) {
        context.getSharedPreferences("AppSettings", Context.MODE_PRIVATE)
            .edit().putString(PREF_FAILED, "[]").apply()
    }

    fun getNextKey(context: Context): String? {
        val allKeys = ambilKeys(context)
        val prefs = context.getSharedPreferences("AppSettings", Context.MODE_PRIVATE)
        val failedStr = prefs.getString(PREF_FAILED, "[]") ?: "[]"
        val failedArr = JSONArray(failedStr)
        val failed = mutableListOf<String>()
        for (i in 0 until failedArr.length()) failed.add(failedArr.getString(i))
        return allKeys.firstOrNull { !failed.contains(it) }
    }
}