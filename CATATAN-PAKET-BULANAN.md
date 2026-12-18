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

### Favorit dan Terakhir Kali Didengar (perintah Lutfi 18 Des 2026 07.23, 07.25, dan 07.27 WIB)

- Tombol Favorit di sebelah tombol Kembali, bukan menempel
  di sebelah tombol terjemahan. Diketuk muncul pilihan persis
  per tempatnya:
  - Audio teks (di dalam surat): "Favorit surat ini" dan
    "Favorit ayat". Favorit surat ini menyimpan surat utuh,
    semua ayatnya langsung tersimpan sebagai favorit surat.
    Favorit ayat: pengguna mencentang ayat apa saja yang
    perlu, sesudah dipilih ketuk Simpan, yang tercentang
    tersimpan semua.
  - Per juz: "Favorit juz ini" dan "Favorit ayat", karena
    juz hitungannya juz sama ayat. Centang ayat di dalam juz
    itu lalu Simpan.
  - Per surat (full surah / Audio Al-Qur'an): pilihannya
    hanya "Favorit surat ini", tidak ada pilihan ayat di
    sana.
  Ketuk lagi pilihan yang sudah favorit membatalkannya,
  label menyebut keadaannya, tidak pernah dobel. Label
  TalkBack jelas dibaca sekali, keadaan tercentang
  diumumkan dialognya.
- Di Beranda ada menu Favorit di sebelah menu Al-Qur'an.
  Di dalamnya pilihan berdasarkan tempat: Favorit Ayat,
  Favorit Surat, Favorit Juz. Ketuk item langsung membuka
  dan memutar dari tempat itu.
- Menu Terakhir Kali Didengar di Beranda: menunjukkan
  sampai ayat apa, surat apa, bisa diputar langsung dari
  sana. Dua mode terpisah di dalam menu itu: mode teks
  (surat dan ayat terakhir) dan mode audio (surat/juz
  terakhir beserta posisinya). Posisi dicatat pemutar
  setiap trek berganti dan berkala selagi surat penuh
  berjalan, bukan hanya saat berhenti, supaya tidak hilang
  bila aplikasi ditutup mendadak. Ketuk barisnya langsung
  melanjutkan dari posisi tercatat.
- Favorit dan terakhir didengar tersimpan permanen di
  penyimpanan aplikasi: memperbarui aplikasi tidak
  menghapusnya, menghapus aplikasi (uninstall)
  menghapusnya.
- Menu ulangi per tempat yang sudah benar tidak diubah.
- Bukti: uji otomatis FavoritTerakhirTest di repo (pilihan
  favorit persis tiap tempat, centang beberapa ayat lalu
  Simpan tersimpan semua di surat dan di juz, favorit surat
  menyimpan surat utuh, batal favorit, tidak dobel, menu
  Favorit di Beranda sebelah Al-Qur'an urutan elemennya,
  tombol Favorit di sebelah Kembali urutan elemennya,
  terakhir didengar teks dan audio tercatat terpisah dan
  labelnya menyebut sampai mana), dijalankan CI pada paket
  bulanan; logika yang sama dibuktikan lokal dengan
  mengompilasi dan menjalankan logika favorit/terakhir atas
  data surat dan batas juz aplikasi (16 pemeriksaan lulus).

## Saat paket diterbitkan

1. Naikkan versi satu kali untuk seluruh isi paket.
2. Jalankan build GitHub Actions sampai hijau, termasuk uji
   PencarianQuranTest, PencarianLetakRenderTest,
   FavoritTerakhirTest, dan daftar
   periksa keamanan MASVS.
3. Terbitkan Release dan perbarui katalog PLA Store kedua
   berkas, catatan rilis hanya perubahan paket ini.
4. Kosongkan daftar terkumpul di berkas ini untuk bulan
   berikutnya.
