package com.lutfi.nusantaraai

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.card.MaterialCardView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class MusikProActivity : AppCompatActivity() {

    private var modeAktif = "JUDUL_LAGU"

    private lateinit var cardTabJudul: MaterialCardView
    private lateinit var cardTabAlbum: MaterialCardView
    private lateinit var cardTabDeskripsi: MaterialCardView
    private lateinit var cardTabTips: MaterialCardView
    private lateinit var tvLabelInput: TextView
    private lateinit var etInput: EditText
    private lateinit var loading: View
    private lateinit var cardHasil: MaterialCardView
    private lateinit var tvHasil: TextView

    private val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(120, TimeUnit.SECONDS)
        .build()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_musik_pro)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbarMusik)
        toolbar.setNavigationOnClickListener { finish() }

        cardTabJudul = findViewById(R.id.cardTabJudul)
        cardTabAlbum = findViewById(R.id.cardTabAlbum)
        cardTabDeskripsi = findViewById(R.id.cardTabDeskripsi)
        cardTabTips = findViewById(R.id.cardTabTips)
        tvLabelInput = findViewById(R.id.tvLabelInput)
        etInput = findViewById(R.id.etInputMusik)
        loading = findViewById(R.id.loadingMusik)
        cardHasil = findViewById(R.id.cardHasilMusik)
        tvHasil = findViewById(R.id.tvHasilMusik)

        cardTabJudul.setOnClickListener { pilihMode("JUDUL_LAGU") }
        cardTabAlbum.setOnClickListener { pilihMode("JUDUL_ALBUM") }
        cardTabDeskripsi.setOnClickListener { pilihMode("DESKRIPSI") }
        cardTabTips.setOnClickListener { pilihMode("TIPS") }

        findViewById<Button>(R.id.btnGenerateMusik).setOnClickListener { generate() }
        findViewById<Button>(R.id.btnCopyMusik).setOnClickListener { copyResult() }

        pilihMode("JUDUL_LAGU")
    }

    private fun pilihMode(mode: String) {
        modeAktif = mode
        resetTabStyle()

        when (mode) {
            "JUDUL_LAGU" -> {
                cardTabJudul.setCardBackgroundColor(0xFF0EA5E9.toInt())
                tvLabelInput.text = "Masukkan Penggalan Lirik / Tema Lagu"
                etInput.hint = "Contoh: Malam yang sepi, aku sendiri menatap bintang..."
                etInput.setText("")
            }
            "JUDUL_ALBUM" -> {
                cardTabAlbum.setCardBackgroundColor(0xFF0EA5E9.toInt())
                tvLabelInput.text = "Masukkan Daftar Judul Lagu / Konsep Album"
                etInput.hint = "Contoh: 1. Patah Hati, 2. Bangkit, 3. Berjalan Jauh..."
                etInput.setText("")
            }
            "DESKRIPSI" -> {
                cardTabDeskripsi.setCardBackgroundColor(0xFF0EA5E9.toInt())
                tvLabelInput.text = "Masukkan Informasi Lagu (Judul, Genre, Inspirasi)"
                etInput.hint = "Contoh: Judul: Senja di Jakarta. Genre: Indie Pop..."
                etInput.setText("")
            }
            "TIPS" -> {
                cardTabTips.setCardBackgroundColor(0xFF0EA5E9.toInt())
                tvLabelInput.text = "Tips Promosi (Kosongkan input, klik Generate)"
                etInput.hint = "Tidak perlu diisi. Klik Generate untuk strategi promosi."
                etInput.setText("")
            }
        }
        cardHasil.visibility = View.GONE
    }

    private fun resetTabStyle() {
        cardTabJudul.setCardBackgroundColor(0xFF1E293B.toInt())
        cardTabAlbum.setCardBackgroundColor(0xFF1E293B.toInt())
        cardTabDeskripsi.setCardBackgroundColor(0xFF1E293B.toInt())
        cardTabTips.setCardBackgroundColor(0xFF1E293B.toInt())
    }

    private fun generate() {
        val input = etInput.text.toString().trim()
        val prompt = when (modeAktif) {
            "JUDUL_LAGU" -> {
                if (input.isEmpty()) { Toast.makeText(this, "Isi lirik/tema dulu", Toast.LENGTH_SHORT).show(); return }
                "Berdasarkan penggalan lirik atau tema berikut, berikan 7 saran judul lagu yang estetik, tidak pasaran, komersial, dan relevan. Berikan sedikit alasan singkat untuk setiap judul.\n\nLirik/Tema: \"$input\""
            }
            "JUDUL_ALBUM" -> {
                if (input.isEmpty()) { Toast.makeText(this, "Isi daftar lagu/konsep dulu", Toast.LENGTH_SHORT).show(); return }
                "Berdasarkan daftar lagu atau konsep berikut, berikan 5 saran judul Album / EP yang tematik, kuat, dan mudah diingat. Berikan filosofi singkat.\n\nKonsep/Lagu: \"$input\""
            }
            "DESKRIPSI" -> {
                if (input.isEmpty()) { Toast.makeText(this, "Isi detail lagu dulu", Toast.LENGTH_SHORT).show(); return }
                "Buatkan Press Release atau deskripsi rilis musik profesional, natural, humanis, dan TIDAK kaku. Format 2-3 paragraf. Hindari klise robotik. Gunakan bahasa PR musik modern.\n\nInformasi karya: \"$input\""
            }
            "TIPS" -> "Berikan 5 strategi pemasaran musik digital modern yang paling efektif, realistis, dan praktis bagi musisi independen agar lagu mereka mendapatkan banyak pendengar organik. Bahas playlisting, social media hooks (TikTok/Reels), komunitas, atau growth hack lainnya secara profesional."
            else -> return
        }

        cardHasil.visibility = View.GONE
        loading.visibility = View.VISIBLE

        lifecycleScope.launch {
            try {
                val hasil = panggilAI(prompt)
                loading.visibility = View.GONE
                if (hasil != null) {
                    tvHasil.text = hasil
                    cardHasil.visibility = View.VISIBLE
                } else {
                    Toast.makeText(this@MusikProActivity, "Gagal. Coba lagi.", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                loading.visibility = View.GONE
                Toast.makeText(this@MusikProActivity, "Error: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private suspend fun panggilAI(prompt: String): String? = withContext(Dispatchers.IO) {
        val key = ApiKeyManager.getNextKey(this@MusikProActivity) ?: return@withContext null
        val systemPrompt = "Anda adalah pakar A&R (Artists and Repertoire), music publicist, dan pemasar musik tingkat dunia. Berikan saran yang profesional, relevan, humanis, dan tidak kaku. Hindari gaya bahasa robotik."

        try {
            val jsonBody = JSONObject().apply {
                put("contents", org.json.JSONArray().apply {
                    put(JSONObject().apply {
                        put("parts", org.json.JSONArray().apply {
                            put(JSONObject().apply { put("text", prompt) })
                        })
                    })
                })
                put("systemInstruction", JSONObject().apply {
                    put("parts", org.json.JSONArray().apply {
                        put(JSONObject().apply { put("text", systemPrompt) })
                    })
                })
            }

            val url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-1.5-flash:generateContent?key=$key"
            val request = Request.Builder()
                .url(url)
                .post(jsonBody.toString().toRequestBody("application/json".toMediaType()))
                .build()

            val response = client.newCall(request).execute()
            val body = response.body?.string() ?: ""

            if (response.isSuccessful) {
                val json = JSONObject(body)
                if (json.has("candidates")) {
                    return@withContext json.getJSONArray("candidates")
                        .getJSONObject(0).getJSONObject("content")
                        .getJSONArray("parts").getJSONObject(0).getString("text")
                } else {
                    ApiKeyManager.tandaiGagal(this@MusikProActivity, key)
                    return@withContext null
                }
            }
            return@withContext null
        } catch (e: Exception) {
            return@withContext null
        }
    }

    private fun copyResult() {
        val text = tvHasil.text.toString()
        val cb = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cb.setPrimaryClip(ClipData.newPlainText("Hasil AI", text))
        Toast.makeText(this, "Teks berhasil disalin!", Toast.LENGTH_SHORT).show()
    }
}