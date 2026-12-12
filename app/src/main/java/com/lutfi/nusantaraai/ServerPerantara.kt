package com.lutfi.nusantaraai

import android.content.Context

/**
 * Cara Musik Karya Saya mengambil lagu dari bot Telegram.
 *
 * Bawaan (MODE_GITHUB): GitHub Actions terjadwal di repo Nusantara
 * mengambil pesan bot memakai token bot sebagai rahasia Actions, lalu
 * menulis daftar lagu ke data/daftar-lagu.json. Aplikasi membaca
 * daftar itu dari repo, jadi pemakai tidak memasukkan token/alamat
 * apa pun dan token tidak ada di APK.
 *
 * Cadangan eksplisit: MODE_SERVER (alamat server perantara diisi
 * pengguna) dan MODE_TOKEN (token manual diisi pengguna). Keduanya
 * hanya aktif bila pengguna menyimpannya sendiri di pengaturan;
 * aplikasi tidak pernah memakai dua pengambil pesan bot bergantian
 * diam-diam, karena dua pengambil getUpdates akan berebut pesan.
 */
object ServerPerantara {
    private const val KUNCI_URL = "server_perantara_url"
    private const val KUNCI_MODE = "mode_ambil_lagu"

    const val MODE_GITHUB = "github"
    const val MODE_SERVER = "server"
    const val MODE_TOKEN = "token"

    /** Daftar lagu bawaan yang ditulis GitHub Actions di repo publik. */
    const val URL_DAFTAR_LAGU_BAWAAN =
        "https://raw.githubusercontent.com/anwarlutfi58-cmd/Nusantara/main/data/daftar-lagu.json"

    // Kunci aplikasi sederhana untuk mengurangi penyalahgunaan server.
    // Ini BUKAN rahasia mutlak (ada di dalam APK); perlindungan utama
    // server adalah hanya melayani lagu yang sudah dikenalnya.
    const val KUNCI_APLIKASI = "nusantara-ai-pla"

    fun mode(context: Context): String =
        context.getSharedPreferences("AppSettings", Context.MODE_PRIVATE)
            .getString(KUNCI_MODE, MODE_GITHUB) ?: MODE_GITHUB

    fun aturMode(context: Context, mode: String) {
        context.getSharedPreferences("AppSettings", Context.MODE_PRIVATE)
            .edit().putString(KUNCI_MODE, mode).commit()
    }

    fun url(context: Context): String =
        context.getSharedPreferences("AppSettings", Context.MODE_PRIVATE)
            .getString(KUNCI_URL, "")?.trim()?.trimEnd('/').orEmpty()

    fun simpan(context: Context, url: String) {
        val bersih = url.trim().trimEnd('/')
        context.getSharedPreferences("AppSettings", Context.MODE_PRIVATE)
            .edit().putString(KUNCI_URL, bersih).commit()
        aturMode(context, if (bersih.isNotBlank()) MODE_SERVER else MODE_GITHUB)
    }

    fun sudahDiisi(context: Context): Boolean = url(context).isNotBlank()

    /** Alamat unduh berkas lagu Telegram lewat server (untuk pemutar). */
    fun urlBerkas(context: Context, fileId: String): String? {
        if (mode(context) != MODE_SERVER) return null
        val dasar = url(context)
        if (dasar.isBlank()) return null
        return "$dasar/berkas?file_id=${android.net.Uri.encode(fileId)}&kunci=$KUNCI_APLIKASI"
    }
}
