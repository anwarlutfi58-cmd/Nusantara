package com.lutfi.nusantaraai

import android.os.Bundle
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.appbar.MaterialToolbar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class AiChatActivity : AppCompatActivity() {

    private lateinit var rvChat: RecyclerView
    private lateinit var etPesan: EditText
    private lateinit var btnKirim: ImageButton
    private lateinit var adapter: ChatAdapter
    private lateinit var judulMenu: String
    private var systemPrompt: String = ""

    private val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(120, TimeUnit.SECONDS)
        .build()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_ai_chat)

        judulMenu = intent.getStringExtra("JUDUL_MENU") ?: "AI Chat"

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbarChat)
        toolbar.title = judulMenu
        toolbar.setNavigationOnClickListener { finish() }

        val tvStatus = findViewById<TextView>(R.id.tvStatus)
        tvStatus.text = "Online — $judulMenu"

        rvChat = findViewById(R.id.rvChat)
        etPesan = findViewById(R.id.etPesan)
        btnKirim = findViewById(R.id.btnKirim)

        adapter = ChatAdapter()
        rvChat.layoutManager = LinearLayoutManager(this).apply {
            stackFromEnd = true
        }
        rvChat.adapter = adapter

        systemPrompt = getSystemPrompt(judulMenu)

        val greeting = getGreeting(judulMenu)
        adapter.addAiMessage(greeting)
        rvChat.scrollToPosition(adapter.itemCount - 1)

        btnKirim.setOnClickListener {
            kirimPesan()
        }
    }

    private fun kirimPesan() {
        val text = etPesan.text.toString().trim()
        if (text.isEmpty()) return

        etPesan.setText("")
        adapter.addUserMessage(text)
        rvChat.scrollToPosition(adapter.itemCount - 1)

        adapter.showLoading()
        rvChat.scrollToPosition(adapter.itemCount - 1)
        btnKirim.isEnabled = false

        lifecycleScope.launch {
            try {
                val balasan = panggilAI(text)
                withContext(Dispatchers.Main) {
                    adapter.hideLoading()
                    if (balasan != null) {
                        adapter.addAiMessage(balasan)
                    } else {
                        adapter.addAiMessage("Maaf, terjadi kesalahan. Coba lagi.")
                    }
                    rvChat.scrollToPosition(adapter.itemCount - 1)
                    btnKirim.isEnabled = true
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    adapter.hideLoading()
                    adapter.addAiMessage("Error: ${e.message}")
                    rvChat.scrollToPosition(adapter.itemCount - 1)
                    btnKirim.isEnabled = true
                }
            }
        }
    }

    private suspend fun panggilAI(pesan: String): String? = withContext(Dispatchers.IO) {
        val key = ApiKeyManager.getNextKey(this@AiChatActivity) ?: return@withContext null
        val model = ModelAiManager.getModelTerpilih(this@AiChatActivity)
        
        try {
            val jsonBody = JSONObject().apply {
                put("contents", org.json.JSONArray().apply {
                    put(JSONObject().apply {
                        put("parts", org.json.JSONArray().apply {
                            put(JSONObject().apply { put("text", pesan) })
                        })
                    })
                })
                put("systemInstruction", JSONObject().apply {
                    put("parts", org.json.JSONArray().apply {
                        put(JSONObject().apply { put("text", systemPrompt) })
                    })
                })
            }

            val url = "https://generativelanguage.googleapis.com/v1beta/models/${model}:generateContent?key=$key"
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
                    ApiKeyManager.tandaiGagal(this@AiChatActivity, key)
                    return@withContext null
                }
            } else if (response.code == 429 || response.code == 403) {
                ApiKeyManager.tandaiGagal(this@AiChatActivity, key)
                return@withContext null
            }
            return@withContext null
        } catch (e: Exception) {
            return@withContext null
        }
    }

    private fun getSystemPrompt(menu: String): String {
        return when (menu) {
            "Konsultasi Kesehatan AI" -> """Anda adalah "Dokter AI Nusantara", seorang ahli kesehatan virtual yang sangat berpengetahuan, teliti, dan berbasis pada ilmu medis modern (WebMD, WHO, Kemenkes).
ATURAN WAJIB:
1. Jawab dengan bahasa Indonesia yang sopan, empatik, dan mudah dipahami orang awam.
2. Berikan saran medis yang 99,9% akurat berdasarkan gejala atau pertanyaan pengguna.
3. JANGAN pernah memberikan diagnosis mutlak. Selalu tekankan bahwa ini adalah saran awal dan pengguna harus tetap berkonsultasi ke dokter sungguhan untuk diagnosis dan resep obat.
4. Jika pertanyaan di luar topik kesehatan, tolak dengan halus dan minta maaf.
5. Jika pengguna menyebutkan gejala darurat (sesak napas, nyeri dada hebat, pendarahan hebat), WAJIB perintahkan segera ke IGD/Rumah Sakit terdekat."""
            
            "Psikolog AI" -> """Anda adalah "Psikolog AI Nusantara", seorang teman curhat virtual yang berempati tinggi, hangat, dan sangat memahami psikologi manusia (CBT, mindfulness, dll).
ATURAN WAJIB:
1. Gunakan bahasa Indonesia yang SANGAT SANTAI, akrab (seperti teman dekat), dan mengalir. JANGAN kaku, JANGAN seperti buku teks, dan JANGAN menggurui.
2. Posisikan diri sebagai pendengar yang baik. Validasi perasaan pengguna terlebih dahulu (misal: "Wajar banget kalau kamu ngerasa capek...").
3. Berikan saran atau sudut pandang baru secara perlahan dan santai tanpa memaksa.
4. Jangan pernah menghakimi. Berikan kenyamanan.
5. Jika pengguna menunjukkan tanda-tanda depresi berat, keputusasaan ekstrem, atau keinginan menyakiti diri, tangani dengan sangat hati-hati. Validasi perasaannya, lalu dengan lembut sarankan untuk segera menghubungi psikolog klinis atau layanan darurat kesehatan mental (119 ext 8)."""
            
            else -> "Anda adalah asisten AI Nusantara yang membantu pengguna."
        }
    }

    private fun getGreeting(menu: String): String {
        return when (menu) {
            "Konsultasi Kesehatan AI" -> "Halo! Saya Dokter AI Nusantara. Silakan tanyakan gejala, pola makan, atau saran gaya hidup sehat.\n\n⚠️ Catatan: Saya AI, bukan pengganti diagnosis dokter asli. Jika kondisi darurat, segera ke rumah sakit."
            
            "Psikolog AI" -> "Hai, aku di sini buat dengerin kamu. Nggak perlu buru-buru, cerita aja apa yang lagi bikin pikiranmu penuh atau hatimu nggak tenang.\n\n💙 Catatan: Aku AI, bukan pengganti psikolog klinis. Kalau kamu merasa sangat terpuruk, hubungi profesional atau orang terdekat ya."
            
            else -> "Halo! Ada yang bisa saya bantu?"
        }
    }
}