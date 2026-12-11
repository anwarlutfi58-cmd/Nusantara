# Nusantara AI (Native Android)

Aplikasi Nusantara AI versi Native (Kotlin + XML) tanpa WebView.

## Fitur
- Kecerdasan Buatan (AI Chat)
- Musik Karya Saya (via Bot Telegram)
- Jadwal Salat (GPS)
- Al-Qur'an 30 Juz (Teks & Audio)
- Hadis Shahih
- Kumpulan Doa
- Pengaturan (API Key, Cek Update)

## Cara Build
1. Buka di Android Studio
2. Atur API Key Gemini di `local.properties` atau `app/build.gradle.kts`
3. Token bot Telegram diisi lewat environment `TG_BOT_TOKEN` (GitHub Actions Secret), jangan ditulis di kode
4. Build & Run

## Catatan
- File audio adzan (`subuh.mp3` & `azan.mp3`) harus diletakkan di folder `app/src/main/res/raw/`
- Proyek ini menggunakan Bot Telegram untuk daftar lagu.
- Format pesan Telegram: `Album 1 | Judul Lagu | Link Drive`
Audio per ayat qari: everyayah.com. Audio per surat: quranicaudio.com dan mp3quran.net.
