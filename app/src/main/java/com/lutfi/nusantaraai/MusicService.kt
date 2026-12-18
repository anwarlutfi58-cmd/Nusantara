package com.lutfi.nusantaraai

import android.app.*
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import android.support.v4.media.session.MediaSessionCompat
import android.support.v4.media.session.PlaybackStateCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject

class MusicService : Service() {
    private var mediaPlayer: MediaPlayer? = null
    private var mediaSession: MediaSessionCompat? = null
    
    private var playlistUrls: ArrayList<String> = ArrayList()
    private var playlistTitles: ArrayList<String> = ArrayList()
    private var playlistInfo: ArrayList<TrekQuran> = ArrayList()
    private var daftarQuran = false
    private var modeUlangi: ModeUlangi = ModeUlangi.NORMAL
    private var modePemutarQuran: String = "TEKS"
    private var currentIndex: Int = 0
    private var isPlaying: Boolean = false
    private var currentTitle: String = "Audio"
    private var jumlahErrorBeruntun = 0
    private var dihentikanPengguna = false
    private var qoriIdAktif = ""
    private var posisiMulaiMs = 0
    private var trekPertama = true

    // Posisi surat penuh dicatat berkala selagi berjalan, bukan
    // hanya saat berhenti, supaya Terakhir Kali Didengar tidak
    // hilang bila aplikasi ditutup mendadak.
    private val penanganPosisi =
        android.os.Handler(android.os.Looper.getMainLooper())
    private val pencatatPosisi = object : Runnable {
        override fun run() {
            if (daftarQuran && modePemutarQuran == "FULL" && isPlaying) {
                try {
                    PenyimpananTerakhir.catatPosisiAudio(
                        this@MusicService,
                        mediaPlayer?.currentPosition ?: 0
                    )
                } catch (e: Exception) { }
            }
            penanganPosisi.postDelayed(this, 5000)
        }
    }
    
    private val client = OkHttpClient()
    private val TG_TOKEN get() = TokenTelegram.ambil(this)
    private val CHANNEL_ID = "music_channel"
    private val NOTIF_ID = 1

    override fun onCreate() {
        super.onCreate()
        mediaPlayer = MediaPlayer().apply {
            setAudioAttributes(
                AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .build()
            )
            setOnCompletionListener { handleTrackCompletion() }
            setOnErrorListener { _, _, _ ->
                // Berkas audio tidak ditemukan/gagal dimuat: jangan diam saja.
                // Lewati ke trek berikutnya, berhenti setelah 5 kali beruntun.
                jumlahErrorBeruntun++
                if (jumlahErrorBeruntun >= 5 || currentIndex >= playlistUrls.size - 1) {
                    currentTitle = "Audio tidak dapat diputar. Periksa koneksi internet."
                    this@MusicService.isPlaying = false
                    updateNotification()
                    kirimUpdateKeUI(currentTitle, currentIndex)
                    updatePlaybackState(PlaybackStateCompat.STATE_STOPPED)
                } else {
                    currentIndex++
                    playCurrentTrack()
                }
                true
            }
        }
        
        // INISIALISASI MEDIA SESSION UNTUK TOMBOL HEADSET/BLUETOOTH
        mediaSession = MediaSessionCompat(this, "MusicService").apply {
            setCallback(object : MediaSessionCompat.Callback() {
                override fun onPlay() { resumeAudio() }
                override fun onPause() { pauseAudio() }
                override fun onSkipToNext() { playNextTrack() }
                override fun onSkipToPrevious() { playPrevTrack() }
                override fun onStop() { stopSelfAndNotification() }
            })
            setFlags(MediaSessionCompat.FLAG_HANDLES_MEDIA_BUTTONS or MediaSessionCompat.FLAG_HANDLES_TRANSPORT_CONTROLS)
            isActive = true
        }
        
        modeUlangi = try {
            ModeUlangi.valueOf(
                getSharedPreferences("pemutar", Context.MODE_PRIVATE)
                    .getString("mode_ulangi", ModeUlangi.NORMAL.name) ?: ModeUlangi.NORMAL.name
            )
        } catch (e: Exception) { ModeUlangi.NORMAL }
        updatePlaybackState(PlaybackStateCompat.STATE_PAUSED)
        createNotificationChannel()
        penanganPosisi.postDelayed(pencatatPosisi, 5000)
    }

    private fun updatePlaybackState(state: Int) {
        val actions = PlaybackStateCompat.ACTION_PLAY_PAUSE or
                      PlaybackStateCompat.ACTION_PLAY or
                      PlaybackStateCompat.ACTION_PAUSE or
                      PlaybackStateCompat.ACTION_SKIP_TO_NEXT or
                      PlaybackStateCompat.ACTION_STOP

        mediaSession?.setPlaybackState(
            PlaybackStateCompat.Builder()
                .setActions(actions)
                .setState(state, PlaybackStateCompat.PLAYBACK_POSITION_UNKNOWN, 1f)
                .build()
        )
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(CHANNEL_ID, "Pemutar Musik", NotificationManager.IMPORTANCE_LOW)
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val action = intent?.action
        when (action) {
            "PAUSE" -> pauseAudio()
            "RESUME" -> resumeAudio()
            "STOP" -> stopSelfAndNotification()
            "NEXT" -> playNextTrack()
            "PREV" -> playPrevTrack()
            "SET_ULANGI" -> {
                val tempat = intent.getStringExtra("MODE_PEMUTAR") ?: modePemutarQuran
                modeUlangi = LogikaUlangi.yangBerlaku(tempat, try {
                    ModeUlangi.valueOf(intent.getStringExtra("MODE_ULANGI") ?: ModeUlangi.NORMAL.name)
                } catch (e: Exception) { ModeUlangi.NORMAL })
                getSharedPreferences("pemutar", Context.MODE_PRIVATE).edit()
                    .putString(LogikaUlangi.kunciSimpan(tempat), modeUlangi.name).apply()
            }
        }

        if (action == "RESUME" || intent?.getStringExtra("LINK") != null ||
            intent?.getStringExtra("MODE") != null) dihentikanPengguna = false
        val linkLagu = intent?.getStringExtra("LINK")
        if (!linkLagu.isNullOrBlank()) {
            val judul = intent.getStringExtra("JUDUL") ?: "Lagu"
            val tipe = intent.getStringExtra("TIPE") ?: ""
            val url = if (tipe == "telegram" && !linkLagu.startsWith("telegram:") &&
                !linkLagu.startsWith("http")) "telegram:$linkLagu" else linkLagu
            playlistUrls = arrayListOf(url)
            playlistTitles = arrayListOf(judul)
            playlistInfo = arrayListOf(TrekQuran(0, 0, 0))
            daftarQuran = false
            currentIndex = 0
            jumlahErrorBeruntun = 0
            playCurrentTrack()
        }

        val mode = intent?.getStringExtra("MODE")
        if (mode != null) {
            val qoriId = intent.getStringExtra("QORI_ID") ?: "Alafasy_128kbps"
            val startIndex = intent.getIntExtra("START_INDEX", 1)
            val startAyat = intent.getIntExtra("START_AYAT", 1)
            val startSurat = intent.getIntExtra("START_SURAT", 0)
            val posisiMs = intent.getIntExtra("START_POSISI_MS", 0)
            generatePlaylistAndPlay(
                mode, qoriId, startIndex, startAyat, startSurat, posisiMs
            )
        }
        return START_NOT_STICKY
    }

    private fun generatePlaylistAndPlay(
        mode: String, qoriId: String, startIndex: Int, startAyat: Int = 1,
        startSurat: Int = 0, posisiMs: Int = 0
    ) {
        qoriIdAktif = qoriId
        posisiMulaiMs = posisiMs
        trekPertama = true
        // Menu ulangi persis per tempat; pilihan tersimpan yang
        // tidak berlaku di tempat ini (mis. ulangi juz di tempat
        // per ayat, ulangi surat di tempat per juz) kembali
        // normal di sana.
        modePemutarQuran = mode
        val prefsUlangi = getSharedPreferences("pemutar", Context.MODE_PRIVATE)
        modeUlangi = LogikaUlangi.yangBerlaku(mode, try {
            ModeUlangi.valueOf(
                prefsUlangi.getString(
                    LogikaUlangi.kunciSimpan(mode),
                    prefsUlangi.getString("mode_ulangi", ModeUlangi.NORMAL.name)
                ) ?: ModeUlangi.NORMAL.name
            )
        } catch (e: Exception) { ModeUlangi.NORMAL })
        CoroutineScope(Dispatchers.Default).launch {
            val qori = DataQori.QORI_AYAT_ONLY.find { it.id == qoriId } ?: DataQori.QORI_AYAT_ONLY[0]
            val fullQori = DataQori.QORI_SURAT_ONLY.find { it.id == qoriId } ?: DataQori.QORI_SURAT_ONLY[0]
            val listSurah = DataQuran.ambilDataSurah()
            
            val urls = ArrayList<String>()
            val titles = ArrayList<String>()
            val infos = ArrayList<TrekQuran>()
            var calculatedStartIndex = 0

            when (mode) {
                "TEKS" -> {
                    for (s in 1..114) {
                        val info = listSurah[s - 1]
                        if (s < startIndex) calculatedStartIndex += info.jumlahAyat
                        for (i in 1..info.jumlahAyat) {
                            urls.add("${qori.linkPerAyat}${String.format("%03d", s)}${String.format("%03d", i)}.mp3")
                            titles.add("${info.nama} Ayat $i")
                            infos.add(TrekQuran(s, i, LogikaUlangi.juzDari(s, i)))
                        }
                    }
                }
                "FULL" -> {
                    // Audio MP3 Quran / Putar Full Surat: satu berkas satu
                    // surat penuh, lanjut surat berikutnya. Bukan per ayat.
                    val suratQori = DataQori.QORI_SURAT_ONLY.find { it.id == qoriId }
                        ?: DataQori.QORI_AYAT_ONLY.find { it.id == qoriId && it.linkPerSurat != null }
                    if (suratQori != null) {
                        for (s in 1..114) {
                            val info = listSurah[s - 1]
                            urls.add("${suratQori.linkPerSurat ?: suratQori.linkPerAyat}${String.format("%03d", s)}.mp3")
                            titles.add("${info.nama} (Full Surat)")
                            infos.add(TrekQuran(s, 0, LogikaUlangi.juzDari(s, 1)))
                        }
                        calculatedStartIndex = startIndex - 1
                    } else {
                        // Qari per ayat (mis. Khalifa Al-Tunaiji): putar berkas per ayat
                        // berurutan mulai surah terpilih, judul mengikuti ayatnya.
                        for (s in 1..114) {
                            val info = listSurah[s - 1]
                            if (s < startIndex) calculatedStartIndex += info.jumlahAyat
                            for (i in 1..info.jumlahAyat) {
                                urls.add("${qori.linkPerAyat}${String.format("%03d", s)}${String.format("%03d", i)}.mp3")
                                titles.add("${info.nama} Ayat $i")
                                infos.add(TrekQuran(s, i, LogikaUlangi.juzDari(s, i)))
                            }
                        }
                    }
                }
                "JUZ" -> {
                    for (j in 1..30) {
                        val juz = DataQuran.DAFTAR_BATAS_JUZ[j - 1]
                        for (s in juz.s..juz.sEnd) {
                            val info = listSurah[s - 1]
                            val mulai = if (s == juz.s) juz.a else 1
                            val akhir = if (s == juz.sEnd) juz.aEnd else info.jumlahAyat
                            for (i in mulai..akhir) {
                                if (j < startIndex) calculatedStartIndex++
                                urls.add("${qori.linkPerAyat}${String.format("%03d", s)}${String.format("%03d", i)}.mp3")
                                titles.add("Juz $j - ${info.nama} Ayat $i")
                                infos.add(TrekQuran(s, i, j))
                            }
                        }
                    }
                }
            }

            // Ketuk hasil pencarian per ayat langsung bunyi di
            // ayat itu: geser indeks awal daftar per ayat.
            if (mode == "TEKS" && startIndex in 1..114) {
                calculatedStartIndex = PencarianQuran.indeksMulaiAyat(
                    startIndex, startAyat, listSurah
                )
            }

            // Melanjutkan Terakhir Kali Didengar mode audio:
            // per juz mulai di surat dan ayat tercatat di dalam
            // juz itu; per surat dengan qari per ayat mulai di
            // ayat tercatat. Surat penuh satu berkas dilanjutkan
            // dengan posisi milidetik saat trek pertama siap.
            if (mode == "JUZ" && startSurat in 1..114) {
                val indeks = infos.indexOfFirst {
                    it.juz == startIndex && it.surat == startSurat &&
                        it.ayat == startAyat.coerceAtLeast(1)
                }
                if (indeks >= 0) calculatedStartIndex = indeks
            }
            if (mode == "FULL" && startAyat > 1) {
                val indeks = infos.indexOfFirst {
                    it.surat == startIndex && it.ayat == startAyat
                }
                if (indeks >= 0) calculatedStartIndex = indeks
            }

            withContext(Dispatchers.Main) {
                playlistUrls = urls
                playlistTitles = titles
                playlistInfo = infos
                daftarQuran = true
                currentIndex = calculatedStartIndex
                playCurrentTrack()
            }
        }
    }

    private fun pauseAudio() {
        if (mediaPlayer?.isPlaying == true) {
            if (daftarQuran && modePemutarQuran == "FULL") {
                try {
                    PenyimpananTerakhir.catatPosisiAudio(
                        this, mediaPlayer?.currentPosition ?: 0
                    )
                } catch (e: Exception) { }
            }
            mediaPlayer?.pause()
            isPlaying = false
            updateNotification()
            updatePlaybackState(PlaybackStateCompat.STATE_PAUSED)
        }
    }

    private fun resumeAudio() {
        if (mediaPlayer?.isPlaying == false && playlistUrls.isNotEmpty()) {
            mediaPlayer?.start()
            isPlaying = true
            updateNotification()
            updatePlaybackState(PlaybackStateCompat.STATE_PLAYING)
        }
    }

    private fun handleTrackCompletion() {
        // Menu ulangi/putar semua hanya untuk daftar Al-Qur'an;
        // lagu biasa tetap berhenti di akhir seperti sebelumnya.
        val berikutnya = if (daftarQuran) {
            LogikaUlangi.indeksBerikutnya(modeUlangi, playlistInfo, currentIndex)
        } else if (currentIndex < playlistUrls.size - 1) currentIndex + 1 else null
        if (berikutnya != null) {
            currentIndex = berikutnya
            playCurrentTrack()
        } else {
            stopSelfAndNotification()
        }
    }

    private fun playNextTrack() {
        if (currentIndex < playlistUrls.size - 1) { 
            currentIndex++
            playCurrentTrack() 
        }
    }

    private fun playPrevTrack() { 
        if (currentIndex > 0) { 
            currentIndex--
            playCurrentTrack() 
        } 
    }

    private fun playCurrentTrack() {
        if (playlistUrls.isEmpty() || currentIndex >= playlistUrls.size) return
        val currentUrl = playlistUrls[currentIndex]
        currentTitle = playlistTitles.getOrNull(currentIndex) ?: "Audio"

        // Terakhir Kali Didengar dicatat setiap trek berganti:
        // mode teks dan mode audio terpisah, jadi sampai ayat
        // apa surat apa selalu yang paling baru didengar.
        if (daftarQuran) {
            val info = playlistInfo.getOrNull(currentIndex)
            if (info != null && info.surat > 0) {
                PenyimpananTerakhir.catat(
                    this,
                    PosisiTerakhir(
                        mode = modePemutarQuran,
                        surat = info.surat,
                        ayat = info.ayat,
                        juz = info.juz,
                        qoriId = qoriIdAktif,
                        posisiMs = if (trekPertama) posisiMulaiMs else 0
                    )
                )
            }
        }
        
        isPlaying = false
        updateNotification() 
        kirimUpdateKeUI(currentTitle, currentIndex)
        updatePlaybackState(PlaybackStateCompat.STATE_BUFFERING)
        
        CoroutineScope(Dispatchers.IO).launch {
            try {
                var urlAudio = currentUrl
                if (urlAudio.startsWith("telegram:")) {
                    val fileId = urlAudio.replace("telegram:", "")
                    val lewatServer = ServerPerantara.urlBerkas(this@MusicService, fileId)
                    if (lewatServer != null) {
                        // Server perantara memegang token bot; aplikasi
                        // mengunduh berkas lagunya dari server.
                        urlAudio = lewatServer
                    } else {
                    val req = Request.Builder().url("https://api.telegram.org/bot$TG_TOKEN/getFile?file_id=$fileId").build()
                    val res = client.newCall(req).execute()
                    val body = res.body?.string() ?: ""
                    val json = JSONObject(body)
                    if (json.getBoolean("ok")) {
                        val filePath = json.getJSONObject("result").getString("file_path")
                        urlAudio = "https://api.telegram.org/file/bot$TG_TOKEN/$filePath"
                    }
                    }
                } else if (DriveLink.isDriveLink(urlAudio)) {
                    urlAudio = DriveLink.downloadUrl(urlAudio) ?: urlAudio
                }

                if (urlAudio.startsWith("http") && urlAudio.substringBefore('?').endsWith(".bin")) {
                    // Berkas lagu terenkripsi: unduh, dekripsi di
                    // belakang layar, simpan lokal, lalu putar.
                    val req = Request.Builder().url(urlAudio).build()
                    client.newCall(req).execute().use { res ->
                        val isi = res.body?.bytes() ?: ByteArray(0)
                        val polos = EnkripsiLagu.dekripsiBerkas(isi)
                        val berkas = java.io.File(
                            cacheDir,
                            "lagu-" + urlAudio.hashCode().toString().replace("-", "m") + ".audio"
                        )
                        berkas.writeBytes(polos)
                        urlAudio = "file://" + berkas.absolutePath
                    }
                }

                if (urlAudio.isNotEmpty()) {
                    mediaPlayer?.reset()
                    if (urlAudio.startsWith("content://") || urlAudio.startsWith("file://")) {
                        mediaPlayer?.setDataSource(this@MusicService, android.net.Uri.parse(urlAudio))
                    } else {
                        mediaPlayer?.setDataSource(urlAudio)
                    }
                    mediaPlayer?.prepareAsync()
                    mediaPlayer?.setOnPreparedListener {
                        if (dihentikanPengguna) return@setOnPreparedListener
                        jumlahErrorBeruntun = 0
                        if (trekPertama && posisiMulaiMs > 0) {
                            try { it.seekTo(posisiMulaiMs) }
                            catch (e: Exception) { }
                        }
                        trekPertama = false
                        it.start()
                        isPlaying = true
                        updateNotification()
                        updatePlaybackState(PlaybackStateCompat.STATE_PLAYING)
                    }
                }
            } catch (e: Exception) { 
                e.printStackTrace()
                isPlaying = false
                updateNotification()
                updatePlaybackState(PlaybackStateCompat.STATE_STOPPED)
            }
        }
    }
    
    private fun stopSelfAndNotification() {
        // Tombol Tutup: berhenti, notifikasi hilang, dan tidak
        // muncul lagi dari pekerjaan latar yang masih berjalan.
        dihentikanPengguna = true
        try { mediaPlayer?.stop(); mediaPlayer?.reset() } catch (e: Exception) {}
        isPlaying = false
        updatePlaybackState(PlaybackStateCompat.STATE_STOPPED)
        mediaSession?.isActive = false
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) stopForeground(STOP_FOREGROUND_REMOVE)
        else @Suppress("DEPRECATION") stopForeground(true)
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.cancel(NOTIF_ID)
        stopSelf()
    }

    private fun kirimUpdateKeUI(title: String, index: Int) {
        val intent = Intent("AUDIO_STATE_UPDATE")
        intent.setPackage(packageName)
        intent.putExtra("TITLE", title)
        intent.putExtra("INDEX", index)
        val info = playlistInfo.getOrNull(index)
        if (info != null) {
            intent.putExtra("SURAH", info.surat)
            intent.putExtra("AYAT", info.ayat)
            intent.putExtra("JUZ", info.juz)
        }
        sendBroadcast(intent)
    }

    private fun updateNotification() {
        if (dihentikanPengguna) return
        mediaSession?.setMetadata(
            android.support.v4.media.MediaMetadataCompat.Builder()
                .putString(android.support.v4.media.MediaMetadataCompat.METADATA_KEY_TITLE, currentTitle)
                .putString(android.support.v4.media.MediaMetadataCompat.METADATA_KEY_ARTIST, "Nusantara AI")
                .build()
        )
        val notification = NotifikasiPemutaran.buat(this, currentTitle, isPlaying, mediaSession)
        startForeground(NOTIF_ID, notification)
    }

    override fun onDestroy() {
        penanganPosisi.removeCallbacks(pencatatPosisi)
        mediaSession?.release()
        mediaPlayer?.release()
        mediaPlayer = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}