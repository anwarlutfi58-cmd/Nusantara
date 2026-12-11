package com.lutfi.nusantaraai

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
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

class AiGeneratorActivity : AppCompatActivity() {

    private lateinit var menuType: String
    private lateinit var formLirik: View
    private lateinit var formEmail: View
    private lateinit var formTranslate: View
    private lateinit var loadingLayout: View
    private lateinit var cardResult: MaterialCardView
    private lateinit var tvHasil: TextView
    private lateinit var btnGenerate: Button

    private lateinit var layoutJumlahKataNonLirik: View
    private lateinit var layoutStrukturLirik: View
    private lateinit var containerStrukturLirik: LinearLayout
    private lateinit var spinJumlahKata: Spinner
    private lateinit var spinLirikJenis: Spinner

    private val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(120, TimeUnit.SECONDS)
        .build()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_ai_generator)

        menuType = intent.getStringExtra("JUDUL_MENU") ?: "Studio Lirik"

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbarGen)
        toolbar.title = menuType
        toolbar.setNavigationOnClickListener { finish() }

        findViewById<TextView>(R.id.tvJudulGen).text = menuType
        formLirik = findViewById(R.id.formLirik)
        formEmail = findViewById(R.id.formEmail)
        formTranslate = findViewById(R.id.formTranslate)
        loadingLayout = findViewById(R.id.loadingLayout)
        cardResult = findViewById(R.id.cardResult)
        tvHasil = findViewById(R.id.tvHasilGen)
        btnGenerate = findViewById(R.id.btnGenerate)

        layoutJumlahKataNonLirik = findViewById(R.id.layoutJumlahKataNonLirik)
        layoutStrukturLirik = findViewById(R.id.layoutStrukturLirik)
        containerStrukturLirik = findViewById(R.id.containerStrukturLirik)
        spinJumlahKata = findViewById(R.id.spinJumlahKata)
        spinLirikJenis = findViewById(R.id.spinLirikJenis)

        setupForm()
        setupIcons()

        btnGenerate.setOnClickListener { generate() }
        findViewById<Button>(R.id.btnCopyResult).setOnClickListener { copyResult() }
        
        findViewById<Button>(R.id.btnTambahBagian).setOnClickListener {
            tambahBagianLirik("Verse")
        }
    }

    private fun setupIcons() {
        val iv = findViewById<ImageView>(R.id.ivIconGen)
        val sub = findViewById<TextView>(R.id.tvSubJudulGen)
        when (menuType) {
            "Studio Lirik" -> {
                iv.setImageResource(android.R.drawable.ic_menu_edit)
                sub.text = "Buat lirik, puisi, atau kata mutiara"
            }
            "Email Pro" -> {
                iv.setImageResource(android.R.drawable.ic_dialog_email)
                sub.text = "Buat draf email profesional"
            }
            "Translator" -> {
                iv.setImageResource(android.R.drawable.ic_menu_sort_alphabetically)
                sub.text = "Terjemahkan teks ke berbagai bahasa"
            }
        }
    }

    private fun setupForm() {
        when (menuType) {
            "Studio Lirik" -> {
                formLirik.visibility = View.VISIBLE
                val jenisKonten = arrayOf("Lirik Lagu", "Puisi / Sastra", "Kata Mutiara", "Kata Bijak", "Kata Hikmah", "Pantun", "Prompt Musik (Suno)")
                spinLirikJenis.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, jenisKonten)
                
                val adapterJumlahKata = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, arrayOf("50 kata", "150 kata", "250 kata"))
                spinJumlahKata.adapter = adapterJumlahKata

                spinLirikJenis.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                    override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                        val selected = jenisKonten[position]
                        if (selected == "Lirik Lagu" || selected == "Prompt Musik (Suno)") {
                            layoutStrukturLirik.visibility = View.VISIBLE
                            layoutJumlahKataNonLirik.visibility = View.GONE
                        } else {
                            layoutStrukturLirik.visibility = View.GONE
                            layoutJumlahKataNonLirik.visibility = View.VISIBLE
                        }
                    }
                    override fun onNothingSelected(parent: AdapterView<*>?) {}
                }
            }
            "Email Pro" -> {
                formEmail.visibility = View.VISIBLE
                val spinner = findViewById<Spinner>(R.id.spinEmailGaya)
                spinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item,
                    arrayOf("Formal & Profesional", "Ramah & Kasual", "Tegas & Langsung"))
            }
            "Translator" -> {
                formTranslate.visibility = View.VISIBLE
                val spinner = findViewById<Spinner>(R.id.spinTransBahasa)
                spinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item,
                    arrayOf("Indonesia", "Inggris (English)", "Jawa (Ngoko)", "Sunda (Lemes)", "Arab", "Mandarin", "Jepang", "Korea"))
            }
        }
    }

    private fun tambahBagianLirik(defaultNama: String) {
        val row = LayoutInflater.from(this).inflate(R.layout.item_lirik_bagian, containerStrukturLirik, false)
        
        val spinNama = row.findViewById<Spinner>(R.id.spinBagianNama)
        val spinParagraf = row.findViewById<Spinner>(R.id.spinParagraf)
        val spinKata = row.findViewById<Spinner>(R.id.spinKataPerParagraf)
        val btnHapus = row.findViewById<ImageButton>(R.id.btnHapusBagian)
        val layoutParagraf = row.findViewById<View>(R.id.layoutParagraf)
        val layoutTeksManual = row.findViewById<View>(R.id.layoutTeksManual)

        val daftarBagian = arrayOf("Intro", "Instrumental", "Verse", "Pre-chorus", "Chorus", "Post-chorus", "Bridge", "Outro", "Ending", "Spoken")
        spinNama.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, daftarBagian)
        
        val indexDefault = daftarBagian.indexOf(defaultNama)
        if (indexDefault >= 0) spinNama.setSelection(indexDefault)

        spinParagraf.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, arrayOf("2 Paragraf", "4 Paragraf", "6 Paragraf"))
        spinKata.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, arrayOf("4 Kata", "5 Kata", "6 Kata"))

        fun updateVisibility(namaBagian: String) {
            if (namaBagian in listOf("Intro", "Instrumental", "Outro", "Ending", "Spoken")) {
                layoutParagraf.visibility = View.GONE
                layoutTeksManual.visibility = View.VISIBLE
            } else {
                layoutParagraf.visibility = View.VISIBLE
                layoutTeksManual.visibility = View.GONE
            }
        }

        spinNama.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                updateVisibility(daftarBagian[position])
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        updateVisibility(defaultNama)

        btnHapus.setOnClickListener {
            containerStrukturLirik.removeView(row)
        }

        containerStrukturLirik.addView(row)
    }

    private fun generate() {
        val prompt = buildPrompt() ?: return
        val systemPrompt = getSystemPrompt()

        cardResult.visibility = View.GONE
        loadingLayout.visibility = View.VISIBLE
        btnGenerate.isEnabled = false

        lifecycleScope.launch {
            try {
                val hasil = panggilAI(prompt, systemPrompt)
                loadingLayout.visibility = View.GONE
                btnGenerate.isEnabled = true
                if (hasil != null) {
                    tvHasil.text = hasil
                    cardResult.visibility = View.VISIBLE
                } else {
                    Toast.makeText(this@AiGeneratorActivity, "Gagal generate. Coba lagi.", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                loadingLayout.visibility = View.GONE
                btnGenerate.isEnabled = true
                Toast.makeText(this@AiGeneratorActivity, "Error: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun buildPrompt(): String? {
        return when (menuType) {
            "Studio Lirik" -> {
                val jenis = spinLirikJenis.selectedItem.toString()
                val topik = findViewById<EditText>(R.id.etLirikTopik).text.toString().trim()
                if (topik.isEmpty()) { Toast.makeText(this, "Isi topik dulu", Toast.LENGTH_SHORT).show(); return null }
                
                if (jenis == "Lirik Lagu" || jenis == "Prompt Musik (Suno)") {
                    if (containerStrukturLirik.childCount == 0) {
                        Toast.makeText(this, "Tambahkan minimal 1 struktur lagu", Toast.LENGTH_SHORT).show()
                        return null
                    }
                    val sb = StringBuilder()
                    sb.append("Buatkan $jenis tentang: \"$topik\".\n")
                    sb.append("Ikuti struktur lagu berikut ini dengan ketat:\n")
                    
                    for (i in 0 until containerStrukturLirik.childCount) {
                        val row = containerStrukturLirik.getChildAt(i)
                        val nama = row.findViewById<Spinner>(R.id.spinBagianNama).selectedItem.toString()
                        val paragraf = row.findViewById<Spinner>(R.id.spinParagraf).selectedItem.toString()
                        val kata = row.findViewById<Spinner>(R.id.spinKataPerParagraf).selectedItem.toString()
                        val teksManual = row.findViewById<EditText>(R.id.etTeksManual).text.toString().trim()
                        
                        sb.append("- [$nama] ")
                        if (nama in listOf("Intro", "Instrumental", "Outro", "Ending", "Spoken")) {
                            if (teksManual.isNotEmpty()) {
                                sb.append("dengan teks/keterangan: \"$teksManual\"\n")
                            } else {
                                sb.append("(tanpa teks, hanya keterangan instrumen)\n")
                            }
                        } else {
                            sb.append("($paragraf, $kata per baris)\n")
                        }
                    }
                    sb.append("HANYA berikan teks liriknya saja tanpa penjelasan pembuka/penutup.")
                    return sb.toString()
                } else {
                    val jumlahKata = spinJumlahKata.selectedItem.toString()
                    return "Buatkan $jenis tentang: \"$topik\". Panjang teks sekitar $jumlahKata. HANYA berikan teks hasilnya saja tanpa penjelasan."
                }
            }
            "Email Pro" -> {
                val maksud = findViewById<EditText>(R.id.etEmailMaksud).text.toString().trim()
                val gaya = findViewById<Spinner>(R.id.spinEmailGaya).selectedItem.toString()
                if (maksud.isEmpty()) { Toast.makeText(this, "Isi maksud email dulu", Toast.LENGTH_SHORT).show(); return null }
                "Buatkan draf email dengan gaya bahasa $gaya. Poin utama: $maksud"
            }
            "Translator" -> {
                val bahasa = findViewById<Spinner>(R.id.spinTransBahasa).selectedItem.toString()
                val teks = findViewById<EditText>(R.id.etTransTeks).text.toString().trim()
                if (teks.isEmpty()) { Toast.makeText(this, "Isi teks dulu", Toast.LENGTH_SHORT).show(); return null }
                "Terjemahkan teks berikut ke bahasa $bahasa. HANYA berikan hasil terjemahannya: \"$teks\""
            }
            else -> null
        }
    }

    private fun getSystemPrompt(): String {
        return when (menuType) {
            "Studio Lirik" -> "Anda adalah penulis kreatif profesional. Berikan hasil langsung tanpa pembuka/penutup."
            "Email Pro" -> "Anda adalah asisten penulis email profesional. Berikan hanya teks email (Subjek dan Isi), tanpa penjelasan pembuka atau penutup."
            "Translator" -> "Anda adalah penerjemah profesional. Berikan hasil terjemahan langsung tanpa penjelasan."
            else -> "Anda adalah asisten AI Nusantara."
        }
    }

    private suspend fun panggilAI(prompt: String, systemPrompt: String): String? = withContext(Dispatchers.IO) {
        val key = ApiKeyManager.getNextKey(this@AiGeneratorActivity) ?: return@withContext null
        val model = ModelAiManager.getModelTerpilih(this@AiGeneratorActivity)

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
                    ApiKeyManager.tandaiGagal(this@AiGeneratorActivity, key)
                    return@withContext null
                }
            } else if (response.code == 429 || response.code == 403) {
                ApiKeyManager.tandaiGagal(this@AiGeneratorActivity, key)
                return@withContext null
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