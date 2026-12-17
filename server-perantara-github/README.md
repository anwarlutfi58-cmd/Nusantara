# Server perantara lewat GitHub Actions

Jalan ini dipilih karena pendaftaran Cloudflare/Netlify tersangkut
pemeriksaan keamanan dan kata sandi, sedangkan GitHub sudah dimiliki
dan tokennya sudah ada. Tidak ada pendaftaran situs baru dan Lutfi
tidak perlu mengotak-atik situs apa pun.

## Cara kerja

1. Workflow `.github/workflows/ambil-lagu-bot.yml` jalan tiap
   ±5 menit (dan bisa dijalankan manual).
2. `ambil-lagu.mjs` mengambil pesan bot Telegram memakai rahasia
   Actions `TG_BOT_TOKEN` (sudah terpasang di repo; nilainya tidak
   pernah ada di repo, APK, atau log).
3. Daftar lagu ditulis terenkripsi AES-GCM ke
   `data/daftar-lagu.json` beserta offset getUpdates, lalu
   di-commit dengan `[skip ci]` supaya tidak memicu build APK.
   Tautan dan nama lagu tidak terbaca di repo publik.
4. Aplikasi Nusantara AI membaca daftar itu dari repo secara bawaan
   dan menggabungkannya ke ingatan lagu permanen di HP. Pemakai
   tidak memasukkan token/alamat apa pun.
5. Lagu tautan Google Drive diambil Actions (maks 150 MB per
   berkas) dan diterbitkan terenkripsi; berkas harus dibagikan
   "siapa saja yang memiliki tautan" supaya Actions bisa
   mengambilnya. Bila gagal/terlalu besar, tautan tetap berada di
   dalam daftar terenkripsi dan dicoba lagi jalan berikutnya.
6. Lagu berkas audio Telegram langsung diunduh Actions (batas bot
   20 MB) dan diterbitkan terenkripsi (.bin) sebagai aset Release
   `lagu-telegram`. Aplikasi mengunduh dan mendekripsinya di
   belakang layar; unduhan bebasnya tidak bisa diputar di luar
   aplikasi.

## Token AI bawaan (Gemini)

Lutfi mengisi token Gemini bawaan lewat bot Telegram yang sama,
satu pesan per token, format persis:

- `TOKEN AI 1 <token>`
- `TOKEN AI 2 <token>`
- `TOKEN AI 3 <token>`

Workflow yang sama (±5 menit) mengenali pesan itu, menyimpan token
berurutan 1 sampai 3 ke `data/token-ai.json` terenkripsi
AES-256-GCM (format `terenkripsi-v1`, kunci rakitan yang sama
dengan daftar lagu), dan meng-commit-nya dengan `[skip ci]`.
Mengirim ulang nomor yang sama mengganti token nomor itu. Nilai
token tidak pernah dicatat ke log. Aplikasi mengambil bundel itu,
mendekripsinya, dan mencoba token berurutan dalam satu permintaan
AI (kena kuota/error 429/403/5xx lanjut token berikutnya), jadi
pemakai langsung bisa memakai AI tanpa mengisi token. Kunci manual
di Pengaturan API tetap cadangan dan didahulukan bila pemakai
mengisi sendiri.

**Batas jujur:** ini BUKAN server aman. Aplikasi mendekripsi
bundelnya sendiri, jadi pembongkar ahli bisa merakit kunci dan
mengambil token lalu menyalahgunakan kuotanya. Yang dijaga: token
tidak pernah ada sebagai teks polos di repo publik, APK, log, atau
antarmuka.

Token manual dan alamat server perantara di pengaturan aplikasi
tetap ada sebagai cadangan eksplisit. Keduanya tidak dipakai
bergantian diam-diam dengan pengambil Actions, karena dua pengambil
getUpdates akan berebut pesan bot.

## Batas jujur

- **Perlindungan:** daftar dan berkas lagu terenkripsi, jadi
  tautan/nama tidak terbaca dan berkas unduhan bebas tidak terputar
  di luar aplikasi. Batas jujur: aplikasi harus bisa mendekripsi
  sendiri, jadi orang sangat ahli yang membongkar aplikasi/repo
  tetap bisa merakit kuncinya. Riwayat git lama format polos dan
  tautan Drive yang sudah tersebar tidak bisa ditarik kembali
  kecuali pengaturan berbagi Drive diubah pemiliknya.
- Lagu baru muncul paling cepat pada jadwal berikutnya (±5 menit,
  cron GitHub bisa terlambat). Pesan bot yang belum diambil lebih
  dari ±24 jam dihapus Telegram dan tidak bisa diambil lagi; lagu
  yang sudah masuk daftar/ingatan aplikasi tetap ada.
- Jadwal cron GitHub dinonaktifkan otomatis bila repo tidak aktif
  60 hari; commit daftar lagu dan rilis aplikasi menjaga repo aktif,
  dan workflow bisa dijalankan manual kapan pun.
- Berkas audio di atas 20 MB tidak bisa diunduh bot Telegram;
  kirim lewat tautan Google Drive untuk berkas besar.
- Bila token bot diganti (revoke di BotFather), rahasia Actions
  `TG_BOT_TOKEN` harus diperbarui dengan token baru. Selama token
  lama masih berlaku, tidak ada yang perlu dilakukan Lutfi.
