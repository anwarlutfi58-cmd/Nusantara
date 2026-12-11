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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit

class NovelActivity : AppCompatActivity() {

    private val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(120, TimeUnit.SECONDS)
        .build()

    private lateinit var spinGenre: Spinner
    private lateinit var spinGaya: Spinner
    private lateinit var spinMcNegara: Spinner
    private lateinit var spinMcGender: Spinner
    private lateinit var spinMcName: Spinner
    private lateinit var spinMcTrait: Spinner
    private lateinit var spinEnemyNegara: Spinner
    private lateinit var spinEnemyGender: Spinner
    private lateinit var spinEnemyName: Spinner
    private lateinit var spinEnemyTrait: Spinner
    private lateinit var switchHarem: Switch
    private lateinit var containerHarem: LinearLayout
    private lateinit var spinHaremNegara: Spinner
    private lateinit var spinHaremCount: Spinner
    private lateinit var containerHaremKarakter: LinearLayout
    private lateinit var spinPov: Spinner
    private lateinit var spinKata: Spinner
    private lateinit var spinTotalBab: Spinner

    private val listGender = arrayOf("Laki-laki", "Perempuan")
    private val listHaremCount = arrayOf("1 Wanita", "2 Wanita", "3 Wanita", "4 Wanita", "5 Wanita")

    private var currentChapter = 1
    private var storyHistory = mutableListOf<String>()
    private var currentParams: Map<String, String> = emptyMap()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_novel)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbarNovel)
        toolbar.setNavigationOnClickListener { finish() }

        spinGenre = findViewById(R.id.spinGenre)
        spinGaya = findViewById(R.id.spinGaya)
        spinMcNegara = findViewById(R.id.spinMcNegara)
        spinMcGender = findViewById(R.id.spinMcGender)
        spinMcName = findViewById(R.id.spinMcName)
        spinMcTrait = findViewById(R.id.spinMcTrait)
        spinEnemyNegara = findViewById(R.id.spinEnemyNegara)
        spinEnemyGender = findViewById(R.id.spinEnemyGender)
        spinEnemyName = findViewById(R.id.spinEnemyName)
        spinEnemyTrait = findViewById(R.id.spinEnemyTrait)
        switchHarem = findViewById(R.id.switchHarem)
        containerHarem = findViewById(R.id.containerHarem)
        spinHaremNegara = findViewById(R.id.spinHaremNegara)
        spinHaremCount = findViewById(R.id.spinHaremCount)
        containerHaremKarakter = findViewById(R.id.containerHaremKarakter)
        spinPov = findViewById(R.id.spinPov)
        spinKata = findViewById(R.id.spinKata)
        spinTotalBab = findViewById(R.id.spinTotalBab)

        setupDropdowns()
        setupListeners()

        findViewById<Button>(R.id.btnGenerate).setOnClickListener { mulaiGenerate() }
        findViewById<Button>(R.id.btnPrevBab).setOnClickListener { navigateChapter(-1) }
        findViewById<Button>(R.id.btnNextBab).setOnClickListener { navigateChapter(1) }
        findViewById<Button>(R.id.btnCopyBab).setOnClickListener { copyChapter() }
        findViewById<Button>(R.id.btnUpdateBab).setOnClickListener { regenerateChapter() }
        findViewById<Button>(R.id.btnKembaliForm).setOnClickListener { showForm() }
    }

    private fun setupDropdowns() {
        spinGenre.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, DataNovel.THEMES)
        spinGaya.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, DataNovel.STYLES)
        spinMcTrait.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, DataNovel.TRAITS)
        spinEnemyTrait.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, DataNovel.TRAITS)
        spinPov.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, DataNovel.POV)
        spinKata.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, DataNovel.WORD_COUNT)
        spinTotalBab.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, DataNovel.TOTAL_CHAPTERS)

        spinKata.setSelection(3)
        spinTotalBab.setSelection(1)

        spinMcNegara.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, DataNovel.NEGARA)
        spinEnemyNegara.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, DataNovel.NEGARA)
        spinHaremNegara.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, DataNovel.NEGARA)
        
        spinMcGender.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, listGender)
        spinEnemyGender.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, listGender)
        
        spinHaremCount.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, listHaremCount)
        spinHaremCount.setSelection(1)

        updateMcNames()
        updateEnemyNames()
        renderHaremDropdowns()
    }

    private fun setupListeners() {
        spinMcNegara.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(p0: AdapterView<*>?, p1: View?, p2: Int, p3: Long) { updateMcNames() }
            override fun onNothingSelected(p0: AdapterView<*>?) {}
        }
        spinMcGender.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(p0: AdapterView<*>?, p1: View?, p2: Int, p3: Long) { updateMcNames() }
            override fun onNothingSelected(p0: AdapterView<*>?) {}
        }
        spinEnemyNegara.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(p0: AdapterView<*>?, p1: View?, p2: Int, p3: Long) { updateEnemyNames() }
            override fun onNothingSelected(p0: AdapterView<*>?) {}
        }
        spinEnemyGender.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(p0: AdapterView<*>?, p1: View?, p2: Int, p3: Long) { updateEnemyNames() }
            override fun onNothingSelected(p0: AdapterView<*>?) {}
        }

        switchHarem.setOnCheckedChangeListener { _, isChecked ->
            containerHarem.visibility = if (isChecked) View.VISIBLE else View.GONE
            if (isChecked) renderHaremDropdowns()
        }

        spinHaremNegara.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(p0: AdapterView<*>?, p1: View?, p2: Int, p3: Long) { renderHaremDropdowns() }
            override fun onNothingSelected(p0: AdapterView<*>?) {}
        }
        spinHaremCount.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(p0: AdapterView<*>?, p1: View?, p2: Int, p3: Long) { renderHaremDropdowns() }
            override fun onNothingSelected(p0: AdapterView<*>?) {}
        }
    }

    private fun updateMcNames() {
        val negara = spinMcNegara.selectedItem.toString()
        val gender = spinMcGender.selectedItem.toString()
        val names = DataNovel.NAMES[negara]?.get(gender) ?: emptyList()
        spinMcName.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, names)
    }

    private fun updateEnemyNames() {
        val negara = spinEnemyNegara.selectedItem.toString()
        val gender = spinEnemyGender.selectedItem.toString()
        val names = DataNovel.NAMES[negara]?.get(gender) ?: emptyList()
        spinEnemyName.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, names)
    }

    private fun renderHaremDropdowns() {
        containerHaremKarakter.removeAllViews()
        val negara = spinHaremNegara.selectedItem.toString()
        val jumlah = spinHaremCount.selectedItemPosition + 1
        val names = DataNovel.NAMES[negara]?.get("Perempuan") ?: emptyList()

        for (i in 0 until jumlah) {
            // PERBAIKAN: Menggunakan layout item_harem.xml yang benar
            val row = LayoutInflater.from(this).inflate(R.layout.item_harem, containerHaremKarakter, false)
            
            val tvLabel = row.findViewById<TextView>(R.id.tvHaremLabel)
            val spinName = row.findViewById<Spinner>(R.id.spinHaremName)
            val spinTrait = row.findViewById<Spinner>(R.id.spinHaremTrait)

            tvLabel.text = "Harem #${i+1}"
            
            spinName.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, names)
            if (names.isNotEmpty()) spinName.setSelection(i % names.size)
            
            spinTrait.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, DataNovel.HAREM_TRAITS)
            if (DataNovel.HAREM_TRAITS.isNotEmpty()) spinTrait.setSelection(i % DataNovel.HAREM_TRAITS.size)

            containerHaremKarakter.addView(row)
        }
    }

    private fun showForm() {
        findViewById<View>(R.id.formNovel).visibility = View.VISIBLE
        findViewById<View>(R.id.loadingNovel).visibility = View.GONE
        findViewById<View>(R.id.readerNovel).visibility = View.GONE
    }

    private fun showLoading() {
        findViewById<View>(R.id.formNovel).visibility = View.GONE
        findViewById<View>(R.id.loadingNovel).visibility = View.VISIBLE
        findViewById<View>(R.id.readerNovel).visibility = View.GONE
    }

    private fun showReader() {
        findViewById<View>(R.id.formNovel).visibility = View.GONE
        findViewById<View>(R.id.loadingNovel).visibility = View.GONE
        findViewById<View>(R.id.readerNovel).visibility = View.VISIBLE
    }

    private fun mulaiGenerate() {
        val genre = spinGenre.selectedItem.toString()
        val gaya = spinGaya.selectedItem.toString()
        val mcNegara = spinMcNegara.selectedItem.toString()
        val mcGender = spinMcGender.selectedItem.toString()
        val mc = spinMcName.selectedItem?.toString() ?: "Arya"
        val mcTrait = spinMcTrait.selectedItem.toString()
        val enemyNegara = spinEnemyNegara.selectedItem.toString()
        val enemyGender = spinEnemyGender.selectedItem.toString()
        val enemy = spinEnemyName.selectedItem?.toString() ?: "Raja Kegelapan"
        val enemyTrait = spinEnemyTrait.selectedItem.toString()
        val pov = spinPov.selectedItem.toString()
        val kata = spinKata.selectedItem.toString()
        val total = spinTotalBab.selectedItem.toString().split(" ")[0]

        var haremStr = ""
        if (switchHarem.isChecked) {
            for (i in 0 until containerHaremKarakter.childCount) {
                val row = containerHaremKarakter.getChildAt(i) as LinearLayout
                val spinName = row.findViewById<Spinner>(R.id.spinHaremName)
                val spinTrait = row.findViewById<Spinner>(R.id.spinHaremTrait)
                
                val nama = spinName.selectedItem?.toString() ?: "Gadis"
                val sifat = spinTrait.selectedItem?.toString() ?: "Misterius"
                haremStr += "- $nama ($sifat)\n"
            }
        }

        currentParams = mapOf(
            "genre" to genre, "gaya" to gaya, "mc" to mc, "mcTrait" to mcTrait,
            "mcNegara" to mcNegara, "mcGender" to mcGender,
            "enemy" to enemy, "enemyTrait" to enemyTrait,
            "enemyNegara" to enemyNegara, "enemyGender" to enemyGender,
            "pov" to pov, "kata" to kata, "total" to total,
            "harem" to haremStr
        )
        currentChapter = 1
        storyHistory.clear()

        showLoading()
        generateChapter(1)
    }

    private fun generateChapter(chapterNum: Int) {
        lifecycleScope.launch {
            val p = currentParams
            val key = ApiKeyManager.getNextKey(this@NovelActivity)
            if (key == null) {
                Toast.makeText(this@NovelActivity, "API Key kosong", Toast.LENGTH_SHORT).show()
                showForm(); return@launch
            }

            val sysPrompt = "Anda penulis novel profesional. Gaya: ${p["gaya"]}. Bahasa Indonesia natural."
            val konteksSebelumnya = if (storyHistory.isNotEmpty()) "Lanjutkan dari: ${storyHistory.last().takeLast(800)}" else "Ini bab pertama."
            
            var haremInfo = ""
            if (!p["harem"].isNullOrBlank()) {
                haremInfo = "Cerita Harem dengan karakter:\n${p["harem"]}"
            }

            val userPrompt = "Tulis Bab $chapterNum dari ${p["total"]}. Genre: ${p["genre"]}. MC: ${p["mc"]} (${p["mcTrait"]}, ${p["mcNegara"]}/${p["mcGender"]}). Musuh: ${p["enemy"]} (${p["enemyTrait"]}, ${p["enemyNegara"]}/${p["enemyGender"]}). POV: ${p["pov"]}. Target ${p["kata"]}. $haremInfo $konteksSebelumnya. Langsung tulis cerita tanpa pembuka."

            try {
                val jsonBody = JSONObject().apply {
                    put("contents", org.json.JSONArray().apply {
                        put(JSONObject().apply { put("parts", org.json.JSONArray().apply { put(JSONObject().apply { put("text", userPrompt) }) }) })
                    })
                    put("systemInstruction", JSONObject().apply {
                        put("parts", org.json.JSONArray().apply { put(JSONObject().apply { put("text", sysPrompt) }) })
                    })
                }
                val url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-1.5-flash:generateContent?key=$key"
                val req = Request.Builder().url(url)
                    .post(jsonBody.toString().toRequestBody("application/json".toMediaType())).build()
                val res = withContext(Dispatchers.IO) { client.newCall(req).execute() }
                val body = res.body?.string() ?: ""

                if (res.isSuccessful) {
                    val json = JSONObject(body)
                    if (json.has("candidates")) {
                        val text = json.getJSONArray("candidates").getJSONObject(0)
                            .getJSONObject("content").getJSONArray("parts").getJSONObject(0).getString("text")
                        storyHistory.add(text)
                        withContext(Dispatchers.Main) { tampilkanChapter(chapterNum, text) }
                    } else {
                        ApiKeyManager.tandaiGagal(this@NovelActivity, key)
                        withContext(Dispatchers.Main) { generateChapter(chapterNum) }
                    }
                } else {
                    ApiKeyManager.tandaiGagal(this@NovelActivity, key)
                    withContext(Dispatchers.Main) { generateChapter(chapterNum) }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@NovelActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                    showForm()
                }
            }
        }
    }

    private fun tampilkanChapter(num: Int, teks: String) {
        findViewById<TextView>(R.id.tvJudulNovel).text = "${currentParams["mc"]} vs ${currentParams["enemy"]} - ${currentParams["genre"]}"
        findViewById<TextView>(R.id.tvNomorBab).text = "Bab $num dari ${currentParams["total"]}"
        findViewById<TextView>(R.id.tvIsiNovel).text = teks
        showReader()
    }

    private fun navigateChapter(dir: Int) {
        val nextCh = currentChapter + dir
        val total = currentParams["total"]?.toIntOrNull() ?: 100
        if (nextCh < 1 || nextCh > total) {
            Toast.makeText(this, "Tidak bisa lanjut", Toast.LENGTH_SHORT).show(); return
        }
        currentChapter = nextCh
        if (nextCh <= storyHistory.size) {
            tampilkanChapter(nextCh, storyHistory[nextCh - 1])
        } else {
            showLoading()
            generateChapter(nextCh)
        }
    }

    private fun regenerateChapter() {
        if (currentChapter > storyHistory.size) return
        showLoading()
        generateChapter(currentChapter)
    }

    private fun copyChapter() {
        val teks = findViewById<TextView>(R.id.tvIsiNovel).text.toString()
        val cb = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        cb.setPrimaryClip(ClipData.newPlainText("Novel", teks))
        Toast.makeText(this, "Bab disalin!", Toast.LENGTH_SHORT).show()
    }
}