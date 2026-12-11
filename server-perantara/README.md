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
   Email dan kata sandi diisi pemilik akun sendiri lewat kartu aman,
   tidak pernah lewat chat.
2. Dari folder ini pasang Wrangler lalu masuk dengan OAuth browser
   (persetujuan di browser, tidak perlu membuat API token):
   `npm install`, lalu `npx wrangler login`, periksa `npx wrangler whoami`.
3. Buat penyimpanan ingatan:
   `npx wrangler kv namespace create INGATAN`
   Salin `id` yang diberikan ke `wrangler.toml` (ganti `GANTI_DENGAN_ID_KV`).
   Id KV bukan rahasia dan boleh di-commit.
4. Terbitkan dulu: `npx wrangler deploy`
   Pada deploy pertama Cloudflare meminta memilih subdomain workers.dev.
   Alamat server berbentuk `https://nusantara-musik.<subdomain>.workers.dev`.
5. Masukkan rahasia server (diketik sendiri oleh pemilik token pada
   prompt Wrangler, tidak lewat chat, log, atau repo):
   `npx wrangler secret put TG_BOT_TOKEN`
   `npx wrangler secret put KUNCI_APLIKASI` lalu isi `nusantara-ai-pla`
   Sesudah secret terpasang, deploy sekali lagi: `npx wrangler deploy`.
6. Uji: kirim satu lagu dan satu tautan Google Drive ke bot, lalu
   `GET <alamat-server>/lagu` dengan header `X-Kunci-Aplikasi: nusantara-ai-pla`
   harus memuat lagu itu; berkasnya bisa diunduh lewat `/berkas`.
7. Di aplikasi Nusantara AI versi yang sedang beredar: Pengaturan ->
   Token Bot Telegram, tempel alamat server itu di kotak
   "Alamat server perantara", ketuk "Simpan Server". Pada versi
   berikutnya alamat server ini dijadikan alamat bawaan di aplikasi
   (alamat server bukan rahasia), kotak pengaturan tetap bisa
   menimpanya, dan token manual tetap ada sebagai cadangan.
   Sesudah server jalan, jangan mengambil pesan bot yang sama dengan
   token manual dari tempat lain: dua pengambil getUpdates untuk bot
   yang sama akan saling berebut pesan.

Catatan keamanan: token bot lama pernah tertanam di kode dan zip
yang terpublikasi di repo publik, jadi sebaiknya token diganti dulu
lewat BotFather (/revoke) dan token barunya yang dimasukkan ke
server pada langkah 4. Kunci aplikasi `nusantara-ai-pla` hanya
pengaman sederhana, bukan rahasia mutlak.

## Uji lokal (tanpa token asli)

`node --test server-perantara/worker.test.mjs`
