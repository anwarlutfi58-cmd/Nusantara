# Nusantara AI (Native Android)

Aplikasi Nusantara AI versi Native (Kotlin + XML) tanpa WebView.

## Fitur
- Kecerdasan Buatan (AI Chat) — langsung bisa dipakai tanpa mengisi token (token bawaan terenkripsi, dicoba berurutan 1-2-3; kunci sendiri di Pengaturan API tetap didahulukan bila diisi)
- Musik Karya Saya (via Bot Telegram)
- Jadwal Salat (GPS)
- Al-Qur'an 30 Juz (Teks & Audio)
- Hadis Shahih
- Kumpulan Doa
- Pengaturan (API Key, Cek Update)

## Cara Build
1. Buka di Android Studio
2. Token Gemini bawaan diisi Lutfi lewat bot Telegram (`TOKEN AI 1 <token>` sampai `TOKEN AI 3 <token>`), disimpan terenkripsi di `data/token-ai.json`; lihat `server-perantara-github/README.md`. Ini bukan server aman: aplikasi mendekripsi bundelnya sendiri, pembongkar ahli bisa merakit kunci dan mengambil token. Token tidak pernah polos di repo/APK/log.
3. Token bot Telegram diisi lewat environment `TG_BOT_TOKEN` (GitHub Actions Secret), jangan ditulis di kode
4. Build & Run

## Catatan
- File audio adzan (`subuh.mp3` & `azan.mp3`) harus diletakkan di folder `app/src/main/res/raw/`
- Proyek ini menggunakan Bot Telegram untuk daftar lagu.
- Format pesan Telegram: `Album 1 | Judul Lagu | Link Drive`
Audio per ayat qari: everyayah.com. Audio per surat: quranicaudio.com dan mp3quran.net.
