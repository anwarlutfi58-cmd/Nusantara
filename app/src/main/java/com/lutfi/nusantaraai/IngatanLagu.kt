package com.lutfi.nusantaraai

import org.json.JSONArray
import org.json.JSONObject

/**
 * Ingatan permanen daftar lagu Musik Karya Saya.
 *
 * Lagu yang pernah masuk disimpan sebagai JSON di SharedPreferences
 * aplikasi ("cache_daftar_lagu"), jadi tetap ada sesudah aplikasi
 * ditutup, sesudah diperbarui/ditimpa dari PLA Store, dan sesudah
 * token bot diganti. Mengambil pesan bot baru hanya MENAMBAH lagu
 * yang belum ada; lagu lama tidak pernah dihapus atau ditimpa.
 * Format JSON sama dengan cache lama supaya data pengguna yang
 * sudah ada tetap terbaca.
 */
object IngatanLagu {

    /** Nama album bawaan yang netral untuk ditampilkan ke pengguna. */
    const val ALBUM_BAWAAN = "Koleksi Lagu"

    /** Nama album lama yang menyebut sumber lagu diganti nama netral. */
    fun namaAlbumBersih(album: String): String {
        val bersih = album.trim()
        return if (bersih.isBlank() || bersih == "Dari Telegram") ALBUM_BAWAAN else bersih
    }

    /** Judul bawaan lama yang menyebut sumber lagu diganti judul netral. */
    fun judulBersih(judul: String): String {
        val bersih = judul.trim()
        return if (bersih.isBlank() || bersih == "Lagu dari Telegram" ||
            bersih == "Lagu dari Google Drive") "Lagu" else bersih
    }

    /** Membaca JSON ingatan menjadi peta album -> daftar lagu. Toleran terhadap data rusak. */
    fun baca(json: String?): LinkedHashMap<String, MutableList<ModelLagu>> {
        val hasil = LinkedHashMap<String, MutableList<ModelLagu>>()
        if (json.isNullOrBlank()) return hasil
        try {
            val array = JSONArray(json)
            for (i in 0 until array.length()) {
                val albumObj = array.optJSONObject(i) ?: continue
                val namaAlbum = namaAlbumBersih(albumObj.optString("album"))
                val daftar = hasil.getOrPut(namaAlbum) { mutableListOf() }
                val laguArray = albumObj.optJSONArray("lagu") ?: continue
                for (j in 0 until laguArray.length()) {
                    val laguObj = laguArray.optJSONObject(j) ?: continue
                    val link = laguObj.optString("link")
                    if (link.isBlank()) continue
                    val lagu = ModelLagu(
                        judul = judulBersih(laguObj.optString("judul")),
                        link = link,
                        tipe = laguObj.optString("tipe").ifBlank { "telegram" },
                        id = laguObj.optString("id")
                    )
                    if (daftar.none {
                            kunciIdentitas(it.link) == kunciIdentitas(lagu.link) ||
                                (lagu.id.isNotBlank() && it.id == lagu.id)
                        }) {
                        daftar.add(lagu)
                    }
                }
            }
        } catch (e: Exception) {
            // JSON rusak tidak boleh menghapus ingatan yang masih bisa dibaca.
            e.printStackTrace()
        }
        return hasil
    }

    /**
     * Membaca daftar lagu dari repo GitHub yang ditulis GitHub Actions:
     * objek {"offset":N,"daftar":[{album,lagu:[...]}]}. Format array
     * lama juga diterima. Hasilnya digabung ke ingatan aplikasi oleh
     * pemanggil; lagu lama di aplikasi tidak pernah dihapus.
     */
    fun bacaDaftarRepo(json: String?): LinkedHashMap<String, MutableList<ModelLagu>> {
        if (json.isNullOrBlank()) return LinkedHashMap()
        // Daftar terbitan kini terenkripsi; dekripsi di belakang layar.
        // Format polos lama tetap diterima selama masa peralihan.
        val bersih = (EnkripsiLagu.dekripsiDaftar(json) ?: json).trim()
        if (bersih.startsWith("[")) return baca(bersih)
        return try {
            val daftar = JSONObject(bersih).optJSONArray("daftar") ?: return LinkedHashMap()
            baca(daftar.toString())
        } catch (e: Exception) {
            e.printStackTrace()
            LinkedHashMap()
        }
    }

    /** Menulis peta album -> daftar lagu menjadi JSON untuk disimpan permanen. */
    fun tulis(ingatan: Map<String, List<ModelLagu>>): String {
        val array = JSONArray()
        for ((namaAlbum, daftarLagu) in ingatan) {
            val laguArray = JSONArray()
            for (lagu in daftarLagu) {
                laguArray.put(
                    JSONObject()
                        .put("judul", lagu.judul)
                        .put("link", lagu.link)
                        .put("tipe", lagu.tipe)
                        .put("id", lagu.id)
                )
            }
            array.put(JSONObject().put("album", namaAlbum).put("lagu", laguArray))
        }
        return array.toString()
    }

    /**
     * Menambah satu lagu ke ingatan. Mengembalikan true bila lagu baru
     * benar-benar ditambahkan, false bila lagu yang sama sudah diingat
     * (tidak berlipat ganda walaupun pesan bot diambil berkali-kali).
     */
    fun tambah(
        ingatan: MutableMap<String, MutableList<ModelLagu>>,
        album: String,
        lagu: ModelLagu
    ): Boolean {
        val namaAlbum = namaAlbumBersih(album)
        val daftar = ingatan.getOrPut(namaAlbum) { mutableListOf() }
        val kunci = kunciIdentitas(lagu.link)
        val indeksLama = daftar.indexOfFirst {
            kunciIdentitas(it.link) == kunci ||
                (lagu.id.isNotBlank() && it.id == lagu.id) ||
                (lagu.id.isNotBlank() && kunciIdentitas(it.link) == lagu.id) ||
                (it.id.isNotBlank() && kunci == it.id)
        }
        if (indeksLama >= 0) {
            // Lagu yang sama: perbarui link ke bentuk terenkripsi
            // terbaru tanpa menggandakan dan tanpa menghilangkan judul.
            val lama = daftar[indeksLama]
            daftar[indeksLama] = lama.copy(
                link = lagu.link, tipe = lagu.tipe,
                id = lagu.id.ifBlank { lama.id }
            )
            return false
        }
        daftar.add(lagu.copy(judul = judulBersih(lagu.judul)))
        return true
    }

    /**
     * Identitas stabil sebuah lagu: ID berkas Google Drive bila tautan
     * Drive (bentuk tautan apa pun untuk berkas yang sama dianggap lagu
     * yang sama), selain itu link-nya sendiri (mis. "telegram:<file_id>"
     * atau path berkas lokal hasil impor/bagikan).
     */
    fun kunciIdentitas(link: String): String {
        val bersih = link.trim()
        DriveLink.extractId(bersih)?.let { return "drive:$it" }
        return bersih
    }

    /** Daftar album beserta jumlah lagunya, untuk layar Musik Karya Saya. */
    fun daftarAlbum(ingatan: Map<String, List<ModelLagu>>): List<ModelAlbum> =
        ingatan.filterValues { it.isNotEmpty() }
            .map { (nama, daftar) -> ModelAlbum(nama, daftar.size) }
}
