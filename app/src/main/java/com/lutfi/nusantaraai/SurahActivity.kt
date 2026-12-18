package com.lutfi.nusantaraai

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.appbar.MaterialToolbar
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject

class SurahActivity : AppCompatActivity() {

    private lateinit var rvAyat: RecyclerView
    private lateinit var adapterAyat: AdapterAyat
    private lateinit var toolbar: MaterialToolbar
    private var nomorSurahAktif = 1
    private var currentNamaSurah = ""
    private var isPlaying = false
    private var listAyatGlobal: List<ModelAyat> = emptyList()
    private var mode = "TEKS"
    private var ayatAktif = 1
    private var qoriId = ""
    private var ayatMulai = 1
    private var textSize = 24f
    private var textColor = Color.WHITE

    private val audioReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == "AUDIO_STATE_UPDATE") {
                val title = intent.getStringExtra("TITLE") ?: ""
                if (mode == "TEKS") {
                    val parts = title.split(" Ayat ")
                    if (parts.isNotEmpty()) {
                        val namaSuratBaru = parts[0]
                        val ayatNumber = parts.getOrNull(1)?.toIntOrNull() ?: 1
                        ayatAktif = ayatNumber
                        if (namaSuratBaru != currentNamaSurah) {
                            currentNamaSurah = namaSuratBaru
                            nomorSurahAktif = DataQuran.ambilDataSurah().find { it.nama == namaSuratBaru }?.nomor ?: 1
                            muatAyatKeUI(nomorSurahAktif, ayatNumber)
                        } else {
                            adapterAyat.setHighlight(ayatNumber - 1)
                            rvAyat.smoothScrollToPosition(ayatNumber - 1)
                        }
                    }
                } else if (mode == "FULL") {
                    val namaSuratBaru = title.replace(" (Full Surat)", "")
                    if (namaSuratBaru != currentNamaSurah) {
                        currentNamaSurah = namaSuratBaru
                        nomorSurahAktif = DataQuran.ambilDataSurah().find { it.nama == namaSuratBaru }?.nomor ?: 1
                        muatAyatKeUI(nomorSurahAktif, 0)
                    }
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_surah)

        nomorSurahAktif = intent.getIntExtra("NOMOR_SURAH", 1)
        currentNamaSurah = intent.getStringExtra("NAMA_SURAH") ?: "Surah"
        mode = intent.getStringExtra("MODE") ?: "TEKS"
        qoriId = intent.getStringExtra("QORI_ID") ?: "Alafasy_128kbps"
        // Hasil pencarian per ayat: langsung bunyi di ayat itu.
        ayatMulai = intent.getIntExtra("START_AYAT", 1).coerceAtLeast(1)
        ayatAktif = ayatMulai

        toolbar = findViewById(R.id.toolbarSurah)
        toolbar.title = currentNamaSurah
        toolbar.setNavigationOnClickListener { finish() }

        rvAyat = findViewById(R.id.rvAyat)
        val tvLoading = findViewById<TextView>(R.id.tvLoadingSurah)
        rvAyat.layoutManager = LinearLayoutManager(this)

        if (mode == "FULL") {
            findViewById<Button>(R.id.btnNextAyat).visibility = View.GONE
            findViewById<Button>(R.id.btnPrevAyat).visibility = View.GONE
        }

        val prefs = getSharedPreferences("AppSettings", MODE_PRIVATE)
        val ukuran = prefs.getString("ukuran_teks", "Sedang")
        val warna = prefs.getString("warna_teks", "Putih")
        textSize = when(ukuran) { "Kecil" -> 18f; "Besar" -> 32f; "Sangat Besar" -> 42f; else -> 24f }
        textColor = when(warna) { "Kuning" -> Color.YELLOW; "Hijau" -> Color.GREEN; "Biru" -> Color.CYAN; "Merah" -> Color.RED; else -> Color.WHITE }

        muatAyatDariAssets(nomorSurahAktif, tvLoading)
        setupTombolKontrol()
        setupMenuUlangi()
        setupFavorit()
    }

    private fun muatAyatDariAssets(nomorSurah: Int, tvLoading: TextView) {
        lifecycleScope.launch {
            try {
                listAyatGlobal = withContext(Dispatchers.IO) {
                    val hasil = mutableListOf<ModelAyat>()
                    try {
                        val jsonString = assets.open("$nomorSurah.json").bufferedReader().use { it.readText() }
                        val json = JSONObject(jsonString)
                        val surahKey = nomorSurah.toString()
                        if (json.has(surahKey)) {
                            val surahData = json.getJSONObject(surahKey)
                            val textObj = surahData.getJSONObject("text")
                            val translationsObj = surahData.getJSONObject("translations").getJSONObject("id").getJSONObject("text")
                            val tafsirObj = surahData.optJSONObject("tafsir")?.optJSONObject("id")?.optJSONObject("kemenag")?.optJSONObject("text")
                            val jumlahAyat = surahData.getString("number_of_ayah").toInt()
                            for (i in 1..jumlahAyat) {
                                hasil.add(ModelAyat(i, textObj.optString(i.toString(), ""), translationsObj.optString(i.toString(), ""), tafsirObj?.optString(i.toString(), "-") ?: "-"))
                            }
                        }
                    } catch (e: Exception) { e.printStackTrace() }
                    hasil
                }

                tvLoading.visibility = View.GONE
                if (listAyatGlobal.isNotEmpty()) {
                    adapterAyat = AdapterAyat(
                        listAyatGlobal, textSize, textColor,
                        isHighlightEnabled = (mode == "TEKS")
                    ) { ayat ->
                        ayatAktif = ayat
                    }
                    rvAyat.adapter = adapterAyat
                    
                    val intent = Intent(this@SurahActivity, MusicService::class.java).apply {
                        putExtra("MODE", mode)
                        putExtra("QORI_ID", qoriId)
                        putExtra("START_INDEX", nomorSurah)
                        putExtra("START_AYAT", ayatMulai)
                    }
                    if (mode == "TEKS" && ayatMulai > 1 &&
                        ayatMulai <= listAyatGlobal.size
                    ) {
                        adapterAyat.setHighlight(ayatMulai - 1)
                        rvAyat.scrollToPosition(ayatMulai - 1)
                    }
                    startService(intent)
                    isPlaying = true
                    findViewById<Button>(R.id.btnPlayPauseAyat).text = "JEDA"
                }
            } catch (e: Exception) {
                tvLoading.text = "Error: ${e.message}"
            }
        }
    }

    private fun muatAyatKeUI(nomorSurah: Int, targetAyat: Int) {
        lifecycleScope.launch {
            listAyatGlobal = withContext(Dispatchers.IO) {
                val hasil = mutableListOf<ModelAyat>()
                try {
                    val jsonString = assets.open("$nomorSurah.json").bufferedReader().use { it.readText() }
                    val json = JSONObject(jsonString)
                    val surahKey = nomorSurah.toString()
                    if (json.has(surahKey)) {
                        val surahData = json.getJSONObject(surahKey)
                        val textObj = surahData.getJSONObject("text")
                        val translationsObj = surahData.getJSONObject("translations").getJSONObject("id").getJSONObject("text")
                        val tafsirObj = surahData.optJSONObject("tafsir")?.optJSONObject("id")?.optJSONObject("kemenag")?.optJSONObject("text")
                        val jumlahAyat = surahData.getString("number_of_ayah").toInt()
                        for (i in 1..jumlahAyat) {
                            hasil.add(ModelAyat(i, textObj.optString(i.toString(), ""), translationsObj.optString(i.toString(), ""), tafsirObj?.optString(i.toString(), "-") ?: "-"))
                        }
                    }
                } catch (e: Exception) { e.printStackTrace() }
                hasil
            }
            adapterAyat = AdapterAyat(
                listAyatGlobal, textSize, textColor,
                isHighlightEnabled = (mode == "TEKS")
            ) { ayat ->
                ayatAktif = ayat
            }
            rvAyat.adapter = adapterAyat
            toolbar.title = currentNamaSurah
            if (mode == "TEKS" && targetAyat > 0) {
                adapterAyat.setHighlight(targetAyat - 1)
                rvAyat.scrollToPosition(targetAyat - 1)
            }
        }
    }

    /**
     * Menu ulangi di menu Al-Qur'an sendiri, bukan hanya di Audio
     * Al-Qur'an. TEKS (per ayat): hanya ulangi ayat ini dan
     * ulangi surat ini, tanpa ulangi juz. FULL (surat penuh):
     * hanya ulangi surat ini, tidak ada ayat, tidak ada juz.
     * Putar semua dan putar normal ada di kedua tempat itu.
     */
    private fun setupMenuUlangi() {
        val pilihanUlangi = LogikaUlangi.pilihan(mode)
        val prefsUlangi = getSharedPreferences("pemutar", MODE_PRIVATE)
        var modeUlangi = try {
            ModeUlangi.valueOf(
                prefsUlangi.getString(
                    LogikaUlangi.kunciSimpan(mode),
                    prefsUlangi.getString("mode_ulangi", ModeUlangi.NORMAL.name)
                ) ?: ModeUlangi.NORMAL.name
            )
        } catch (e: Exception) { ModeUlangi.NORMAL }
        modeUlangi = LogikaUlangi.yangBerlaku(mode, modeUlangi)
        val btnMenuUlangi = findViewById<Button>(R.id.btnMenuUlangiSurah)
        fun tampilkanModeUlangi() {
            btnMenuUlangi.text = "Menu ulangi: ${modeUlangi.label}"
        }
        tampilkanModeUlangi()
        btnMenuUlangi.setOnClickListener {
            val labelPilihan = LogikaUlangi.labelPilihan(mode, modeUlangi).toTypedArray()
            AlertDialog.Builder(this)
                .setTitle("Menu ulangi")
                .setItems(labelPilihan) { _, posisi ->
                    modeUlangi = pilihanUlangi[posisi]
                    tampilkanModeUlangi()
                    startService(Intent(this, MusicService::class.java).apply {
                        action = "SET_ULANGI"
                        putExtra("MODE_ULANGI", modeUlangi.name)
                        putExtra("MODE_PEMUTAR", mode)
                    })
                }
                .show()
        }
    }

    private fun setupTombolKontrol() {
        val btnPlayPause = findViewById<Button>(R.id.btnPlayPauseAyat)
        val btnNextAyat = findViewById<Button>(R.id.btnNextAyat)
        val btnPrevAyat = findViewById<Button>(R.id.btnPrevAyat)
        val btnNextSurah = findViewById<Button>(R.id.btnNextSurah)
        val btnPrevSurah = findViewById<Button>(R.id.btnPrevSurah)

        btnPlayPause.setOnClickListener {
            if (isPlaying) {
                startService(Intent(this, MusicService::class.java).apply { action = "PAUSE" })
                btnPlayPause.text = "PUTAR"
                isPlaying = false
            } else {
                startService(Intent(this, MusicService::class.java).apply { action = "RESUME" })
                btnPlayPause.text = "JEDA"
                isPlaying = true
            }
        }

        btnNextAyat.setOnClickListener { startService(Intent(this, MusicService::class.java).apply { action = "NEXT" }) }
        btnPrevAyat.setOnClickListener { startService(Intent(this, MusicService::class.java).apply { action = "PREV" }) }

        btnNextSurah.setOnClickListener {
            if (nomorSurahAktif < 114) {
                nomorSurahAktif++
                ayatAktif = 1
                currentNamaSurah = DataQuran.ambilDataSurah().find { it.nomor == nomorSurahAktif }?.nama ?: ""
                muatAyatKeUI(nomorSurahAktif, 1)
            }
        }
        btnPrevSurah.setOnClickListener {
            if (nomorSurahAktif > 1) {
                nomorSurahAktif--
                ayatAktif = 1
                currentNamaSurah = DataQuran.ambilDataSurah().find { it.nomor == nomorSurahAktif }?.nama ?: ""
                muatAyatKeUI(nomorSurahAktif, 1)
            }
        }
    }

    /**
     * Tombol Favorit di sebelah tombol Kembali, bukan menempel
     * di sebelah tombol terjemahan (rincian Lutfi 18 Des 2026
     * 07.25 WIB). Diketuk muncul pilihan "Favorit surat ini"
     * dan "Favorit ayat". Favorit surat ini menyimpan surat
     * utuh, semua ayatnya. Favorit ayat: pengguna mencentang
     * ayat apa saja yang perlu, sesudah dipilih ketuk Simpan,
     * yang tercentang tersimpan semua. Mode per surat hanya
     * pilihan Favorit surat ini. Label dibaca TalkBack sekali,
     * keadaan tercentang diumumkan dialognya.
     */
    private fun setupFavorit() {
        val btnFavorit = findViewById<Button>(R.id.btnFavorit)
        btnFavorit.setOnClickListener {
            val pilihan = LogikaFavorit.pilihanFavorit(mode)
            val labelPilihan = pilihan.map { label ->
                if (label == "Favorit surat ini" &&
                    PenyimpananFavorit.suratFavorit(this, nomorSurahAktif)
                ) "$label, sudah favorit, ketuk untuk menghapus"
                else label
            }.toTypedArray()
            AlertDialog.Builder(this)
                .setTitle("Favorit")
                .setItems(labelPilihan) { _, posisi ->
                    when (pilihan[posisi]) {
                        "Favorit surat ini" -> alihkanFavoritSurat(btnFavorit)
                        else -> tampilPilihanAyat(btnFavorit)
                    }
                }
                .show()
        }
    }

    private fun alihkanFavoritSurat(btnFavorit: Button) {
        val sekarang = PenyimpananFavorit.alihkanSurat(
            this, nomorSurahAktif
        )
        btnFavorit.announceForAccessibility(
            if (sekarang)
                "Surat ${LogikaFavorit.namaSurat(nomorSurahAktif)} tersimpan sebagai favorit"
            else
                "Surat ${LogikaFavorit.namaSurat(nomorSurahAktif)} dihapus dari favorit"
        )
    }

    private fun tampilPilihanAyat(btnFavorit: Button) {
        val jumlahAyat = DataQuran.ambilDataSurah()
            .firstOrNull { it.nomor == nomorSurahAktif }?.jumlahAyat ?: 0
        if (jumlahAyat == 0) return
        val nama = LogikaFavorit.namaSurat(nomorSurahAktif)
        val labelAyat = (1..jumlahAyat)
            .map { "$nama ayat $it" }.toTypedArray()
        val tercentang = BooleanArray(jumlahAyat) { i ->
            PenyimpananFavorit.ayatFavorit(this, nomorSurahAktif, i + 1)
        }
        AlertDialog.Builder(this)
            .setTitle("Favorit ayat, centang ayat yang perlu")
            .setMultiChoiceItems(labelAyat, tercentang) { _, posisi, dipilih ->
                tercentang[posisi] = dipilih
            }
            .setPositiveButton("Simpan") { _, _ ->
                val terpilih = tercentang.indices
                    .filter { tercentang[it] }
                    .map { it + 1 }
                    .toSet()
                PenyimpananFavorit.simpanPilihanAyatSurat(
                    this, nomorSurahAktif, terpilih
                )
                btnFavorit.announceForAccessibility(
                    if (terpilih.isEmpty())
                        "Tidak ada ayat $nama yang difavoritkan"
                    else
                        "${terpilih.size} ayat $nama tersimpan sebagai favorit"
                )
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    override fun onStart() {
        super.onStart()
        val filter = IntentFilter("AUDIO_STATE_UPDATE")
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(audioReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            registerReceiver(audioReceiver, filter)
        }
    }

    override fun onStop() {
        super.onStop()
        try { unregisterReceiver(audioReceiver) } catch (e: Exception) {}
    }
}