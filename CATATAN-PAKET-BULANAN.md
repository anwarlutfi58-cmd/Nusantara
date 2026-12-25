# Catatan Paket Update Bulanan Nusantara AI

Aturan Lutfi 18 Des 2026: update Nusantara AI dan aplikasi PLA
Store lain sebulan sekali. Perubahan dikumpulkan, diterbitkan
bersama sebulan sekali, supaya tidak menghabiskan data pengguna.
Update terakhir Nusantara AI v1.0.43 terbit 17 Des 2026.
Perintah Lutfi 22 Des 2026: paket berikutnya dirilis
1 Januari 2027 di PLA Store (maju dari rencana sekitar
17 Januari), laporan perbaikan disampaikan hari itu juga,
tidak menunggu Januari.
Perubahan di bawah ini sudah dikerjakan dan diuji, tetapi BELUM
diterbitkan: versi tidak dinaikkan, tidak ada Release baru,
katalog PLA Store tidak diubah.

## Terkumpul untuk rilis 1 Januari 2027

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
  dijalankan CI pada rilis 1 Januari 2027; logika yang sama dibuktikan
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

### Notifikasi puasa, Ramadan NU/Muhammadiyah, salat sunnah (perintah Lutfi 22 Des 2026 18.08-18.11 WIB)

- Sebab Rajab masih muncul lewat 10 hari: di
  JadwalSalatHelper, puasa Rajab dan Sya'ban ditambahkan
  untuk seluruh bulan tanpa batas tanggal. Diperbaiki di
  LogikaPuasa: tiap puasa hanya di masanya sesuai ketetapan
  dan berhenti sesudahnya, tidak muncul lagi bulan itu.
  Rajab 1-10 (biasanya 3 atau 10 hari), Sya'ban 1-15,
  Syawal 6 hari 2-7, Tasu'a 9 Muharram, Asyura 10 Muharram,
  Tarwiyah 8 Dzulhijjah, Arafah 9 Dzulhijjah, Ayyamul Bidh
  13-15, Senin dan Kamis tiap pekan. Hari haram puasa
  (1 Syawal, 10-13 Dzulhijjah) tidak dinotifikasikan puasa
  apa pun, termasuk Ayyamul Bidh 13 Dzulhijjah dan
  Senin/Kamis yang jatuh hari raya; di Ramadan tidak ada
  notifikasi puasa sunnah karena puasanya wajib.
- Ramadan mengikuti pilihan pengguna tanpa isi manual:
  Muhammadiyah disesuaikan hisab KHGT, NU disesuaikan
  rukyat dan sidang isbat pemerintah. Sebelumnya
  Muhammadiyah dipetakan ke kalender hitungan islamic-civil
  dan NU ke Umm al-Qura Arab Saudi, notifikasi puasa
  mengabaikan pilihan, lama Ramadan dikunci 29/30 menurut
  ormas, dan tahun Ramadan tertulis tetap 1447. Sekarang
  tabel ketetapan/kalender terbit di LogikaPuasa dengan
  sumbernya (Maklumat PP Muhammadiyah dan putusan Tarjih
  KHGT; hasil sidang isbat Kemenag dan Kalender Hijriah
  Indonesia Kemenag), lama Ramadan dari jarak 1 Ramadan ke
  1 Syawal ketetapan masing-masing, pilihan yang sama
  dipakai notifikasi puasa, pengingat puasa, salat Id, dan
  tanggal Hijriah notifikasi. Tanggal NU sebelum sidang
  isbat adalah acuan kalender Kemenag dan bisa bergeser
  oleh rukyat; tabel diperbarui tiap paket bulanan. Di luar
  tabel memakai Umm al-Qura sebagai perkiraan.
- Salat sunnah yang ada di aplikasi (Dhuha, Tahajud, Witir,
  Istikharah, Salat Idul Fitri, Salat Idul Adha) dicek
  jendela waktunya menurut hadis/ulama terdahulu di
  LogikaSalatSunnah: Dhuha 20 menit sesudah syuruq sampai
  menjelang Dzuhur, Tahajud awal sepertiga malam terakhir
  (malam dihitung Maghrib ke Subuh), Witir sesudah tahajud
  sebagai penutup salat malam (sebelumnya bersamaan menitnya
  dengan tahajud), Istikharah tengah malam dengan keterangan
  tidak terikat waktu khusus, salat Id pagi hari raya
  sesudah matahari naik menurut pilihan ormas. Pengingat
  salat Id sebelumnya tidak pernah terjadwal karena nama
  menu "Salat Idul Fitri/Adha" tidak cocok daftar kode dan
  tidak ada penjadwalannya; sekarang terjadwal hanya pada
  pagi hari rayanya. Alarm sahur Ramadan tidak lagi
  berbunyi pada 1 Syawal. Rawatib, tarawih, gerhana,
  istisqa, dan tasbih tidak ada menunya, tidak dikarang.
- Bukti: uji PuasaSalatSunnahTest di repo (sebelum, di
  dalam, batas akhir, sesudah masa tiap puasa; Ramadan
  1447 H berbeda Muhammadiyah 18 Feb 2026 dan NU 19 Feb
  2026, 1448 H awal sama 8 Feb 2027 Syawal berbeda 9 dan
  10 Mar 2027; jendela waktu salat sunnah sebelum, di
  dalam, sesudah), dijalankan CI pada rilis 1 Januari 2027;
  logika yang sama dibuktikan lokal 30 pemeriksaan
  tanggal/waktu lulus, termasuk 22 Des 2026 adalah
  13 Rajab 1448 H sehingga tinggal Ayyamul Bidh, bukan
  puasa Rajab lagi.

### Menu Aktifkan/Nonaktifkan puasa dan sholat sunnah (perintah Bos 23 Des 2026)

- Notifikasi Masuk Tanggal Hijriah Baru dihitung ulang saat
  berbunyi dengan satu logika puasa yang sama, keterangan lama
  dari alarm tidak terbawa; 15 Rajab hari Kamis keterangannya
  "Puasa Kamis dan Ayyamul Bidh" tanpa Puasa Rajab, tidak
  bertumpuk.
- Tiap puasa (Senin Kamis berlaku semua, Ayyamul Bidh, Rajab,
  Sya'ban, Syawal, Dzulhijjah, Muharram) dan tiap sholat sunnah
  (Dhuha, Tahajud, Witir, Istikharah, Idul Fitri, Idul Adha)
  ada menu Aktifkan/Nonaktifkan; pengingat hanya yang aktif.
- Pilihan jumlah hari sesuai pemeriksaan hadis: Rajab 3 atau
  10 (tidak ada hadis sahih khusus 3/10 Rajab, dinyatakan di
  menu), Dzulhijjah 2 (Tarwiyah 8 + Arafah 9) atau 9 mulai
  tanggal 1, Muharram 1 (Asyura) atau 2 (Tasu'a + Asyura),
  Sya'ban 1-15.
- APK uji satu paket lengkap semua sekalian diterbitkan
  25 Des 2026 sebagai prerelease "APK Uji Paket Lengkap
  Nusantara AI (25 Desember 2026)" untuk Bos unduh sendiri;
  katalog PLA Store tidak diubah, rilis resmi tetap
  1 Januari 2027.
- Aturan Bos 25 Des 2026: notifikasi Masuk Tanggal Hijriah
  Baru selalu tampil sesudah Maghrib memberi tahu tanggal
  berubah; keterangan puasa hanya bila puasanya
  dicentang/dinyalakan, yang nonaktif tidak disebut sama
  sekali. Keterangan dihitung ulang saat berbunyi dari
  pilihan terbaru, alarm lama tertimpa jadwal baru.

## Saat paket diterbitkan

1. Tanggal 1 Januari 2027: naikkan versi satu kali untuk
   seluruh isi paket.
2. Jalankan build GitHub Actions sampai hijau, termasuk uji
   PencarianQuranTest, PencarianLetakRenderTest,
   FavoritTerakhirTest, PuasaSalatSunnahTest, dan daftar
   periksa keamanan MASVS.
3. Terbitkan Release dan perbarui katalog PLA Store kedua
   berkas, catatan rilis hanya perubahan paket ini.
4. Kosongkan daftar terkumpul di berkas ini untuk bulan
   berikutnya.
