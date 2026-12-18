package com.lutfi.nusantaraai

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.appbar.MaterialToolbar

class QuranPlayerActivity : AppCompatActivity() {

    private var isPlaying = false
    private lateinit var tvJudul: TextView
    private var modePemutar = "FULL"
    private var suratAktif = 1
    private var juzAktif = 1

    private val audioReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == "AUDIO_STATE_UPDATE") {
                val title = intent.getStringExtra("TITLE") ?: ""
                tvJudul.text = title
                val surat = intent.getIntExtra("SURAH", 0)
                val juz = intent.getIntExtra("JUZ", 0)
                if (surat > 0) suratAktif = surat
                if (juz > 0) juzAktif = juz
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_quran_player)

        val currentJudul = intent.getStringExtra("JUDUL") ?: "Audio Al-Qur'an"
        val mode = intent.getStringExtra("MODE") ?: "SURAH"
        val qoriId = intent.getStringExtra("QORI_ID") ?: "Alafasy_128kbps"
        val startIndex = intent.getIntExtra("START_INDEX", 1)
        modePemutar = mode
        if (mode == "JUZ") juzAktif = startIndex else suratAktif = startIndex

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbarQuranPlayer)
        toolbar.setNavigationOnClickListener { finish() }

        tvJudul = findViewById(R.id.tvJudulQuranPlayer)
        val btnPlayPause = findViewById<Button>(R.id.btnQuranPlayPause)
        
        tvJudul.text = currentJudul

        if (mode == "JUZ") {
            findViewById<Button>(R.id.btnPrevSurah).visibility = android.view.View.GONE
            findViewById<Button>(R.id.btnNextSurah).visibility = android.view.View.GONE
            findViewById<Button>(R.id.btnPrevJuz).visibility = android.view.View.VISIBLE
            findViewById<Button>(R.id.btnNextJuz).visibility = android.view.View.VISIBLE
        } else {
            findViewById<Button>(R.id.btnPrevJuz).visibility = android.view.View.GONE
            findViewById<Button>(R.id.btnNextJuz).visibility = android.view.View.GONE
        }
        // Tombol ayat hanya untuk mode per ayat/juz. Mode FULL (Audio MP3
        // Quran) memutar satu berkas satu surat penuh, jadi yang tampil
        // tombol Surat Sebelumnya/Berikutnya, bukan tombol ayat.
        val ayatTampil = if (mode == "FULL") android.view.View.GONE else android.view.View.VISIBLE
        findViewById<Button>(R.id.btnPrevAyatJuz).visibility = ayatTampil
        findViewById<Button>(R.id.btnNextAyatJuz).visibility = ayatTampil

        val serviceIntent = Intent(this, MusicService::class.java).apply {
            putExtra("MODE", mode)
            putExtra("QORI_ID", qoriId)
            putExtra("START_INDEX", startIndex)
            // Melanjutkan Terakhir Kali Didengar dari posisi
            // tercatat, bukan dari awal lagi.
            putExtra("START_SURAT", intent.getIntExtra("START_SURAT", 0))
            putExtra("START_AYAT", intent.getIntExtra("START_AYAT", 1))
            putExtra("START_POSISI_MS", intent.getIntExtra("START_POSISI_MS", 0))
        }
        startService(serviceIntent)
        isPlaying = true

        btnPlayPause.contentDescription = "Jeda"
        btnPlayPause.setOnClickListener {
            if (isPlaying) {
                startService(Intent(this, MusicService::class.java).apply { action = "PAUSE" })
                btnPlayPause.text = "PUTAR"
                btnPlayPause.contentDescription = "Putar"
                isPlaying = false
            } else {
                startService(Intent(this, MusicService::class.java).apply { action = "RESUME" })
                btnPlayPause.text = "JEDA"
                btnPlayPause.contentDescription = "Jeda"
                isPlaying = true
            }
        }

        findViewById<Button>(R.id.btnNextAyatJuz).setOnClickListener { startService(Intent(this, MusicService::class.java).apply { action = "NEXT" }) }
        findViewById<Button>(R.id.btnPrevAyatJuz).setOnClickListener { startService(Intent(this, MusicService::class.java).apply { action = "PREV" }) }
        findViewById<Button>(R.id.btnNextSurah).setOnClickListener { startService(Intent(this, MusicService::class.java).apply { action = "NEXT" }) }
        findViewById<Button>(R.id.btnPrevSurah).setOnClickListener { startService(Intent(this, MusicService::class.java).apply { action = "PREV" }) }
        findViewById<Button>(R.id.btnNextJuz).setOnClickListener { startService(Intent(this, MusicService::class.java).apply { action = "NEXT" }) }
        findViewById<Button>(R.id.btnPrevJuz).setOnClickListener { startService(Intent(this, MusicService::class.java).apply { action = "PREV" }) }

        // Menu ulangi persis per tempat: per ayat hanya ulangi
        // ayat dan surat (tanpa juz); per juz ulangi ayat dan
        // juz; surat penuh (FULL) hanya ulangi surat. Putar
        // semua dan putar normal ada di ketiga tempat itu.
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
        val btnMenuUlangi = findViewById<Button>(R.id.btnMenuUlangi)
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
        setupFavorit()
    }

    /**
     * Tombol Favorit di sebelah tombol Kembali (rincian Lutfi
     * 18 Des 2026 07.25 WIB). Mode per juz: diketuk muncul
     * pilihan "Favorit juz ini" dan "Favorit ayat"; favorit
     * ayat dicentang ayat apa saja di dalam juz itu, sesudah
     * dipilih ketuk Simpan, yang tercentang tersimpan semua.
     * Mode per surat: pilihan "Favorit surat ini" menyimpan
     * surat utuh. Label dibaca TalkBack sekali, keadaan
     * tercentang diumumkan dialognya.
     */
    private fun setupFavorit() {
        val btnFavorit = findViewById<Button>(R.id.btnFavorit)
        if (modePemutar != "FULL" && modePemutar != "JUZ") {
            btnFavorit.visibility = android.view.View.GONE
            return
        }
        btnFavorit.setOnClickListener {
            val pilihan = LogikaFavorit.pilihanFavorit(modePemutar)
            val labelPilihan = pilihan.map { label ->
                when {
                    label == "Favorit juz ini" &&
                        PenyimpananFavorit.juzFavorit(this, juzAktif) ->
                        "$label, sudah favorit, ketuk untuk menghapus"
                    label == "Favorit surat ini" &&
                        PenyimpananFavorit.suratFavorit(this, suratAktif) ->
                        "$label, sudah favorit, ketuk untuk menghapus"
                    else -> label
                }
            }.toTypedArray()
            AlertDialog.Builder(this)
                .setTitle("Favorit")
                .setItems(labelPilihan) { _, posisi ->
                    when (pilihan[posisi]) {
                        "Favorit juz ini" -> {
                            val sekarang = PenyimpananFavorit
                                .alihkanJuz(this, juzAktif)
                            btnFavorit.announceForAccessibility(
                                if (sekarang)
                                    "Juz $juzAktif tersimpan sebagai favorit"
                                else
                                    "Juz $juzAktif dihapus dari favorit"
                            )
                        }
                        "Favorit surat ini" -> {
                            val sekarang = PenyimpananFavorit
                                .alihkanSurat(this, suratAktif)
                            btnFavorit.announceForAccessibility(
                                if (sekarang)
                                    "Surat ${LogikaFavorit.namaSurat(suratAktif)} tersimpan sebagai favorit"
                                else
                                    "Surat ${LogikaFavorit.namaSurat(suratAktif)} dihapus dari favorit"
                            )
                        }
                        else -> tampilPilihanAyatJuz(btnFavorit)
                    }
                }
                .show()
        }
    }

    private fun tampilPilihanAyatJuz(btnFavorit: Button) {
        val ayatJuz = LogikaFavorit.daftarAyatJuz(juzAktif)
        if (ayatJuz.isEmpty()) return
        val labelAyat = ayatJuz
            .map { LogikaFavorit.labelAyat(it) }.toTypedArray()
        val tercentang = BooleanArray(ayatJuz.size) { i ->
            PenyimpananFavorit.ayatFavorit(
                this, ayatJuz[i].surat, ayatJuz[i].ayat
            )
        }
        AlertDialog.Builder(this)
            .setTitle("Favorit ayat juz $juzAktif, centang ayat yang perlu")
            .setMultiChoiceItems(labelAyat, tercentang) { _, posisi, dipilih ->
                tercentang[posisi] = dipilih
            }
            .setPositiveButton("Simpan") { _, _ ->
                val terpilih = ayatJuz.indices
                    .filter { tercentang[it] }
                    .map { ayatJuz[it] }
                    .toSet()
                PenyimpananFavorit.simpanPilihanAyatJuz(
                    this, juzAktif, terpilih
                )
                btnFavorit.announceForAccessibility(
                    if (terpilih.isEmpty())
                        "Tidak ada ayat juz $juzAktif yang difavoritkan"
                    else
                        "${terpilih.size} ayat juz $juzAktif tersimpan sebagai favorit"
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