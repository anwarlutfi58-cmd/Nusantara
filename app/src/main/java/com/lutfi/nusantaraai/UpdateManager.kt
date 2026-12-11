package com.lutfi.nusantaraai

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.TimeUnit

class UpdateManager(private val context: Context) {
    private val repoOwner = "anwarlutfi58-cmd"
    private val repoName = "Nusantara" 
    private val currentVersion = BuildConfig.VERSION_NAME 

    private val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(120, TimeUnit.SECONDS)
        .build()

    suspend fun cekDanUnduhUpdate() {
        withContext(Dispatchers.IO) {
            try {
                val url = "https://api.github.com/repos/$repoOwner/$repoName/releases/latest"
                val request = Request.Builder()
                    .url(url)
                    .header("Accept", "application/vnd.github.v3+json")
                    .build()

                val response = client.newCall(request).execute()
                if (!response.isSuccessful) {
                    showToast("Gagal cek update. Kode Error: ${response.code}")
                    return@withContext
                }

                val jsonResponse = JSONObject(response.body?.string() ?: "")
                val latestVersion = jsonResponse.getString("tag_name").replace("v", "")

                if (!isNewerVersion(currentVersion, latestVersion)) {
                    showToast("Aplikasi sudah versi terbaru (v$currentVersion).")
                    return@withContext
                }

                val assets = jsonResponse.getJSONArray("assets")
                if (assets.length() == 0) {
                    showToast("APK tidak ditemukan di rilis.")
                    return@withContext
                }
                
                // Repo publik: unduh langsung dari browser_download_url, tanpa token.
                val assetApiUrl = assets.getJSONObject(0).getString("browser_download_url")
                
                withContext(Dispatchers.Main) {
                    showToast("Mengunduh versi $latestVersion... Mohon tunggu.")
                }

                val apkRequest = Request.Builder()
                    .url(assetApiUrl)
                    .header("Accept", "application/octet-stream")
                    .build()
                    
                var apkResponse = client.newCall(apkRequest).execute()
                
                
                if (apkResponse.isSuccessful) {
                    val apkFile = File(context.cacheDir, "update.apk")
                    val fos = FileOutputStream(apkFile)
                    fos.write(apkResponse.body?.bytes())
                    fos.close()

                    withContext(Dispatchers.Main) {
                        pasangApk(apkFile)
                    }
                } else {
                    showToast("Gagal mengunduh APK. Kode Error: ${apkResponse.code}")
                }

            } catch (e: Exception) {
                showToast("Error Update: ${e.message}")
            }
        }
    }

    private fun isNewerVersion(current: String, latest: String): Boolean {
        val currentParts = current.split(".").map { it.toIntOrNull() ?: 0 }
        val latestParts = latest.split(".").map { it.toIntOrNull() ?: 0 }
        
        for (i in 0 until maxOf(currentParts.size, latestParts.size)) {
            val c = currentParts.getOrElse(i) { 0 }
            val l = latestParts.getOrElse(i) { 0 }
            if (l > c) return true
            if (l < c) return false
        }
        return false
    }

    private fun pasangApk(apkFile: File) {
        try {
            val intent = Intent(Intent.ACTION_VIEW)
            val apkUri: Uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                apkFile
            )
            intent.setDataAndType(apkUri, "application/vnd.android.package-archive")
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        } catch (e: Exception) {
            showToast("Gagal membuka installer: ${e.message}")
        }
    }

    private fun showToast(msg: String) {
        android.os.Handler(context.mainLooper).post {
            Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
        }
    }
}