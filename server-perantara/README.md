# Server Perantara Musik Karya Saya

Server kecil ini memegang token bot Telegram sebagai rahasia server,
supaya pemakai aplikasi Nusantara AI tidak perlu memasukkan token dan
token tidak ada di dalam APK. Aplikasi menghubungi server ini untuk
mengambil daftar lagu dan mengunduh berkas lagu dari bot. Tautan
Google Drive di pesan bot diteruskan ke aplikasi, lalu aplikasi
mengunduh berkasnya langsung dari Drive seperti sebelumnya.

Server mengingat daftar lagu dan posisi pesan bot terakhir (offset)
di penyimpanan KV, jadi lagu lama tetap ada walaupun pesan di
Telegram sudah banyak, dan pemakai tidak perlu mengirim ulang.
Server juga mengambil pesan bot otomatis tiap 30 menit (cron),
karena Telegram hanya menyimpan pesan bot yang belum diambil
selama ±24 jam.

Server ini bukan proxy terbuka: berkas hanya dilayani untuk lagu
yang sudah dikenal server, dan batas unduh bot Telegram 20 MB
tetap berlaku untuk berkas audio dari bot.

## Tempat hosting yang dipilih: Cloudflare Workers (gratis)

Diverifikasi dari dokumentasi resmi Cloudflare pada 12 Desember 2026:
paket Workers Free memberi 100.000 permintaan per hari dan Workers KV
gratis (100.000 baca/hari, 1.000 tulis/hari, simpan 1 GB), jauh di
atas kebutuhan aplikasi ini. Firebase yang sudah dimiliki (project
PLA Apps, paket Spark) tidak bisa dipakai untuk ini karena Cloud
Functions tidak tersedia di Spark; Blaze mewajibkan akun penagihan
dengan metode pembayaran.

Yang dibutuhkan untuk memasang: satu akun Cloudflare gratis baru
(daftar dengan email; paket gratisnya tidak memakai kartu).
Akun dibuat oleh pemiliknya sendiri, lalu server dipasang dari
folder ini.

## Cara memasang

1. Buat akun di https://dash.cloudflare.com/sign-up lalu verifikasi email.
2. Pasang Wrangler: `npm install -g wrangler`, lalu `wrangler login`.
3. Buat penyimpanan ingatan:
   `wrangler kv namespace create INGATAN`
   Salin `id` yang diberikan ke `wrangler.toml` (ganti `GANTI_DENGAN_ID_KV`).
4. Masukkan rahasia server (diketik sendiri, tidak lewat chat):
   `wrangler secret put TG_BOT_TOKEN`
   `wrangler secret put KUNCI_APLIKASI` lalu isi `nusantara-ai-pla`
5. Terbitkan: `wrangler deploy`
   Alamat server berbentuk `https://nusantara-musik.<subdomain>.workers.dev`.
6. Di aplikasi Nusantara AI: Pengaturan -> Token Bot Telegram,
   tempel alamat server itu di kotak "Alamat server perantara",
   ketuk "Simpan Server". Sesudah itu Musik Karya Saya mengambil
   lagu lewat server; token manual tidak perlu diisi lagi.

Catatan keamanan: token bot lama pernah tertanam di kode dan zip
yang terpublikasi di repo publik, jadi sebaiknya token diganti dulu
lewat BotFather (/revoke) dan token barunya yang dimasukkan ke
server pada langkah 4. Kunci aplikasi `nusantara-ai-pla` hanya
pengaman sederhana, bukan rahasia mutlak.

## Uji lokal (tanpa token asli)

`node --test server-perantara/worker.test.mjs`
