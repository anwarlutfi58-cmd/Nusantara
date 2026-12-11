package com.lutfi.nusantaraai

/**
 * Menguraikan tautan Google Drive dan membentuk alamat unduh langsung.
 * Mendukung bentuk: /file/d/<id>/view, open?id=<id>, uc?id=<id>,
 * drive.usercontent.google.com/download?id=<id>. Tautan folder tidak
 * didukung (mengembalikan null) karena isinya banyak berkas.
 */
object DriveLink {
    private val POLA_ID = listOf(
        Regex("""/file/d/([A-Za-z0-9_-]{10,})"""),
        Regex("""[?&]id=([A-Za-z0-9_-]{10,})""")
    )

    fun isDriveLink(url: String): Boolean =
        url.contains("drive.google.com") || url.contains("drive.usercontent.google.com")

    fun isFolderLink(url: String): Boolean = url.contains("/folders/")

    fun extractId(url: String): String? {
        if (!isDriveLink(url) || isFolderLink(url)) return null
        for (pola in POLA_ID) {
            pola.find(url)?.let { return it.groupValues[1] }
        }
        return null
    }

    /**
     * Alamat unduh langsung. confirm=t melewati halaman konfirmasi
     * pemeriksaan virus untuk berkas publik yang besar.
     */
    fun downloadUrl(url: String): String? {
        val id = extractId(url) ?: return null
        return "https://drive.usercontent.google.com/download?id=$id&export=download&confirm=t"
    }

    /** Mencari tautan Drive pertama di dalam teks pesan. */
    fun cariDiTeks(teks: String): String? =
        Regex("""https?://\S+""").findAll(teks)
            .map { it.value.trimEnd('.', ',', ')') }
            .firstOrNull { isDriveLink(it) && extractId(it) != null }
}
