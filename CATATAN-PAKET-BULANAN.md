# Catatan Paket Update Bulanan Nusantara AI

Aturan Lutfi 18 Des 2026: update Nusantara AI dan aplikasi PLA
Store lain sebulan sekali. Perubahan dikumpulkan, diterbitkan
bersama sebulan sekali, supaya tidak menghabiskan data pengguna.
Update terakhir Nusantara AI v1.0.43 terbit 17 Des 2026, jadi
paket bulanan berikutnya direncanakan sekitar 17 Jan 2027.
Perubahan di bawah ini sudah dikerjakan dan diuji, tetapi BELUM
diterbitkan: versi tidak dinaikkan, tidak ada Release baru,
katalog PLA Store tidak diubah.

## Terkumpul untuk paket sekitar 17 Jan 2027

### Pencarian sendiri-sendiri per mode (perintah Lutfi 18 Des 2026 07.13 dan 07.15 WIB)

- Mode teks/audio per ayat: pencarian berdasarkan ayat. Menulis
  "ayat kursi" langsung muncul Al-Baqarah ayat 255, ketuk hasil
  langsung membuka dan memutar ayat itu. Nama ayat terkenal lain
  yang datanya pasti: ayat seribu dinar, ayat tentang puasa, dua
  ayat terakhir Al-Baqarah, wahyu pertama. Nama surat + nomor
  ayat juga bisa, misalnya "al-baqarah 255".
- Mode per surat: pencarian surat sendiri, berdasarkan nama
  atau nomor surat. Menulis 01 berarti Al-Fatihah. Ketuk hasil
  langsung memutar surat penuh itu. Berlaku di mode Putar Full
  Surat menu Al-Qur'an dan di menu Audio Al-Qur'an.
- Mode per juz: pencarian juz sendiri, berdasarkan nomor juz
  atau nama surat awal juz. Menulis 1 berarti juz 1, 2 berarti
  juz 2. Ketuk hasil langsung memutar juz itu.
- Mode per ayat menerima angka juga: menulis 001 berarti ayat 1
  (hasilnya ayat 1 tiap surat, urut dari Al-Fatihah).
- Pencarian tidak peka huruf besar/kecil, tanda hubung dan
  apostrof. Hasil kosong jujur "tidak ditemukan". Satu baris per
  hasil, label Indonesia jelas dibaca TalkBack sekali per baris.
- Menu ulangi per tempat yang sudah benar tidak diubah.
- Bukti: uji otomatis PencarianQuranTest di repo (ayat kursi,
  angka 01/001/1/2, isolasi isi tiap mode, tidak ditemukan),
  dijalankan CI pada paket bulanan; logika yang sama dibuktikan
  lokal atas data surat dan batas juz aplikasi.
- Letak pencarian (keputusan Lutfi 18 Des 2026 07.20 WIB):
  kolom pencarian paling atas, SEBELUM tombol qari, di tiap
  mode — per ayat, per surat, dan per juz di menu Al-Qur'an
  (petunjuk pencarian berganti mengikuti mode), dan per surat
  di menu Audio Al-Qur'an. Sesudah pencarian barulah qari,
  lalu pilihan mode. Pencarian tiap mode tetap sendiri-sendiri
  menerima nama dan angka sesuai modenya, ketuk hasil langsung
  bunyi, menu ulangi per tempat tidak berubah.
- Bukti letak: uji render PencarianLetakRenderTest di repo
  membuktikan urutan elemen pencarian sebelum qari di kedua
  layar (urutan anak tampilan adalah urutan baca TalkBack),
  dan di Audio Al-Qur'an pencarian menempel di bawah toolbar,
  qari di bawah pencarian, daftar surat di bawah qari.
  Dijalankan CI pada paket bulanan; susunan layout yang sama
  dibuktikan lokal dari berkas layout-nya. Logika pencarian
  tidak diubah ronde ini, jadi PencarianQuranTest yang sudah
  ada tetap berlaku apa adanya.

## Saat paket diterbitkan

1. Naikkan versi satu kali untuk seluruh isi paket.
2. Jalankan build GitHub Actions sampai hijau, termasuk uji
   PencarianQuranTest, PencarianLetakRenderTest, dan daftar
   periksa keamanan MASVS.
3. Terbitkan Release dan perbarui katalog PLA Store kedua
   berkas, catatan rilis hanya perubahan paket ini.
4. Kosongkan daftar terkumpul di berkas ini untuk bulan
   berikutnya.
