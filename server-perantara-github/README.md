# Server perantara lewat GitHub Actions

Jalan ini dipilih karena pendaftaran Cloudflare/Netlify tersangkut
pemeriksaan keamanan dan kata sandi, sedangkan GitHub sudah dimiliki
dan tokennya sudah ada. Tidak ada pendaftaran situs baru dan Lutfi
tidak perlu mengotak-atik situs apa pun.

## Cara kerja

1. Workflow `.github/workflows/ambil-lagu-bot.yml` jalan tiap
   ±30 menit (dan bisa dijalankan manual).
2. `ambil-lagu.mjs` mengambil pesan bot Telegram memakai rahasia
   Actions `TG_BOT_TOKEN` (sudah terpasang di repo; nilainya tidak
   pernah ada di repo, APK, atau log).
3. Daftar lagu ditulis ke `data/daftar-lagu.json` beserta offset
   getUpdates, lalu di-commit dengan `[skip ci]` supaya tidak
   memicu build APK.
4. Aplikasi Nusantara AI membaca daftar itu dari repo secara bawaan
   dan menggabungkannya ke ingatan lagu permanen di HP. Pemakai
   tidak memasukkan token/alamat apa pun.
5. Lagu tautan Google Drive diteruskan apa adanya; berkas diunduh
   aplikasi langsung dari Drive (berkas harus dibagikan
   "siapa saja yang memiliki tautan").
6. Lagu berkas audio Telegram langsung diunduh Actions (batas bot
   20 MB) dan diterbitkan sebagai aset Release `lagu-telegram`,
   karena aplikasi tidak bisa mengunduhnya dari Telegram tanpa token.

Token manual dan alamat server perantara di pengaturan aplikasi
tetap ada sebagai cadangan eksplisit. Keduanya tidak dipakai
bergantian diam-diam dengan pengambil Actions, karena dua pengambil
getUpdates akan berebut pesan bot.

## Batas jujur

- **Privasi:** repo ini publik. Daftar lagu, tautan Drive, dan
  berkas lagu yang diterbitkan bisa dilihat/diunduh siapa pun yang
  tahu alamatnya. Jangan kirim ke bot lagu yang tidak boleh publik.
- Lagu baru muncul paling cepat pada jadwal berikutnya (±30 menit,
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
