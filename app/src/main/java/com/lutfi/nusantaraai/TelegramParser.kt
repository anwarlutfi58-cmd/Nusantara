package com.lutfi.nusantaraai

import org.json.JSONObject

/** Hasil membaca satu pesan Telegram: nama album + lagunya. */
data class LaguTelegram(val album: String, val lagu: ModelLagu)

/**
 * Membaca pesan yang masuk ke bot Telegram menjadi lagu Musik Karya Saya.
 * Menerima: audio/voice/dokumen audio dengan atau tanpa caption, dan
 * teks format "Album | Judul | Link". Tanpa caption tetap diterima,
 * masuk album "Dari Telegram" dengan judul dari nama berkas/judul audio.
 */
object TelegramParser {
    private val EKSTENSI_AUDIO = listOf(".mp3", ".m4a", ".ogg", ".opus", ".wav", ".flac", ".aac", ".amr")

    fun parseUpdate(update: JSONObject): LaguTelegram? {
        val message = when {
            update.has("message") -> update.getJSONObject("message")
            update.has("channel_post") -> update.getJSONObject("channel_post")
            update.has("edited_message") -> update.getJSONObject("edited_message")
            else -> return null
        }
        val caption = message.optString("caption", "")
        val text = message.optString("text", "")

        var fileId = ""
        var judulBerkas = ""
        when {
            message.has("audio") -> {
                val a = message.getJSONObject("audio")
                fileId = a.optString("file_id", "")
                judulBerkas = a.optString("title", "").ifBlank { a.optString("file_name", "") }
            }
            message.has("voice") -> {
                fileId = message.getJSONObject("voice").optString("file_id", "")
                judulBerkas = "Pesan suara"
            }
            message.has("document") -> {
                val d = message.getJSONObject("document")
                val mime = d.optString("mime_type", "")
                val nama = d.optString("file_name", "")
                val audio = mime.startsWith("audio/") || mime == "application/ogg" ||
                    EKSTENSI_AUDIO.any { nama.lowercase().endsWith(it) }
                if (!audio) return null
                fileId = d.optString("file_id", "")
                judulBerkas = nama
            }
        }

        val isi = caption.ifBlank { text }
        if (isi.contains("|")) {
            val parts = isi.split("|").map { it.trim() }
            if (parts.size >= 2 && parts[0].isNotEmpty() && parts[1].isNotEmpty()) {
                val linkDariTeks = if (parts.size >= 3) parts[2] else ""
                return when {
                    fileId.isNotEmpty() ->
                        LaguTelegram(parts[0], ModelLagu(parts[1], "telegram:$fileId", "telegram"))
                    linkDariTeks.isNotEmpty() ->
                        LaguTelegram(parts[0], ModelLagu(parts[1], linkDariTeks, "drive"))
                    else -> null
                }
            }
        }

        if (fileId.isEmpty()) {
            // Tautan Google Drive di pesan: Telegram hanya pengirimnya,
            // berkas lagu diambil aplikasi dari Drive.
            val tautanDrive = DriveLink.cariDiTeks(isi) ?: return null
            val judulDariTeks = isi.replace(tautanDrive, "").replace("|", " ")
                .trim().ifBlank { "Lagu dari Google Drive" }
            return LaguTelegram("Dari Telegram", ModelLagu(judulDariTeks, tautanDrive, "drive"))
        }
        val judul = judulBerkas
            .substringBeforeLast(".")
            .replace('_', ' ')
            .trim()
            .ifBlank { caption.trim() }
            .ifBlank { "Lagu dari Telegram" }
        return LaguTelegram("Dari Telegram", ModelLagu(judul, "telegram:$fileId", "telegram"))
    }
}
