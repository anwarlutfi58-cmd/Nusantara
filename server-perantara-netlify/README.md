# Server Perantara Musik Karya Saya — versi Netlify

Server kecil ini memegang token bot Telegram sebagai rahasia server,
supaya pemakai aplikasi Nusantara AI tidak perlu memasukkan token dan
token tidak ada di dalam APK. Aplikasi menghubungi server ini untuk
mengambil daftar lagu (`GET /lagu`) dan mengunduh berkas lagu dari
bot (`GET /berkas?file_id=..&kunci=..`). Tautan Google Drive di
pesan bot diteruskan ke aplikasi, lalu aplikasi mengunduh berkasnya
langsung dari Drive seperti sebelumnya.

Server mengingat daftar lagu dan posisi pesan bot terakhir (offset)
di Netlify Blobs, jadi lagu lama tetap ada walaupun pesan di
Telegram sudah banyak, dan pemakai tidak perlu mengirim ulang.
Fungsi terjadwal `ambil-bot` mengambil pesan bot otomatis tiap
30 menit, karena Telegram hanya menyimpan pesan bot yang belum
diambil selama ±24 jam.

Server ini bukan proxy terbuka: berkas hanya dilayani untuk lagu
yang sudah dikenal server. Batas unduh bot Telegram 20 MB tetap
berlaku, dan respons streaming Netlify juga dibatasi 20 MB, jadi
berkas di atas 20.000.000 byte ditolak dengan pesan jujur.

Versi Cloudflare di `../server-perantara/` tetap dipertahankan dan
tidak diubah. Folder ini adalah jalan lain karena pendaftaran
Cloudflare terhalang pemeriksaan "Verify you are human" yang
berputar di browser Muse (12 Desember 2026); formulirnya tidak
pernah termuat dan belum ada akun Cloudflare yang dibuat.

## Kenapa Netlify (diverifikasi dari sumber resmi, 12 Desember 2026)

- Daftar bisa memakai akun GitHub yang sudah ada (OAuth di
  https://app.netlify.com/signup), tidak perlu kata sandi baru dan
  tidak perlu kartu pembayaran untuk paket Free.
- Paket Free: $0 selamanya, 300 kredit/bulan dengan batas keras —
  tidak akan pernah ditagih; bila kredit habis, project dijeda
  sampai siklus berikutnya. Tarif kredit resmi: deploy produksi
  15 kredit, compute 10 kredit/GB-jam, bandwidth 20 kredit/GB,
  permintaan web 2 kredit/10.000.
  Perkiraan pemakaian server ini: cron 48 kali/hari sangat kecil
  (hitungan kredit per bulan), permintaan aplikasi kecil, jadi
  hampir semua kredit tersisa untuk bandwidth lagu — kira-kira
  14 GB unduhan lagu per bulan sesudah satu deploy. Cukup untuk
  pemakaian orang tertentu; lagu Google Drive tidak melewati
  server ini sama sekali.
- Fungsi terjadwal (cron) tersedia di semua paket, interval
  minimum 1 menit, batas jalan 30 detik. Di sini dipakai
  `*/30 * * * *`.
- Netlify Blobs termasuk di paket Free sebagai penyimpanan
  kunci-nilai; di sini dipakai konsistensi kuat (`strong`) untuk
  ingatan lagu + offset.
- Environment variable bisa ditandai rahasia (Secrets Controller):
  nilainya write-only dan dipindai supaya tidak bocor ke build.
- Batas fungsi: jalan sinkron 60 detik, respons streaming maks
  20 MB, memori 1024 MB.

Sumber resmi:
- https://www.netlify.com/pricing/
- https://docs.netlify.com/manage/billing/billing-for-credit-based-plans/how-credits-work/
- https://docs.netlify.com/build/functions/scheduled-functions/
- https://docs.netlify.com/build/functions/configuration/
- https://docs.netlify.com/build/environment-variables/secrets-controller/

Kandidat lain yang ditolak, alasannya:
- Vercel Hobby: cron hanya sekali sehari (kebutuhan 30 menit).
- Supabase Free: project dijeda sesudah ±1 minggu tidak aktif dan
  egress 5 GB; pemasangannya lebih banyak langkah (database,
  pg_cron, secret).
- Render: cron berbayar (minimum $1/bulan), web gratis tidur
  sesudah 15 menit, database gratis kedaluwarsa 30 hari.
- Deno Deploy: gratisnya cukup (KV + cron), tetapi Deno bergabung
  ke Cloudflare dan Deploy diumumkan berhenti sekitar April 2027,
  jadi harus pindah lagi tidak lama lagi.

## Cara memasang

Yang dilakukan pemilik akun sendiri hanya persetujuan OAuth GitHub
dan memasukkan token bot sebagai rahasia; sisanya bisa dikerjakan
dari browser Muse/CLI.

1. Buka https://app.netlify.com/signup lalu pilih daftar/masuk
   dengan GitHub (akun anwarlutfi58-cmd), setujui OAuth-nya.
   Pilih paket Free. Jangan masukkan kartu pembayaran.
2. Add new project -> Import an existing project -> GitHub ->
   repo `anwarlutfi58-cmd/Nusantara`. Isi:
   - Base directory: `server-perantara-netlify`
   - Build command: terbaca dari `netlify.toml`
   - Publish directory: `public` (terbaca dari `netlify.toml`)
   Beri nama project misalnya `nusantara-musik`, sehingga alamat
   server menjadi `https://nusantara-musik.netlify.app`
   (bila nama itu sudah dipakai orang, Netlify memberi nama lain;
   alamat akhir itulah yang dipakai aplikasi).
3. Sebelum deploy pertama, isi environment variable di
   Project configuration -> Environment variables:
   - `TG_BOT_TOKEN` = token bot BARU sesudah token lama diganti
     lewat BotFather (/revoke), ditandai "Contains secret values".
     Diketik sendiri oleh pemilik token, tidak lewat chat, log,
     atau repo.
   - `KUNCI_APLIKASI` = `nusantara-ai-pla` (pengaman sederhana,
     bukan rahasia mutlak; nilai yang sama tertanam di APK).
   Environment variable yang diubah sesudah deploy baru berlaku
   sesudah deploy berikutnya.
4. Deploy. Satu deploy produksi memakai 15 kredit. Folder ini
   punya aturan `ignore` di `netlify.toml`, jadi commit aplikasi
   Android yang tidak menyentuh folder ini tidak memicu deploy
   ulang dan tidak membakar kredit.
5. Uji: kirim satu lagu dan satu tautan Google Drive ke bot, lalu
   `GET <alamat-server>/lagu` dengan header
   `X-Kunci-Aplikasi: nusantara-ai-pla` harus memuat lagu itu;
   berkasnya bisa diunduh lewat `/berkas`. Fungsi `ambil-bot`
   harus tampil berlabel Scheduled di halaman Functions.
6. Di aplikasi Nusantara AI versi yang sedang beredar (1.0.32):
   Pengaturan -> Token Bot Telegram, tempel alamat server di kotak
   "Alamat server perantara", ketuk "Simpan Server", lalu buka
   Musik Karya Saya. Sesudah server jalan, jangan mengambil pesan
   bot yang sama dengan token manual dari tempat lain: dua
   pengambil getUpdates untuk bot yang sama akan saling berebut
   pesan.

## Rancangan versi aplikasi berikutnya (1.0.33)

Sesudah server terbukti jalan ujung-ke-ujung, alamat server
dijadikan bawaan supaya pemakai tidak mengisi apa pun:

- `ServerPerantara.kt`: tambah `URL_BAWAAN` berisi alamat Netlify
  hasil deploy (alamat server bukan rahasia). `url()` memakai
  isian pengaturan bila tidak kosong, selain itu `URL_BAWAAN`.
  Kotak "Alamat server perantara" tetap bisa menimpa; mengosongkan
  kotak berarti kembali ke bawaan, bukan kembali ke token manual —
  teks status/toast di `PengaturanTelegramActivity` dan petunjuk
  layout diubah mengikuti ini, semua Bahasa Indonesia.
- Token manual tetap cadangan eksplisit, tidak dipakai bergantian
  diam-diam saat server gagal: saat server gagal, ingatan lagu
  lama tetap ditampilkan seperti sekarang.
- Hapus jalur `BuildConfig.TG_BOT_TOKEN` di `TokenTelegram.kt` dan
  `app/build.gradle.kts` supaya token tidak bisa tertanam lewat
  environment build selamanya.
- Naikkan versionCode 33 / versionName 1.0.33, build hijau lewat
  GitHub Actions, Release, lalu katalog PLA Store diperbarui di
  kedua berkas katalog dan diverifikasi dari katalog publik.

## Uji lokal (tanpa token asli)

`node --test server-perantara-netlify/server.test.mjs`

7 uji mock: ambil pesan audio/dokumen/tautan Drive, ingatan lama
tidak dobel, kunci salah ditolak, file_id asing ditolak, parser +
dedupe Drive, cron ambil-bot menyimpan ingatan+offset, dan berkas
di atas batas streaming ditolak.
