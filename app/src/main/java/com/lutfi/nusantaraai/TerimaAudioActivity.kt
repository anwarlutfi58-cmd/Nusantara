package com.lutfi.nusantaraai

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/**
 * Menerima berkas audio yang dibagikan/dibuka dari aplikasi lain
 * (misalnya Telegram), menyalinnya ke penyimpanan aplikasi, lalu
 * memasukkannya ke album "Dari Telegram" di Musik Karya Saya.
 */
class TerimaAudioActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val uris = mutableListOf<Uri>()
        when (intent?.action) {
            Intent.ACTION_SEND -> ambilExtraStream(intent)?.let { uris.add(it) }
            Intent.ACTION_SEND_MULTIPLE -> {
                val daftar: ArrayList<Uri>? = if (Build.VERSION.SDK_INT >= 33) {
                    intent.getParcelableArrayListExtra(Intent.EXTRA_STREAM, Uri::class.java)
                } else {
                    @Suppress("DEPRECATION") intent.getParcelableArrayListExtra(Intent.EXTRA_STREAM)
                }
                daftar?.let { uris.addAll(it) }
            }
            Intent.ACTION_VIEW -> intent.data?.let { uris.add(it) }
        }

        var tersimpan = 0
        var judulTerakhir = ""
        for (uri in uris) {
            val hasil = salinKeMusik(uri)
            if (hasil != null) { tersimpan++; judulTerakhir = hasil }
        }

        val pesan = when {
            tersimpan == 1 -> "Lagu $judulTerakhir tersimpan di Musik Karya Saya, album Dari Telegram"
            tersimpan > 1 -> "$tersimpan lagu tersimpan di Musik Karya Saya, album Dari Telegram"
            else -> "Berkas audio tidak dapat diterima. Coba bagikan ulang dari Telegram."
        }
        Toast.makeText(this, pesan, Toast.LENGTH_LONG).show()
        startActivity(Intent(this, MusikActivity::class.java))
        finish()
    }

    private fun ambilExtraStream(intent: Intent): Uri? =
        if (Build.VERSION.SDK_INT >= 33) {
            intent.getParcelableExtra(Intent.EXTRA_STREAM, Uri::class.java)
        } else {
            @Suppress("DEPRECATION") intent.getParcelableExtra(Intent.EXTRA_STREAM)
        }

    /** Menyalin berkas ke filesDir/musik-telegram dan mencatatnya di cache daftar lagu. */
    private fun salinKeMusik(uri: Uri): String? {
        return try {
            var namaBerkas = "lagu-telegram.mp3"
            contentResolver.query(uri, null, null, null, null)?.use { c ->
                val idx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (idx >= 0 && c.moveToFirst()) {
                    c.getString(idx)?.takeIf { it.isNotBlank() }?.let { namaBerkas = it }
                }
            }
            val aman = namaBerkas.replace(Regex("[^A-Za-z0-9._ ()-]"), "_")
                .ifBlank { "lagu-telegram.mp3" }
            val folder = File(filesDir, "musik-telegram").apply { mkdirs() }
            var tujuan = File(folder, aman)
            var n = 1
            while (tujuan.exists()) {
                tujuan = File(folder, aman.substringBeforeLast(".") + " ($n)." +
                    aman.substringAfterLast(".", "mp3"))
                n++
            }
            val input = contentResolver.openInputStream(uri) ?: return null
            input.use { masuk -> tujuan.outputStream().use { keluar -> masuk.copyTo(keluar) } }
            if (tujuan.length() == 0L) { tujuan.delete(); return null }

            val judul = aman.substringBeforeLast(".").replace('_', ' ').trim()
                .ifBlank { "Lagu dari Telegram" }
            catatKeCache(judul, tujuan.absolutePath)
            judul
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun catatKeCache(judul: String, path: String) {
        val prefs = getSharedPreferences("AppSettings", MODE_PRIVATE)
        val cache = JSONArray(prefs.getString("cache_daftar_lagu", "[]"))
        var albumObj: JSONObject? = null
        for (i in 0 until cache.length()) {
            if (cache.getJSONObject(i).optString("album") == "Dari Telegram") {
                albumObj = cache.getJSONObject(i); break
            }
        }
        if (albumObj == null) {
            albumObj = JSONObject().put("album", "Dari Telegram").put("lagu", JSONArray())
            cache.put(albumObj)
        }
        val laguArr = albumObj!!.getJSONArray("lagu")
        for (i in 0 until laguArr.length()) {
            if (laguArr.getJSONObject(i).optString("link") == path) return
        }
        laguArr.put(JSONObject().put("judul", judul).put("link", path).put("tipe", "lokal"))
        prefs.edit().putString("cache_daftar_lagu", cache.toString()).apply()
    }
}
