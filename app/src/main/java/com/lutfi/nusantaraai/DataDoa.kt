package com.lutfi.nusantaraai

/**
 * Kumpulan doa berkelompok. Teks Arab, latin, dan arti mengikuti doa
 * ma'tsur dari Al-Qur'an dan hadis; sumber tiap doa dicantumkan.
 */
object DataDoa {
    val daftarKelompok: List<String> = listOf(
        "Doa Harian",
        "Doa Salat dan Masjid",
        "Doa Al-Qur'an",
        "Doa Pesan Nabi Muhammad",
        "Doa Orang Tua dan Keluarga",
        "Doa Rezeki dan Hutang",
        "Doa Sakit dan Kesembuhan",
        "Doa Perlindungan",
    )

    fun ambilDataDoa(): List<ModelDoa> = semua

    fun perKelompok(kelompok: String): List<ModelDoa> =
        semua.filter { it.kelompok == kelompok }

    private val semua: List<ModelDoa> = listOf(
        ModelDoa(
            "Doa Harian",
            "Doa Bangun Tidur",
            "اَلْحَمْدُ لِلّٰهِ الَّذِيْ أَحْيَانَا بَعْدَ مَا أَمَاتَنَا وَإِلَيْهِ النُّشُوْرُ",
            "Alhamdulillahi alladzi ahyana ba'da ma amatana wa ilaihin nusyur",
            "Segala puji bagi Allah yang menghidupkan kami setelah mematikan kami, dan kepada-Nya kami dibangkitkan.",
            "HR. Bukhari no. 6312"
        ),
        ModelDoa(
            "Doa Harian",
            "Doa Sebelum Tidur",
            "بِسْمِكَ اللّٰهُمَّ أَحْيَا وَأَمُوْتُ",
            "Bismika Allahumma ahya wa amut",
            "Dengan nama-Mu ya Allah, aku hidup dan aku mati.",
            "HR. Bukhari no. 6324"
        ),
        ModelDoa(
            "Doa Harian",
            "Doa Masuk Kamar Mandi",
            "اَللّٰهُمَّ إِنِّيْ أَعُوْذُ بِكَ مِنَ الْخُبُثِ وَالْخَبَائِثِ",
            "Allahumma inni a'udzu bika minal khubutsi wal khaba'its",
            "Ya Allah, sesungguhnya aku berlindung kepada-Mu dari setan laki-laki dan setan perempuan.",
            "HR. Bukhari no. 142 dan Muslim no. 375"
        ),
        ModelDoa(
            "Doa Harian",
            "Doa Keluar Kamar Mandi",
            "غُفْرَانَكَ",
            "Ghufranaka",
            "Aku memohon ampunan-Mu.",
            "HR. Tirmidzi no. 7, Abu Dawud no. 30, dan Ibnu Majah no. 300"
        ),
        ModelDoa(
            "Doa Harian",
            "Doa Sebelum Makan",
            "بِسْمِ اللّٰهِ",
            "Bismillah",
            "Dengan nama Allah.",
            "HR. Bukhari no. 5376 dan Muslim no. 2022"
        ),
        ModelDoa(
            "Doa Harian",
            "Doa Sesudah Makan",
            "اَلْحَمْدُ لِلّٰهِ الَّذِيْ أَطْعَمَنَا وَسَقَانَا وَجَعَلَنَا مُسْلِمِيْنَ",
            "Alhamdulillahi alladzi ath'amana wa saqana wa ja'alana muslimin",
            "Segala puji bagi Allah yang telah memberi kami makan dan minum serta menjadikan kami muslim.",
            "HR. Abu Dawud no. 3850 dan Tirmidzi no. 3457"
        ),
        ModelDoa(
            "Doa Harian",
            "Doa Keluar Rumah",
            "بِسْمِ اللّٰهِ تَوَكَّلْتُ عَلَى اللّٰهِ لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللّٰهِ",
            "Bismillahi tawakkaltu 'alallah, la haula wa la quwwata illa billah",
            "Dengan nama Allah, aku bertawakal kepada Allah. Tidak ada daya dan kekuatan kecuali dengan pertolongan Allah.",
            "HR. Abu Dawud no. 5095 dan Tirmidzi no. 3426"
        ),
        ModelDoa(
            "Doa Harian",
            "Doa Masuk Rumah",
            "بِسْمِ اللّٰهِ وَلَجْنَا وَبِسْمِ اللّٰهِ خَرَجْنَا وَعَلَى رَبِّنَا تَوَكَّلْنَا",
            "Bismillahi walajna, wa bismillahi kharajna, wa 'ala rabbina tawakkalna",
            "Dengan nama Allah kami masuk, dengan nama Allah kami keluar, dan kepada Tuhan kami kami bertawakal.",
            "HR. Muslim no. 2018"
        ),
        ModelDoa(
            "Doa Harian",
            "Doa Naik Kendaraan",
            "سُبْحَانَ الَّذِيْ سَخَّرَ لَنَا هٰذَا وَمَا كُنَّا لَهُ مُقْرِنِيْنَ وَإِنَّا إِلٰى رَبِّنَا لَمُنْقَلِبُوْنَ",
            "Subhanalladzi sakhkhara lana hadza wa ma kunna lahu muqrinin, wa inna ila rabbina lamunqalibun",
            "Mahasuci Allah yang telah menundukkan kendaraan ini untuk kami, padahal kami sebelumnya tidak mampu menguasainya. Dan sesungguhnya kepada Tuhan kamilah kami akan kembali.",
            "QS. Az-Zukhruf ayat 13-14"
        ),
        ModelDoa(
            "Doa Harian",
            "Doa Perjalanan",
            "اَللّٰهُمَّ إِنَّا نَسْأَلُكَ فِيْ سَفَرِنَا هٰذَا الْبِرَّ وَالتَّقْوٰى وَمِنَ الْعَمَلِ مَا تَرْضٰى، اَللّٰهُمَّ هَوِّنْ عَلَيْنَا سَفَرَنَا هٰذَا وَاطْوِ عَنَّا بُعْدَهُ",
            "Allahumma inna nas'aluka fi safarina hadzal birra wat taqwa, wa minal 'amali ma tardha. Allahumma hawwin 'alaina safarana hadza wathwi 'anna bu'dah",
            "Ya Allah, sesungguhnya kami memohon kepada-Mu dalam perjalanan kami ini kebaikan dan ketakwaan, serta amal yang Engkau ridai. Ya Allah, mudahkanlah perjalanan kami ini dan dekatkanlah jaraknya bagi kami.",
            "HR. Muslim no. 1342"
        ),
        ModelDoa(
            "Doa Salat dan Masjid",
            "Doa Sesudah Wudu",
            "أَشْهَدُ أَنْ لَا إِلٰهَ إِلَّا اللّٰهُ وَحْدَهُ لَا شَرِيْكَ لَهُ، وَأَشْهَدُ أَنَّ مُحَمَّدًا عَبْدُهُ وَرَسُوْلُهُ، اَللّٰهُمَّ اجْعَلْنِيْ مِنَ التَّوَّابِيْنَ وَاجْعَلْنِيْ مِنَ الْمُتَطَهِّرِيْنَ",
            "Asyhadu an la ilaha illallahu wahdahu la syarika lah, wa asyhadu anna Muhammadan 'abduhu wa rasuluh. Allahummaj'alni minat tawwabin, waj'alni minal mutathahhirin",
            "Aku bersaksi tidak ada tuhan selain Allah, satu-satunya, tidak ada sekutu bagi-Nya. Dan aku bersaksi Muhammad adalah hamba dan utusan-Nya. Ya Allah, jadikanlah aku termasuk orang-orang yang bertobat dan orang-orang yang bersuci.",
            "HR. Muslim no. 234 dan Tirmidzi no. 55"
        ),
        ModelDoa(
            "Doa Salat dan Masjid",
            "Doa Masuk Masjid",
            "اَللّٰهُمَّ افْتَحْ لِيْ أَبْوَابَ رَحْمَتِكَ",
            "Allahummaftah li abwaba rahmatik",
            "Ya Allah, bukakanlah bagiku pintu-pintu rahmat-Mu.",
            "HR. Muslim no. 713"
        ),
        ModelDoa(
            "Doa Salat dan Masjid",
            "Doa Keluar Masjid",
            "اَللّٰهُمَّ إِنِّيْ أَسْأَلُكَ مِنْ فَضْلِكَ",
            "Allahumma inni as'aluka min fadhlik",
            "Ya Allah, sesungguhnya aku memohon kepada-Mu dari karunia-Mu.",
            "HR. Muslim no. 713"
        ),
        ModelDoa(
            "Doa Salat dan Masjid",
            "Doa Iftitah",
            "اَللّٰهُمَّ بَاعِدْ بَيْنِيْ وَبَيْنَ خَطَايَايَ كَمَا بَاعَدْتَ بَيْنَ الْمَشْرِقِ وَالْمَغْرِبِ، اَللّٰهُمَّ نَقِّنِيْ مِنَ الْخَطَايَا كَمَا يُنَقَّى الثَّوْبُ الْأَبْيَضُ مِنَ الدَّنَسِ، اَللّٰهُمَّ اغْسِلْنِيْ مِنْ خَطَايَايَ بِالثَّلْجِ وَالْمَاءِ وَالْبَرَدِ",
            "Allahumma ba'id baini wa baina khathayaya kama ba'adta bainal masyriqi wal maghrib. Allahumma naqqini minal khathaya kama yunaqqats tsaubul abyadhu minad danas. Allahummaghsilni min khathayaya bits tsalji wal ma'i wal barad",
            "Ya Allah, jauhkanlah antara aku dan kesalahan-kesalahanku sebagaimana Engkau menjauhkan antara timur dan barat. Ya Allah, bersihkanlah aku dari kesalahan sebagaimana pakaian putih dibersihkan dari kotoran. Ya Allah, cucilah aku dari kesalahan-kesalahanku dengan salju, air, dan embun beku.",
            "HR. Bukhari no. 744 dan Muslim no. 598"
        ),
        ModelDoa(
            "Doa Salat dan Masjid",
            "Doa Rukuk",
            "سُبْحَانَ رَبِّيَ الْعَظِيْمِ",
            "Subhana rabbiyal 'azhim",
            "Mahasuci Tuhanku Yang Maha Agung.",
            "HR. Muslim no. 772"
        ),
        ModelDoa(
            "Doa Salat dan Masjid",
            "Doa Sujud",
            "سُبْحَانَ رَبِّيَ الْأَعْلٰى",
            "Subhana rabbiyal a'la",
            "Mahasuci Tuhanku Yang Mahatinggi.",
            "HR. Muslim no. 772"
        ),
        ModelDoa(
            "Doa Salat dan Masjid",
            "Doa Sebelum Salam",
            "اَللّٰهُمَّ إِنِّيْ أَعُوْذُ بِكَ مِنْ عَذَابِ الْقَبْرِ، وَأَعُوْذُ بِكَ مِنْ فِتْنَةِ الْمَسِيْحِ الدَّجَّالِ، وَأَعُوْذُ بِكَ مِنْ فِتْنَةِ الْمَحْيَا وَفِتْنَةِ الْمَمَاتِ، اَللّٰهُمَّ إِنِّيْ أَعُوْذُ بِكَ مِنَ الْمَأْثَمِ وَالْمَغْرَمِ",
            "Allahumma inni a'udzu bika min 'adzabil qabri, wa a'udzu bika min fitnatil masihid dajjal, wa a'udzu bika min fitnatil mahya wa fitnatil mamat. Allahumma inni a'udzu bika minal ma'tsami wal maghram",
            "Ya Allah, aku berlindung kepada-Mu dari siksa kubur, dari fitnah Almasih Dajjal, dari fitnah kehidupan dan fitnah kematian. Ya Allah, aku berlindung kepada-Mu dari perbuatan dosa dan lilitan hutang.",
            "HR. Bukhari no. 832 dan Muslim no. 589"
        ),
        ModelDoa(
            "Doa Salat dan Masjid",
            "Doa Sesudah Salam",
            "أَسْتَغْفِرُ اللّٰهَ، أَسْتَغْفِرُ اللّٰهَ، أَسْتَغْفِرُ اللّٰهَ، اَللّٰهُمَّ أَنْتَ السَّلَامُ وَمِنْكَ السَّلَامُ تَبَارَكْتَ يَا ذَا الْجَلَالِ وَالْإِكْرَامِ",
            "Astaghfirullah, astaghfirullah, astaghfirullah. Allahumma antas salam wa minkas salam, tabarakta ya dzal jalali wal ikram",
            "Aku memohon ampun kepada Allah (tiga kali). Ya Allah, Engkau Mahasejahtera dan dari-Mu kesejahteraan. Mahaberkah Engkau, wahai Pemilik keagungan dan kemuliaan.",
            "HR. Muslim no. 591"
        ),
        ModelDoa(
            "Doa Al-Qur'an",
            "Doa Sapu Jagat",
            "رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ",
            "Rabbana atina fid dunya hasanah, wa fil akhirati hasanah, wa qina 'adzaban nar",
            "Tuhan kami, berilah kami kebaikan di dunia dan kebaikan di akhirat, dan lindungilah kami dari siksa neraka.",
            "QS. Al-Baqarah ayat 201"
        ),
        ModelDoa(
            "Doa Al-Qur'an",
            "Doa Taubat Nabi Adam",
            "رَبَّنَا ظَلَمْنَا أَنْفُسَنَا وَإِنْ لَمْ تَغْفِرْ لَنَا وَتَرْحَمْنَا لَنَكُوْنَنَّ مِنَ الْخَاسِرِيْنَ",
            "Rabbana zhalamna anfusana, wa in lam taghfir lana wa tarhamna lanakunanna minal khasirin",
            "Tuhan kami, kami telah menzalimi diri kami sendiri. Jika Engkau tidak mengampuni dan merahmati kami, niscaya kami termasuk orang-orang yang rugi.",
            "QS. Al-A'raf ayat 23"
        ),
        ModelDoa(
            "Doa Al-Qur'an",
            "Doa Kelancaran Bicara Nabi Musa",
            "رَبِّ اشْرَحْ لِيْ صَدْرِيْ وَيَسِّرْ لِيْ أَمْرِيْ وَاحْلُلْ عُقْدَةً مِنْ لِسَانِيْ يَفْقَهُوْا قَوْلِيْ",
            "Rabbisyrah li shadri, wa yassir li amri, wahlul 'uqdatan min lisani, yafqahu qauli",
            "Tuhanku, lapangkanlah dadaku, mudahkanlah urusanku, dan lepaskanlah kekakuan dari lidahku agar mereka memahami perkataanku.",
            "QS. Thaha ayat 25-28"
        ),
        ModelDoa(
            "Doa Al-Qur'an",
            "Doa Keturunan dan Pasangan Penyejuk Hati",
            "رَبَّنَا هَبْ لَنَا مِنْ أَزْوَاجِنَا وَذُرِّيَّاتِنَا قُرَّةَ أَعْيُنٍ وَاجْعَلْنَا لِلْمُتَّقِيْنَ إِمَامًا",
            "Rabbana hab lana min azwajina wa dzurriyyatina qurrata a'yunin, waj'alna lil muttaqina imama",
            "Tuhan kami, anugerahkanlah kepada kami pasangan dan keturunan kami sebagai penyejuk mata, dan jadikanlah kami pemimpin bagi orang-orang bertakwa.",
            "QS. Al-Furqan ayat 74"
        ),
        ModelDoa(
            "Doa Al-Qur'an",
            "Doa Hati Tetap dalam Hidayah",
            "رَبَّنَا لَا تُزِغْ قُلُوْبَنَا بَعْدَ إِذْ هَدَيْتَنَا وَهَبْ لَنَا مِنْ لَدُنْكَ رَحْمَةً، إِنَّكَ أَنْتَ الْوَهَّابُ",
            "Rabbana la tuzigh qulubana ba'da idz hadaitana, wa hab lana min ladunka rahmah, innaka antal wahhab",
            "Tuhan kami, janganlah Engkau jadikan hati kami condong kepada kesesatan setelah Engkau memberi petunjuk kepada kami, dan anugerahkanlah rahmat dari sisi-Mu. Sesungguhnya Engkau Maha Pemberi.",
            "QS. Ali Imran ayat 8"
        ),
        ModelDoa(
            "Doa Al-Qur'an",
            "Doa Mendirikan Salat",
            "رَبِّ اجْعَلْنِيْ مُقِيْمَ الصَّلَاةِ وَمِنْ ذُرِّيَّتِيْ، رَبَّنَا وَتَقَبَّلْ دُعَاءِ",
            "Rabbij'alni muqimash shalati wa min dzurriyyati, rabbana wa taqabbal du'a'",
            "Tuhanku, jadikanlah aku dan keturunanku orang yang tetap mendirikan salat. Tuhan kami, kabulkanlah doaku.",
            "QS. Ibrahim ayat 40"
        ),
        ModelDoa(
            "Doa Al-Qur'an",
            "Doa Ampunan dan Rahmat",
            "وَاعْفُ عَنَّا وَاغْفِرْ لَنَا وَارْحَمْنَا، أَنْتَ مَوْلَانَا فَانْصُرْنَا عَلَى الْقَوْمِ الْكَافِرِيْنَ",
            "Wa'fu 'anna, waghfir lana, warhamna, anta maulana fanshurna 'alal qaumil kafirin",
            "Maafkanlah kami, ampunilah kami, dan rahmatilah kami. Engkau pelindung kami, maka tolonglah kami menghadapi kaum kafir.",
            "QS. Al-Baqarah ayat 286"
        ),
        ModelDoa(
            "Doa Al-Qur'an",
            "Doa Memohon Tambahan Ilmu",
            "رَبِّ زِدْنِيْ عِلْمًا",
            "Rabbi zidni 'ilma",
            "Tuhanku, tambahkanlah ilmu kepadaku.",
            "QS. Thaha ayat 114"
        ),
        ModelDoa(
            "Doa Pesan Nabi Muhammad",
            "Sayyidul Istighfar",
            "اَللّٰهُمَّ أَنْتَ رَبِّيْ لَا إِلٰهَ إِلَّا أَنْتَ، خَلَقْتَنِيْ وَأَنَا عَبْدُكَ، وَأَنَا عَلٰى عَهْدِكَ وَوَعْدِكَ مَا اسْتَطَعْتُ، أَعُوْذُ بِكَ مِنْ شَرِّ مَا صَنَعْتُ، أَبُوْءُ لَكَ بِنِعْمَتِكَ عَلَيَّ، وَأَبُوْءُ بِذَنْبِيْ فَاغْفِرْ لِيْ، فَإِنَّهُ لَا يَغْفِرُ الذُّنُوْبَ إِلَّا أَنْتَ",
            "Allahumma anta rabbi, la ilaha illa anta, khalaqtani wa ana 'abduk, wa ana 'ala 'ahdika wa wa'dika mastatha'tu. A'udzu bika min syarri ma shana'tu. Abu'u laka bini'matika 'alayya, wa abu'u bidzanbi, faghfir li, fa innahu la yaghfirudz dzunuba illa anta",
            "Ya Allah, Engkau Tuhanku, tidak ada tuhan selain Engkau. Engkau menciptakanku dan aku hamba-Mu. Aku berada di atas janji-Mu semampuku. Aku berlindung kepada-Mu dari keburukan perbuatanku. Aku mengakui nikmat-Mu kepadaku dan mengakui dosaku, maka ampunilah aku. Sesungguhnya tidak ada yang mengampuni dosa selain Engkau.",
            "HR. Bukhari no. 6306"
        ),
        ModelDoa(
            "Doa Pesan Nabi Muhammad",
            "Doa Ketetapan Hati",
            "يَا مُقَلِّبَ الْقُلُوْبِ ثَبِّتْ قَلْبِيْ عَلٰى دِيْنِكَ",
            "Ya muqallibal qulub, tsabbit qalbi 'ala dinik",
            "Wahai Zat yang membolak-balikkan hati, teguhkanlah hatiku di atas agama-Mu.",
            "HR. Tirmidzi no. 3522"
        ),
        ModelDoa(
            "Doa Pesan Nabi Muhammad",
            "Doa Ilmu, Rezeki, dan Amal",
            "اَللّٰهُمَّ إِنِّيْ أَسْأَلُكَ عِلْمًا نَافِعًا، وَرِزْقًا طَيِّبًا، وَعَمَلًا مُتَقَبَّلًا",
            "Allahumma inni as'aluka 'ilman nafi'an, wa rizqan thayyiban, wa 'amalan mutaqabbala",
            "Ya Allah, sesungguhnya aku memohon kepada-Mu ilmu yang bermanfaat, rezeki yang baik, dan amal yang diterima.",
            "HR. Ibnu Majah no. 925"
        ),
        ModelDoa(
            "Doa Pesan Nabi Muhammad",
            "Doa Ampunan Menyeluruh",
            "اَللّٰهُمَّ اغْفِرْ لِيْ ذَنْبِيْ كُلَّهُ، دِقَّهُ وَجِلَّهُ، وَأَوَّلَهُ وَآخِرَهُ، وَعَلَانِيَتَهُ وَسِرَّهُ",
            "Allahummaghfir li dzanbi kullah, diqqahu wa jillah, wa awwalahu wa akhirah, wa 'alaniyatahu wa sirrah",
            "Ya Allah, ampunilah seluruh dosaku: yang kecil dan yang besar, yang awal dan yang akhir, yang terang-terangan dan yang tersembunyi.",
            "HR. Muslim no. 483"
        ),
        ModelDoa(
            "Doa Pesan Nabi Muhammad",
            "Doa Berlindung dari Cemas dan Hutang",
            "اَللّٰهُمَّ إِنِّيْ أَعُوْذُ بِكَ مِنَ الْهَمِّ وَالْحَزَنِ، وَالْعَجْزِ وَالْكَسَلِ، وَالْبُخْلِ وَالْجُبْنِ، وَضَلَعِ الدَّيْنِ، وَغَلَبَةِ الرِّجَالِ",
            "Allahumma inni a'udzu bika minal hammi wal hazan, wal 'ajzi wal kasal, wal bukhli wal jubn, wa dhala'id dain, wa ghalabatir rijal",
            "Ya Allah, aku berlindung kepada-Mu dari kecemasan dan kesedihan, ketidakberdayaan dan kemalasan, kekikiran dan sifat pengecut, beratnya beban hutang, dan dikuasai orang lain.",
            "HR. Bukhari no. 6369"
        ),
        ModelDoa(
            "Doa Pesan Nabi Muhammad",
            "Doa Pagi Hari",
            "اَللّٰهُمَّ بِكَ أَصْبَحْنَا، وَبِكَ أَمْسَيْنَا، وَبِكَ نَحْيَا، وَبِكَ نَمُوْتُ، وَإِلَيْكَ النُّشُوْرُ",
            "Allahumma bika ashbahna, wa bika amsaina, wa bika nahya, wa bika namut, wa ilaikan nusyur",
            "Ya Allah, dengan pertolongan-Mu kami memasuki pagi, dengan pertolongan-Mu kami memasuki sore, dengan pertolongan-Mu kami hidup, dengan pertolongan-Mu kami mati, dan kepada-Mu kami dibangkitkan.",
            "HR. Tirmidzi no. 3391"
        ),
        ModelDoa(
            "Doa Pesan Nabi Muhammad",
            "Doa Lailatul Qadar",
            "اَللّٰهُمَّ إِنَّكَ عَفُوٌّ تُحِبُّ الْعَفْوَ فَاعْفُ عَنِّيْ",
            "Allahumma innaka 'afuwwun tuhibbul 'afwa fa'fu 'anni",
            "Ya Allah, sesungguhnya Engkau Maha Pemaaf dan menyukai pemaafan, maka maafkanlah aku.",
            "HR. Tirmidzi no. 3513"
        ),
        ModelDoa(
            "Doa Pesan Nabi Muhammad",
            "Doa Akhlak yang Baik",
            "اَللّٰهُمَّ كَمَا حَسَّنْتَ خَلْقِيْ فَحَسِّنْ خُلُقِيْ",
            "Allahumma kama hassanta khalqi fahassin khuluqi",
            "Ya Allah, sebagaimana Engkau telah membaguskan rupaku, baguskanlah pula akhlakku.",
            "HR. Ahmad no. 3823"
        ),
        ModelDoa(
            "Doa Orang Tua dan Keluarga",
            "Doa untuk Orang Tua",
            "رَبِّ ارْحَمْهُمَا كَمَا رَبَّيَانِيْ صَغِيْرًا",
            "Rabbirhamhuma kama rabbayani shaghira",
            "Tuhanku, sayangilah kedua orang tuaku sebagaimana mereka merawatku di waktu kecil.",
            "QS. Al-Isra ayat 24"
        ),
        ModelDoa(
            "Doa Orang Tua dan Keluarga",
            "Doa Memohon Keturunan yang Baik",
            "رَبِّ هَبْ لِيْ مِنْ لَدُنْكَ ذُرِّيَّةً طَيِّبَةً، إِنَّكَ سَمِيْعُ الدُّعَاءِ",
            "Rabbi hab li min ladunka dzurriyyatan thayyibah, innaka sami'ud du'a'",
            "Tuhanku, anugerahkanlah kepadaku dari sisi-Mu keturunan yang baik. Sesungguhnya Engkau Maha Mendengar doa.",
            "QS. Ali Imran ayat 38"
        ),
        ModelDoa(
            "Doa Orang Tua dan Keluarga",
            "Doa untuk Pengantin",
            "بَارَكَ اللّٰهُ لَكَ وَبَارَكَ عَلَيْكَ وَجَمَعَ بَيْنَكُمَا فِيْ خَيْرٍ",
            "Barakallahu laka, wa baraka 'alaika, wa jama'a bainakuma fi khair",
            "Semoga Allah memberkahimu, memberkahi atasmu, dan mengumpulkan kalian berdua dalam kebaikan.",
            "HR. Abu Dawud no. 2130 dan Tirmidzi no. 1091"
        ),
        ModelDoa(
            "Doa Orang Tua dan Keluarga",
            "Doa Perlindungan untuk Anak",
            "أُعِيْذُكُمَا بِكَلِمَاتِ اللّٰهِ التَّامَّةِ مِنْ كُلِّ شَيْطَانٍ وَهَامَّةٍ، وَمِنْ كُلِّ عَيْنٍ لَامَّةٍ",
            "U'idzukuma bikalimatillahit tammah, min kulli syaithanin wa hammah, wa min kulli 'ainin lammah",
            "Aku memohon perlindungan untuk kalian berdua dengan kalimat-kalimat Allah yang sempurna, dari setiap setan dan binatang berbisa, dan dari setiap mata yang jahat.",
            "HR. Bukhari no. 3371"
        ),
        ModelDoa(
            "Doa Orang Tua dan Keluarga",
            "Doa Ampunan untuk Keluarga dan Kaum Mukminin",
            "رَبَّنَا اغْفِرْ لِيْ وَلِوَالِدَيَّ وَلِلْمُؤْمِنِيْنَ يَوْمَ يَقُوْمُ الْحِسَابُ",
            "Rabbanaghfir li wa liwalidayya wa lil mu'minina yauma yaqumul hisab",
            "Tuhan kami, ampunilah aku, kedua orang tuaku, dan kaum mukminin pada hari terjadinya perhitungan.",
            "QS. Ibrahim ayat 41"
        ),
        ModelDoa(
            "Doa Rezeki dan Hutang",
            "Doa Kecukupan dengan yang Halal",
            "اَللّٰهُمَّ اكْفِنِيْ بِحَلَالِكَ عَنْ حَرَامِكَ، وَأَغْنِنِيْ بِفَضْلِكَ عَمَّنْ سِوَاكَ",
            "Allahummakfini bihalalika 'an haramik, wa aghnini bifadhlika 'amman siwak",
            "Ya Allah, cukupkanlah aku dengan yang halal dari-Mu sehingga terhindar dari yang haram, dan kayakanlah aku dengan karunia-Mu sehingga tidak bergantung kepada selain-Mu.",
            "HR. Tirmidzi no. 3563"
        ),
        ModelDoa(
            "Doa Rezeki dan Hutang",
            "Doa Berlindung dari Kekafiran dan Kefakiran",
            "اَللّٰهُمَّ إِنِّيْ أَعُوْذُ بِكَ مِنَ الْكُفْرِ وَالْفَقْرِ",
            "Allahumma inni a'udzu bika minal kufri wal faqr",
            "Ya Allah, sesungguhnya aku berlindung kepada-Mu dari kekafiran dan kefakiran.",
            "HR. Abu Dawud no. 5090"
        ),
        ModelDoa(
            "Doa Rezeki dan Hutang",
            "Doa Syukur atas Nikmat",
            "اَللّٰهُمَّ مَا أَصْبَحَ بِيْ مِنْ نِعْمَةٍ أَوْ بِأَحَدٍ مِنْ خَلْقِكَ فَمِنْكَ وَحْدَكَ لَا شَرِيْكَ لَكَ، فَلَكَ الْحَمْدُ وَلَكَ الشُّكْرُ",
            "Allahumma ma ash baha bi min ni'matin au bi ahadin min khalqika faminka wahdaka la syarika lak, falakal hamdu wa lakasy syukr",
            "Ya Allah, nikmat apa pun yang aku atau salah satu makhluk-Mu terima pada pagi ini, semuanya dari-Mu semata, tidak ada sekutu bagi-Mu. Maka bagi-Mu segala puji dan syukur.",
            "HR. Abu Dawud no. 5073"
        ),
        ModelDoa(
            "Doa Rezeki dan Hutang",
            "Doa Memohon Karunia Allah",
            "وَاسْأَلُوا اللّٰهَ مِنْ فَضْلِهِ",
            "Was'alullaha min fadhlih",
            "Dan mohonlah kepada Allah sebagian dari karunia-Nya.",
            "QS. An-Nisa ayat 32"
        ),
        ModelDoa(
            "Doa Sakit dan Kesembuhan",
            "Doa Memohon Kesembuhan",
            "اَللّٰهُمَّ رَبَّ النَّاسِ أَذْهِبِ الْبَأْسَ، اشْفِ أَنْتَ الشَّافِيْ، لَا شِفَاءَ إِلَّا شِفَاؤُكَ، شِفَاءً لَا يُغَادِرُ سَقَمًا",
            "Allahumma rabban nas, adzhibil ba'sa, isyfi antasy syafi, la syifa'a illa syifa'uk, syifa'an la yughadiru saqama",
            "Ya Allah, Tuhan manusia, hilangkanlah penyakit ini. Sembuhkanlah, Engkau Maha Penyembuh. Tidak ada kesembuhan kecuali kesembuhan dari-Mu, kesembuhan yang tidak meninggalkan penyakit.",
            "HR. Bukhari no. 5743 dan Muslim no. 2191"
        ),
        ModelDoa(
            "Doa Sakit dan Kesembuhan",
            "Doa Ruqyah untuk Diri Sendiri",
            "بِسْمِ اللّٰهِ أَرْقِيْكَ، مِنْ كُلِّ شَيْءٍ يُؤْذِيْكَ، مِنْ شَرِّ كُلِّ نَفْسٍ أَوْ عَيْنِ حَاسِدٍ اللّٰهُ يَشْفِيْكَ، بِسْمِ اللّٰهِ أَرْقِيْكَ",
            "Bismillahi arqik, min kulli syai'in yu'dzik, min syarri kulli nafsin au 'aini hasidin, Allahu yasyfik, bismillahi arqik",
            "Dengan nama Allah aku meruqyahmu, dari segala sesuatu yang menyakitimu, dari keburukan setiap jiwa atau mata pendengki, Allah menyembuhkanmu. Dengan nama Allah aku meruqyahmu.",
            "HR. Muslim no. 2186"
        ),
        ModelDoa(
            "Doa Sakit dan Kesembuhan",
            "Doa Ketika Badan Terasa Sakit",
            "أَعُوْذُ بِعِزَّةِ اللّٰهِ وَقُدْرَتِهِ مِنْ شَرِّ مَا أَجِدُ وَأُحَاذِرُ",
            "A'udzu bi'izzatillahi wa qudratihi min syarri ma ajidu wa uhadzir",
            "Aku berlindung dengan keagungan dan kekuasaan Allah dari keburukan sakit yang kurasakan dan yang kukhawatirkan. Dibaca sambil meletakkan tangan pada bagian yang sakit, setelah bismillah tiga kali.",
            "HR. Muslim no. 2202"
        ),
        ModelDoa(
            "Doa Sakit dan Kesembuhan",
            "Doa Menjenguk Orang Sakit",
            "لَا بَأْسَ طَهُوْرٌ إِنْ شَاءَ اللّٰهُ",
            "La ba'sa, thahurun insya Allah",
            "Tidak apa-apa, semoga sakit ini menjadi pembersih dosa, insya Allah.",
            "HR. Bukhari no. 3616"
        ),
        ModelDoa(
            "Doa Sakit dan Kesembuhan",
            "Doa untuk Orang yang Sakit",
            "أَسْأَلُ اللّٰهَ الْعَظِيْمَ رَبَّ الْعَرْشِ الْعَظِيْمِ أَنْ يَشْفِيَكَ",
            "As'alullahal 'azhim, rabbal 'arsyil 'azhim, an yasyfiyak",
            "Aku memohon kepada Allah Yang Maha Agung, Tuhan Arsy yang agung, agar menyembuhkanmu.",
            "HR. Abu Dawud no. 3106 dan Tirmidzi no. 2083"
        ),
        ModelDoa(
            "Doa Perlindungan",
            "Doa Perlindungan Pagi dan Sore",
            "بِسْمِ اللّٰهِ الَّذِيْ لَا يَضُرُّ مَعَ اسْمِهِ شَيْءٌ فِي الْأَرْضِ وَلَا فِي السَّمَاءِ وَهُوَ السَّمِيْعُ الْعَلِيْمُ",
            "Bismillahil ladzi la yadhurru ma'asmihi syai'un fil ardhi wa la fis sama'i, wa huwas sami'ul 'alim",
            "Dengan nama Allah, yang bersama nama-Nya tidak ada sesuatu pun di bumi dan di langit yang dapat membahayakan. Dia Maha Mendengar lagi Maha Mengetahui.",
            "HR. Abu Dawud no. 5088 dan Tirmidzi no. 3388"
        ),
        ModelDoa(
            "Doa Perlindungan",
            "Doa Berlindung dengan Kalimat Allah",
            "أَعُوْذُ بِكَلِمَاتِ اللّٰهِ التَّامَّاتِ مِنْ شَرِّ مَا خَلَقَ",
            "A'udzu bikalimatillahit tammati min syarri ma khalaq",
            "Aku berlindung dengan kalimat-kalimat Allah yang sempurna dari keburukan makhluk yang Dia ciptakan.",
            "HR. Muslim no. 2708"
        ),
        ModelDoa(
            "Doa Perlindungan",
            "Doa Hasbunallah",
            "حَسْبُنَا اللّٰهُ وَنِعْمَ الْوَكِيْلُ",
            "Hasbunallahu wa ni'mal wakil",
            "Cukuplah Allah menjadi penolong kami dan Dia sebaik-baik pelindung.",
            "QS. Ali Imran ayat 173"
        ),
        ModelDoa(
            "Doa Perlindungan",
            "Doa Berlindung dari Hilangnya Nikmat",
            "اَللّٰهُمَّ إِنِّيْ أَعُوْذُ بِكَ مِنْ زَوَالِ نِعْمَتِكَ، وَتَحَوُّلِ عَافِيَتِكَ، وَفُجَاءَةِ نِقْمَتِكَ، وَجَمِيْعِ سَخَطِكَ",
            "Allahumma inni a'udzu bika min zawali ni'matik, wa tahawwuli 'afiyatik, wa fuja'ati niqmatik, wa jami'i sakhathik",
            "Ya Allah, aku berlindung kepada-Mu dari hilangnya nikmat-Mu, berubahnya kesehatan dari-Mu, datangnya siksa-Mu secara tiba-tiba, dan segala kemurkaan-Mu.",
            "HR. Muslim no. 2739"
        ),
        ModelDoa(
            "Doa Perlindungan",
            "Doa Ketika Turun Hujan",
            "اَللّٰهُمَّ صَيِّبًا نَافِعًا",
            "Allahumma shayyiban nafi'a",
            "Ya Allah, jadikanlah hujan ini hujan yang bermanfaat.",
            "HR. Bukhari no. 1032"
        ),
        ModelDoa(
            "Doa Perlindungan",
            "Doa Ketika Mendengar Petir",
            "وَيُسَبِّحُ الرَّعْدُ بِحَمْدِهِ وَالْمَلَائِكَةُ مِنْ خِيْفَتِهِ",
            "Wa yusabbihur ra'du bihamdihi wal mala'ikatu min khifatih",
            "Dan guruh bertasbih memuji-Nya, demikian pula para malaikat karena takut kepada-Nya.",
            "QS. Ar-Ra'd ayat 13"
        ),
        ModelDoa(
            "Doa Perlindungan",
            "Doa Ketika Angin Bertiup",
            "اَللّٰهُمَّ إِنِّيْ أَسْأَلُكَ خَيْرَهَا، وَأَعُوْذُ بِكَ مِنْ شَرِّهَا",
            "Allahumma inni as'aluka khairaha, wa a'udzu bika min syarriha",
            "Ya Allah, sesungguhnya aku memohon kepada-Mu kebaikan angin ini dan berlindung kepada-Mu dari keburukannya.",
            "HR. Muslim no. 899"
        ),
        ModelDoa(
            "Doa Harian",
            "Doa Berpakaian",
            "اَلْحَمْدُ لِلّٰهِ الَّذِيْ كَسَانِيْ هٰذَا وَرَزَقَنِيْهِ مِنْ غَيْرِ حَوْلٍ مِنِّيْ وَلَا قُوَّةٍ",
            "Alhamdulillahilladzi kasani hadza wa razaqanihi min ghairi haulin minni wa la quwwah",
            "Segala puji bagi Allah yang memberiku pakaian ini dan menganugerahkannya kepadaku tanpa daya dan kekuatan dariku.",
            "HR. Abu Dawud no. 4023 dan Tirmidzi no. 3458"
        ),
        ModelDoa(
            "Doa Harian",
            "Doa Ketika Bersin",
            "اَلْحَمْدُ لِلّٰهِ",
            "Alhamdulillah",
            "Segala puji bagi Allah. (Yang mendengar menjawab: Yarhamukallah — semoga Allah merahmatimu; lalu dijawab: Yahdikumullah wa yushlih balakum — semoga Allah memberi kalian petunjuk dan memperbaiki keadaan kalian.)",
            "HR. Bukhari no. 6224"
        ),
        ModelDoa(
            "Doa Harian",
            "Doa Berbuka Puasa",
            "ذَهَبَ الظَّمَأُ وَابْتَلَّتِ الْعُرُوْقُ وَثَبَتَ الْأَجْرُ إِنْ شَاءَ اللّٰهُ",
            "Dzahabazh zhama'u wabtallatil 'uruqu wa tsabatal ajru insya Allah",
            "Telah hilang dahaga, urat-urat telah basah, dan pahala telah tetap, insya Allah.",
            "HR. Abu Dawud no. 2357"
        ),
        ModelDoa(
            "Doa Harian",
            "Doa Kafarat Majelis",
            "سُبْحَانَكَ اللّٰهُمَّ وَبِحَمْدِكَ، أَشْهَدُ أَنْ لَا إِلٰهَ إِلَّا أَنْتَ، أَسْتَغْفِرُكَ وَأَتُوْبُ إِلَيْكَ",
            "Subhanakallahumma wa bihamdika, asyhadu an la ilaha illa anta, astaghfiruka wa atubu ilaik",
            "Mahasuci Engkau ya Allah dan dengan memuji-Mu, aku bersaksi tiada tuhan selain Engkau, aku memohon ampun dan bertobat kepada-Mu.",
            "HR. Tirmidzi no. 3433"
        ),
        ModelDoa(
            "Doa Harian",
            "Doa Melihat Orang Tertimpa Musibah",
            "اَلْحَمْدُ لِلّٰهِ الَّذِيْ عَافَانِيْ مِمَّا ابْتَلَاكَ بِهِ وَفَضَّلَنِيْ عَلَى كَثِيْرٍ مِمَّنْ خَلَقَ تَفْضِيْلًا",
            "Alhamdulillahilladzi 'afani mimmabtalaka bihi wa faddhalani 'ala katsirin mimman khalaqa tafdhila",
            "Segala puji bagi Allah yang menyelamatkanku dari musibah yang menimpamu dan melebihkanku atas banyak makhluk-Nya.",
            "HR. Tirmidzi no. 3431"
        ),
        ModelDoa(
            "Doa Harian",
            "Doa Ziarah Kubur",
            "السَّلَامُ عَلَيْكُمْ أَهْلَ الدِّيَارِ مِنَ الْمُؤْمِنِيْنَ وَالْمُسْلِمِيْنَ، وَإِنَّا إِنْ شَاءَ اللّٰهُ بِكُمْ لَلَاحِقُوْنَ، نَسْأَلُ اللّٰهَ لَنَا وَلَكُمُ الْعَافِيَةَ",
            "Assalamu 'alaikum ahlad diyari minal mu'minina wal muslimin, wa inna insya Allahu bikum lalahiqun, nas'alullaha lana wa lakumul 'afiyah",
            "Keselamatan atas kalian, wahai penghuni kubur dari kalangan mukminin dan muslimin. Kami insya Allah akan menyusul kalian. Kami memohon kepada Allah keselamatan untuk kami dan kalian.",
            "HR. Muslim no. 974"
        ),
        ModelDoa(
            "Doa Salat dan Masjid",
            "Doa Menjawab Azan",
            "اَللّٰهُمَّ رَبَّ هٰذِهِ الدَّعْوَةِ التَّامَّةِ وَالصَّلَاةِ الْقَائِمَةِ، آتِ مُحَمَّدًا الْوَسِيْلَةَ وَالْفَضِيْلَةَ، وَابْعَثْهُ مَقَامًا مَحْمُوْدًا الَّذِيْ وَعَدْتَهُ",
            "Allahumma rabba hadzihid da'watit tammah wash shalatil qa'imah, ati Muhammadanil wasilata wal fadhilah, wab'atshu maqamam mahmudanilladzi wa'adtah",
            "Ya Allah, Tuhan seruan yang sempurna ini dan salat yang ditegakkan, berilah Muhammad wasilah dan keutamaan, dan bangkitkanlah ia pada kedudukan terpuji yang Engkau janjikan.",
            "HR. Bukhari no. 614"
        ),
        ModelDoa(
            "Doa Salat dan Masjid",
            "Doa I'tidal",
            "سَمِعَ اللّٰهُ لِمَنْ حَمِدَهُ، رَبَّنَا وَلَكَ الْحَمْدُ حَمْدًا كَثِيْرًا طَيِّبًا مُبَارَكًا فِيْهِ",
            "Sami'allahu liman hamidah, rabbana wa lakal hamdu hamdan katsiran thayyiban mubarakan fih",
            "Allah mendengar orang yang memuji-Nya. Ya Tuhan kami, bagi-Mu segala puji, pujian yang banyak, baik, dan diberkahi.",
            "HR. Bukhari no. 799"
        ),
        ModelDoa(
            "Doa Salat dan Masjid",
            "Doa Duduk Antara Dua Sujud",
            "اَللّٰهُمَّ اغْفِرْ لِيْ وَارْحَمْنِيْ وَاجْبُرْنِيْ وَارْفَعْنِيْ وَاهْدِنِيْ وَعَافِنِيْ وَارْزُقْنِيْ",
            "Allahummaghfir li warhamni wajburni warfa'ni wahdini wa 'afini warzuqni",
            "Ya Allah, ampunilah aku, rahmatilah aku, cukupilah kekuranganku, angkatlah derajatku, berilah aku petunjuk, kesehatan, dan rezeki.",
            "HR. Abu Dawud no. 850 dan Tirmidzi no. 284"
        ),
        ModelDoa(
            "Doa Salat dan Masjid",
            "Doa Qunut Witir",
            "اَللّٰهُمَّ اهْدِنِيْ فِيْمَنْ هَدَيْتَ، وَعَافِنِيْ فِيْمَنْ عَافَيْتَ، وَتَوَلَّنِيْ فِيْمَنْ تَوَلَّيْتَ، وَبَارِكْ لِيْ فِيْمَا أَعْطَيْتَ، وَقِنِيْ شَرَّ مَا قَضَيْتَ",
            "Allahummahdini fiman hadait, wa 'afini fiman 'afait, wa tawallani fiman tawallait, wa barik li fima a'thait, wa qini syarra ma qadhait",
            "Ya Allah, berilah aku petunjuk bersama orang yang Engkau beri petunjuk, kesehatan bersama orang yang Engkau beri kesehatan, perlindungan bersama orang yang Engkau lindungi, berkahilah apa yang Engkau berikan, dan jagalah aku dari keburukan ketetapan-Mu.",
            "HR. Abu Dawud no. 1425 dan Tirmidzi no. 464"
        ),
        ModelDoa(
            "Doa Al-Qur'an",
            "Doa Pemuda Al-Kahfi Memohon Rahmat",
            "رَبَّنَا آتِنَا مِنْ لَدُنْكَ رَحْمَةً وَهَيِّئْ لَنَا مِنْ أَمْرِنَا رَشَدًا",
            "Rabbana atina min ladunka rahmatan wa hayyi' lana min amrina rasyada",
            "Ya Tuhan kami, berilah kami rahmat dari sisi-Mu dan sempurnakanlah petunjuk yang lurus bagi kami dalam urusan kami.",
            "QS. Al-Kahfi ayat 10"
        ),
        ModelDoa(
            "Doa Al-Qur'an",
            "Doa Taubat Nabi Adam dan Hawa",
            "رَبَّنَا ظَلَمْنَا أَنْفُسَنَا وَإِنْ لَمْ تَغْفِرْ لَنَا وَتَرْحَمْنَا لَنَكُوْنَنَّ مِنَ الْخَاسِرِيْنَ",
            "Rabbana zhalamna anfusana wa in lam taghfir lana wa tarhamna lanakunanna minal khasirin",
            "Ya Tuhan kami, kami telah menzalimi diri kami. Jika Engkau tidak mengampuni dan merahmati kami, niscaya kami termasuk orang yang rugi.",
            "QS. Al-A'raf ayat 23"
        ),
        ModelDoa(
            "Doa Al-Qur'an",
            "Doa Memohon Kesabaran dan Kemenangan",
            "رَبَّنَا أَفْرِغْ عَلَيْنَا صَبْرًا وَثَبِّتْ أَقْدَامَنَا وَانْصُرْنَا عَلَى الْقَوْمِ الْكَافِرِيْنَ",
            "Rabbana afrigh 'alaina shabran wa tsabbit aqdamana wanshurna 'alal qaumil kafirin",
            "Ya Tuhan kami, limpahkanlah kesabaran kepada kami, teguhkanlah pendirian kami, dan tolonglah kami menghadapi orang-orang kafir.",
            "QS. Al-Baqarah ayat 250"
        ),
        ModelDoa(
            "Doa Al-Qur'an",
            "Doa Nabi Yusuf Wafat dalam Islam",
            "فَاطِرَ السَّمَاوَاتِ وَالْأَرْضِ، أَنْتَ وَلِيِّيْ فِي الدُّنْيَا وَالْآخِرَةِ، تَوَفَّنِيْ مُسْلِمًا وَأَلْحِقْنِيْ بِالصَّالِحِيْنَ",
            "Fathiras samawati wal ardh, anta waliyyi fid dunya wal akhirah, tawaffani musliman wa alhiqni bish shalihin",
            "Wahai Pencipta langit dan bumi, Engkaulah pelindungku di dunia dan akhirat. Wafatkanlah aku dalam keadaan muslim dan gabungkanlah aku dengan orang-orang saleh.",
            "QS. Yusuf ayat 101"
        ),
        ModelDoa(
            "Doa Al-Qur'an",
            "Doa Ampunan untuk Orang Tua",
            "رَبِّ اغْفِرْ لِيْ وَلِوَالِدَيَّ وَلِمَنْ دَخَلَ بَيْتِيَ مُؤْمِنًا وَلِلْمُؤْمِنِيْنَ وَالْمُؤْمِنَاتِ",
            "Rabbighfir li wa liwalidayya wa liman dakhala baitiya mu'minan wa lil mu'minina wal mu'minat",
            "Ya Tuhanku, ampunilah aku, kedua orang tuaku, orang yang masuk ke rumahku dalam keadaan beriman, serta mukminin dan mukminat.",
            "QS. Nuh ayat 28"
        ),
        ModelDoa(
            "Doa Pesan Nabi Muhammad",
            "Doa Berlindung dari Ilmu yang Tidak Bermanfaat",
            "اَللّٰهُمَّ إِنِّيْ أَعُوْذُ بِكَ مِنْ عِلْمٍ لَا يَنْفَعُ، وَمِنْ قَلْبٍ لَا يَخْشَعُ، وَمِنْ نَفْسٍ لَا تَشْبَعُ، وَمِنْ دَعْوَةٍ لَا يُسْتَجَابُ لَهَا",
            "Allahumma inni a'udzu bika min 'ilmin la yanfa', wa min qalbin la yakhsya', wa min nafsin la tasyba', wa min da'watin la yustajabu laha",
            "Ya Allah, aku berlindung kepada-Mu dari ilmu yang tidak bermanfaat, hati yang tidak khusyuk, jiwa yang tidak pernah puas, dan doa yang tidak dikabulkan.",
            "HR. Muslim no. 2722"
        ),
        ModelDoa(
            "Doa Pesan Nabi Muhammad",
            "Doa Ampunan Dosa yang Besar dan Kecil",
            "اَللّٰهُمَّ اغْفِرْ لِيْ ذَنْبِيْ كُلَّهُ، دِقَّهُ وَجِلَّهُ، وَأَوَّلَهُ وَآخِرَهُ، وَعَلَانِيَتَهُ وَسِرَّهُ",
            "Allahummaghfir li dzanbi kullahu, diqqahu wa jillahu, wa awwalahu wa akhirahu, wa 'alaniyatahu wa sirrahu",
            "Ya Allah, ampunilah seluruh dosaku: yang kecil dan besar, yang awal dan akhir, yang terang-terangan dan tersembunyi.",
            "HR. Muslim no. 483"
        ),
        ModelDoa(
            "Doa Pesan Nabi Muhammad",
            "Doa Memohon Cahaya",
            "اَللّٰهُمَّ اجْعَلْ فِيْ قَلْبِيْ نُوْرًا، وَفِيْ لِسَانِيْ نُوْرًا، وَاجْعَلْ فِيْ سَمْعِيْ نُوْرًا، وَاجْعَلْ فِيْ بَصَرِيْ نُوْرًا",
            "Allahummaj'al fi qalbi nura, wa fi lisani nura, waj'al fi sam'i nura, waj'al fi bashari nura",
            "Ya Allah, jadikanlah cahaya di hatiku, cahaya di lisanku, cahaya di pendengaranku, dan cahaya di penglihatanku.",
            "HR. Bukhari no. 6316 dan Muslim no. 763"
        ),
        ModelDoa(
            "Doa Orang Tua dan Keluarga",
            "Doa Kasih Sayang untuk Orang Tua",
            "رَبِّ ارْحَمْهُمَا كَمَا رَبَّيَانِيْ صَغِيْرًا",
            "Rabbirhamhuma kama rabbayani shaghira",
            "Ya Tuhanku, sayangilah keduanya sebagaimana keduanya menyayangiku sewaktu aku kecil.",
            "QS. Al-Isra ayat 24"
        ),
        ModelDoa(
            "Doa Sakit dan Kesembuhan",
            "Doa Ketika Demam",
            "بِسْمِ اللّٰهِ الْكَبِيْرِ، أَعُوْذُ بِاللّٰهِ الْعَظِيْمِ مِنْ شَرِّ كُلِّ عِرْقٍ نَعَّارٍ، وَمِنْ شَرِّ حَرِّ النَّارِ",
            "Bismillahil kabir, a'udzu billahil 'azhim min syarri kulli 'irqin na''ar, wa min syarri harrin nar",
            "Dengan nama Allah Yang Mahabesar, aku berlindung kepada Allah Yang Mahaagung dari keburukan setiap urat yang berdenyut menyakitkan dan dari panasnya api.",
            "HR. Tirmidzi no. 2075"
        ),
        ModelDoa(
            "Doa Perlindungan",
            "Doa Berlindung dari Mimpi Buruk",
            "اَللّٰهُمَّ إِنِّيْ أَعُوْذُ بِكَ مِنْ عَمَلِ الشَّيْطَانِ وَسَيِّئَاتِ الْأَحْلَامِ",
            "Allahumma inni a'udzu bika min 'amalisy syaithani wa sayyi'atil ahlam",
            "Ya Allah, sesungguhnya aku berlindung kepada-Mu dari perbuatan setan dan mimpi-mimpi yang buruk.",
            "HR. Ibnu As-Sunni dalam Amalul Yaum wal Lailah"
        ),
        ModelDoa(
            "Doa Perlindungan",
            "Doa Berlindung dari Keburukan Diri dan Setan",
            "اَللّٰهُمَّ عَالِمَ الْغَيْبِ وَالشَّهَادَةِ، فَاطِرَ السَّمَاوَاتِ وَالْأَرْضِ، رَبَّ كُلِّ شَيْءٍ وَمَلِيْكَهُ، أَشْهَدُ أَنْ لَا إِلٰهَ إِلَّا أَنْتَ، أَعُوْذُ بِكَ مِنْ شَرِّ نَفْسِيْ وَمِنْ شَرِّ الشَّيْطَانِ وَشِرْكِهِ",
            "Allahumma 'alimal ghaibi wasy syahadah, fathiras samawati wal ardh, rabba kulli syai'in wa malikahu, asyhadu an la ilaha illa anta, a'udzu bika min syarri nafsi wa min syarrisy syaithani wa syirkih",
            "Ya Allah, Yang mengetahui yang gaib dan yang nyata, Pencipta langit dan bumi, Tuhan dan Raja segala sesuatu, aku bersaksi tiada tuhan selain Engkau. Aku berlindung kepada-Mu dari keburukan diriku dan dari keburukan serta kesyirikan setan.",
            "HR. Abu Dawud no. 5067 dan Tirmidzi no. 3392"
        ),
        ModelDoa(
            "Doa Harian",
            "Doa Ketika Melihat Hilal",
            "اَللّٰهُ أَكْبَرُ، اَللّٰهُمَّ أَهِلَّهُ عَلَيْنَا بِالْأَمْنِ وَالْإِيْمَانِ، وَالسَّلَامَةِ وَالْإِسْلَامِ، وَالتَّوْفِيْقِ لِمَا تُحِبُّ وَتَرْضَى، رَبُّنَا وَرَبُّكَ اللّٰهُ",
            "Allahu akbar, Allahumma ahillahu 'alaina bil amni wal iman, was salamati wal islam, wat taufiqi lima tuhibbu wa tardha, rabbuna wa rabbukallah",
            "Allah Mahabesar. Ya Allah, tampakkanlah hilal ini kepada kami dengan keamanan dan keimanan, keselamatan dan keislaman, serta taufik untuk melakukan apa yang Engkau cintai dan ridai. Tuhan kami dan Tuhanmu adalah Allah.",
            "HR. Tirmidzi no. 3451"
        ),
        ModelDoa(
            "Doa Harian",
            "Doa Lupa Membaca Bismillah Saat Makan",
            "بِسْمِ اللّٰهِ أَوَّلَهُ وَآخِرَهُ",
            "Bismillahi awwalahu wa akhirahu",
            "Dengan nama Allah pada awal dan akhirnya.",
            "HR. Abu Dawud no. 3767 dan Tirmidzi no. 1858"
        ),
        ModelDoa(
            "Doa Harian",
            "Doa Sesudah Minum Susu",
            "اَللّٰهُمَّ بَارِكْ لَنَا فِيْهِ وَزِدْنَا مِنْهُ",
            "Allahumma barik lana fihi wa zidna minhu",
            "Ya Allah, berkahilah kami padanya dan tambahkanlah untuk kami darinya.",
            "HR. Abu Dawud no. 3730 dan Tirmidzi no. 3455"
        ),
        ModelDoa(
            "Doa Harian",
            "Doa Ketika Marah",
            "أَعُوْذُ بِاللّٰهِ مِنَ الشَّيْطَانِ الرَّجِيْمِ",
            "A'udzu billahi minasy syaithanir rajim",
            "Aku berlindung kepada Allah dari setan yang terkutuk.",
            "HR. Bukhari no. 6115 dan Muslim no. 2610"
        ),
        ModelDoa(
            "Doa Harian",
            "Doa Melepas Pakaian",
            "بِسْمِ اللّٰهِ",
            "Bismillah",
            "Dengan nama Allah.",
            "HR. Tirmidzi no. 606"
        ),
        ModelDoa(
            "Doa Salat dan Masjid",
            "Doa Sujud Tilawah",
            "سَجَدَ وَجْهِيْ لِلَّذِيْ خَلَقَهُ وَشَقَّ سَمْعَهُ وَبَصَرَهُ بِحَوْلِهِ وَقُوَّتِهِ",
            "Sajada wajhi lilladzi khalaqahu wa syaqqa sam'ahu wa basharahu bihaulihi wa quwwatih",
            "Wajahku bersujud kepada Zat yang menciptakannya serta membuka pendengaran dan penglihatannya dengan daya dan kekuatan-Nya.",
            "HR. Abu Dawud no. 1414"
        ),
        ModelDoa(
            "Doa Salat dan Masjid",
            "Doa Memohon Pertolongan Berdzikir dan Bersyukur",
            "اَللّٰهُمَّ أَعِنِّيْ عَلَى ذِكْرِكَ وَشُكْرِكَ وَحُسْنِ عِبَادَتِكَ",
            "Allahumma a'inni 'ala dzikrika wa syukrika wa husni 'ibadatik",
            "Ya Allah, tolonglah aku untuk berdzikir kepada-Mu, bersyukur kepada-Mu, dan beribadah kepada-Mu dengan baik.",
            "HR. Abu Dawud no. 1522"
        ),
        ModelDoa(
            "Doa Salat dan Masjid",
            "Bacaan Tasyahud",
            "اَلتَّحِيَّاتُ لِلّٰهِ وَالصَّلَوَاتُ وَالطَّيِّبَاتُ، اَلسَّلَامُ عَلَيْكَ أَيُّهَا النَّبِيُّ وَرَحْمَةُ اللّٰهِ وَبَرَكَاتُهُ، اَلسَّلَامُ عَلَيْنَا وَعَلَى عِبَادِ اللّٰهِ الصَّالِحِيْنَ، أَشْهَدُ أَنْ لَا إِلٰهَ إِلَّا اللّٰهُ وَأَشْهَدُ أَنَّ مُحَمَّدًا عَبْدُهُ وَرَسُوْلُهُ",
            "At-tahiyyatu lillahi was shalawatu wat thayyibat, as-salamu 'alaika ayyuhan nabiyyu wa rahmatullahi wa barakatuh, as-salamu 'alaina wa 'ala 'ibadillahis shalihin, asyhadu an la ilaha illallah wa asyhadu anna Muhammadan 'abduhu wa rasuluh",
            "Segala penghormatan, salawat, dan kebaikan hanya untuk Allah. Keselamatan, rahmat, dan berkah Allah semoga tercurah kepadamu wahai Nabi. Keselamatan semoga tercurah kepada kami dan hamba-hamba Allah yang saleh. Aku bersaksi tiada tuhan selain Allah dan Muhammad adalah hamba serta utusan-Nya.",
            "HR. Bukhari no. 831 dan Muslim no. 402"
        ),
        ModelDoa(
            "Doa Al-Qur'an",
            "Doa Memohon Ampunan dan Keteguhan",
            "رَبَّنَا اغْفِرْ لَنَا ذُنُوْبَنَا وَإِسْرَافَنَا فِيْ أَمْرِنَا وَثَبِّتْ أَقْدَامَنَا وَانْصُرْنَا عَلَى الْقَوْمِ الْكَافِرِيْنَ",
            "Rabbanaghfir lana dzunubana wa israfana fi amrina wa tsabbit aqdamana wanshurna 'alal qaumil kafirin",
            "Tuhan kami, ampunilah dosa-dosa kami dan tindakan kami yang berlebihan dalam urusan kami, teguhkanlah pendirian kami, dan tolonglah kami menghadapi orang-orang kafir.",
            "QS. Ali Imran ayat 147"
        ),
        ModelDoa(
            "Doa Al-Qur'an",
            "Doa Memikirkan Ciptaan Allah",
            "رَبَّنَا مَا خَلَقْتَ هٰذَا بَاطِلًا سُبْحَانَكَ فَقِنَا عَذَابَ النَّارِ",
            "Rabbana ma khalaqta hadza bathilan subhanaka faqina 'adzaban nar",
            "Tuhan kami, tidaklah Engkau menciptakan semua ini sia-sia. Mahasuci Engkau, lindungilah kami dari azab neraka.",
            "QS. Ali Imran ayat 191"
        ),
        ModelDoa(
            "Doa Al-Qur'an",
            "Doa Nabi Zakaria Memohon Keturunan",
            "رَبِّ لَا تَذَرْنِيْ فَرْدًا وَأَنْتَ خَيْرُ الْوَارِثِيْنَ",
            "Rabbi la tadzarni fardan wa anta khairul waritsin",
            "Tuhanku, janganlah Engkau biarkan aku hidup seorang diri, dan Engkaulah sebaik-baik pewaris.",
            "QS. Al-Anbiya ayat 89"
        ),
        ModelDoa(
            "Doa Al-Qur'an",
            "Doa Nabi Musa Memohon Kebaikan",
            "رَبِّ إِنِّيْ لِمَا أَنْزَلْتَ إِلَيَّ مِنْ خَيْرٍ فَقِيْرٌ",
            "Rabbi inni lima anzalta ilayya min khairin faqir",
            "Tuhanku, sesungguhnya aku sangat memerlukan kebaikan yang Engkau turunkan kepadaku.",
            "QS. Al-Qasas ayat 24"
        ),
        ModelDoa(
            "Doa Al-Qur'an",
            "Doa Memohon Cahaya yang Sempurna",
            "رَبَّنَا أَتْمِمْ لَنَا نُوْرَنَا وَاغْفِرْ لَنَا إِنَّكَ عَلَى كُلِّ شَيْءٍ قَدِيْرٌ",
            "Rabbana atmim lana nurana waghfir lana innaka 'ala kulli syai'in qadir",
            "Tuhan kami, sempurnakanlah cahaya kami untuk kami dan ampunilah kami. Sesungguhnya Engkau Mahakuasa atas segala sesuatu.",
            "QS. At-Tahrim ayat 8"
        ),
        ModelDoa(
            "Doa Pesan Nabi Muhammad",
            "Doa Memohon Keselamatan Dunia dan Akhirat",
            "اَللّٰهُمَّ إِنِّيْ أَسْأَلُكَ الْعَافِيَةَ فِي الدُّنْيَا وَالْآخِرَةِ",
            "Allahumma inni as'alukal 'afiyata fid dunya wal akhirah",
            "Ya Allah, sesungguhnya aku memohon kepada-Mu keselamatan di dunia dan akhirat.",
            "HR. Abu Dawud no. 5074 dan Tirmidzi no. 3512"
        ),
        ModelDoa(
            "Doa Pesan Nabi Muhammad",
            "Doa Ampunan Seluruh Dosa",
            "اَللّٰهُمَّ اغْفِرْ لِيْ ذَنْبِيْ كُلَّهُ، دِقَّهُ وَجِلَّهُ، وَأَوَّلَهُ وَآخِرَهُ، وَعَلَانِيَتَهُ وَسِرَّهُ",
            "Allahummaghfir li dzanbi kullahu, diqqahu wa jillahu, wa awwalahu wa akhirahu, wa 'alaniyatahu wa sirrahu",
            "Ya Allah, ampunilah seluruh dosaku, yang kecil dan yang besar, yang awal dan yang akhir, yang terang-terangan dan yang tersembunyi.",
            "HR. Muslim no. 483"
        ),
        ModelDoa(
            "Doa Pesan Nabi Muhammad",
            "Doa Berlindung dari Keburukan Amal",
            "اَللّٰهُمَّ إِنِّيْ أَعُوْذُ بِكَ مِنْ شَرِّ مَا عَمِلْتُ وَمِنْ شَرِّ مَا لَمْ أَعْمَلْ",
            "Allahumma inni a'udzu bika min syarri ma 'amiltu wa min syarri ma lam a'mal",
            "Ya Allah, sesungguhnya aku berlindung kepada-Mu dari keburukan apa yang telah aku kerjakan dan keburukan apa yang belum aku kerjakan.",
            "HR. Muslim no. 2716"
        ),
        ModelDoa(
            "Doa Orang Tua dan Keluarga",
            "Doa Memohon Anak yang Saleh",
            "رَبِّ هَبْ لِيْ مِنَ الصَّالِحِيْنَ",
            "Rabbi hab li minas shalihin",
            "Tuhanku, anugerahkanlah kepadaku anak yang termasuk orang-orang saleh.",
            "QS. As-Saffat ayat 100"
        ),
        ModelDoa(
            "Doa Orang Tua dan Keluarga",
            "Doa Syukur dan Perbaikan Keturunan",
            "رَبِّ أَوْزِعْنِيْ أَنْ أَشْكُرَ نِعْمَتَكَ الَّتِيْ أَنْعَمْتَ عَلَيَّ وَعَلَى وَالِدَيَّ وَأَنْ أَعْمَلَ صَالِحًا تَرْضَاهُ وَأَصْلِحْ لِيْ فِيْ ذُرِّيَّتِيْ",
            "Rabbi awzi'ni an asykura ni'matakallati an'amta 'alayya wa 'ala walidayya wa an a'mala shalihan tardhahu wa ashlih li fi dzurriyyati",
            "Tuhanku, berilah aku ilham untuk tetap mensyukuri nikmat-Mu yang telah Engkau anugerahkan kepadaku dan kedua orang tuaku, dan untuk mengerjakan amal saleh yang Engkau ridai, serta berilah kebaikan kepadaku pada keturunanku.",
            "QS. Al-Ahqaf ayat 15"
        ),
        ModelDoa(
            "Doa Rezeki dan Hutang",
            "Doa Memohon Pelunasan Hutang dan Kecukupan",
            "اَللّٰهُمَّ رَبَّ السَّمَاوَاتِ وَرَبَّ الْأَرْضِ وَرَبَّ الْعَرْشِ الْعَظِيْمِ، اِقْضِ عَنَّا الدَّيْنَ وَأَغْنِنَا مِنَ الْفَقْرِ",
            "Allahumma rabbas samawati wa rabbal ardhi wa rabbal 'arsyil 'azhim, iqdhi 'annad daina wa aghnina minal faqr",
            "Ya Allah, Tuhan langit, Tuhan bumi, dan Tuhan Arasy yang agung, lunasilah hutang kami dan cukupkanlah kami dari kefakiran.",
            "HR. Muslim no. 2713"
        ),
        ModelDoa(
            "Doa Rezeki dan Hutang",
            "Doa Berlindung dari Kikir dan Kefakiran",
            "اَللّٰهُمَّ إِنِّيْ أَعُوْذُ بِكَ مِنَ الْبُخْلِ وَالْكَسَلِ، وَأَرْذَلِ الْعُمُرِ، وَعَذَابِ الْقَبْرِ، وَفِتْنَةِ الْمَحْيَا وَالْمَمَاتِ",
            "Allahumma inni a'udzu bika minal bukhli wal kasal, wa ardzalil 'umur, wa 'adzabil qabr, wa fitnatil mahya wal mamat",
            "Ya Allah, sesungguhnya aku berlindung kepada-Mu dari kikir dan malas, umur yang sangat tua dan lemah, azab kubur, serta fitnah kehidupan dan kematian.",
            "HR. Bukhari no. 2823"
        ),
        ModelDoa(
            "Doa Rezeki dan Hutang",
            "Doa Memohon Kemudahan Urusan",
            "اَللّٰهُمَّ لَا سَهْلَ إِلَّا مَا جَعَلْتَهُ سَهْلًا، وَأَنْتَ تَجْعَلُ الْحَزْنَ إِذَا شِئْتَ سَهْلًا",
            "Allahumma la sahla illa ma ja'altahu sahla, wa anta taj'alul hazna idza syi'ta sahla",
            "Ya Allah, tidak ada kemudahan kecuali yang Engkau jadikan mudah, dan Engkau menjadikan kesulitan, jika Engkau kehendaki, menjadi mudah.",
            "HR. Ibnu Hibban no. 2427"
        ),
        ModelDoa(
            "Doa Sakit dan Kesembuhan",
            "Doa Memohon Kesehatan Badan",
            "اَللّٰهُمَّ عَافِنِيْ فِيْ بَدَنِيْ، اَللّٰهُمَّ عَافِنِيْ فِيْ سَمْعِيْ، اَللّٰهُمَّ عَافِنِيْ فِيْ بَصَرِيْ",
            "Allahumma 'afini fi badani, Allahumma 'afini fi sam'i, Allahumma 'afini fi bashari",
            "Ya Allah, sehatkanlah badanku. Ya Allah, sehatkanlah pendengaranku. Ya Allah, sehatkanlah penglihatanku.",
            "HR. Abu Dawud no. 5090"
        ),
        ModelDoa(
            "Doa Sakit dan Kesembuhan",
            "Doa Ruqyah dengan Nama Allah",
            "بِسْمِ اللّٰهِ أَرْقِيْكَ، مِنْ كُلِّ شَيْءٍ يُؤْذِيْكَ، مِنْ شَرِّ كُلِّ نَفْسٍ أَوْ عَيْنِ حَاسِدٍ، اَللّٰهُ يَشْفِيْكَ، بِسْمِ اللّٰهِ أَرْقِيْكَ",
            "Bismillahi arqika, min kulli syai'in yu'dzika, min syarri kulli nafsin au 'aini hasidin, Allahu yasyfika, bismillahi arqika",
            "Dengan nama Allah aku meruqyahmu, dari segala sesuatu yang menyakitimu, dari keburukan setiap jiwa atau mata yang dengki. Allah menyembuhkanmu. Dengan nama Allah aku meruqyahmu.",
            "HR. Muslim no. 2186"
        ),
        ModelDoa(
            "Doa Perlindungan",
            "Doa Berlindung dari Bala yang Berat",
            "اَللّٰهُمَّ إِنِّيْ أَعُوْذُ بِكَ مِنْ جَهْدِ الْبَلَاءِ، وَدَرَكِ الشَّقَاءِ، وَسُوْءِ الْقَضَاءِ، وَشَمَاتَةِ الْأَعْدَاءِ",
            "Allahumma inni a'udzu bika min jahdil bala', wa darakisy syaqa', wa su'il qadha', wa syamatatil a'da'",
            "Ya Allah, sesungguhnya aku berlindung kepada-Mu dari beratnya bala, terjerumus dalam kesengsaraan, buruknya ketetapan, dan kegembiraan musuh atas musibahku.",
            "HR. Bukhari no. 6347 dan Muslim no. 2707"
        ),
        ModelDoa(
            "Doa Perlindungan",
            "Doa Berlindung dari Fitnah Hidup dan Mati",
            "اَللّٰهُمَّ إِنِّيْ أَعُوْذُ بِكَ مِنْ فِتْنَةِ الْمَحْيَا وَالْمَمَاتِ",
            "Allahumma inni a'udzu bika min fitnatil mahya wal mamat",
            "Ya Allah, sesungguhnya aku berlindung kepada-Mu dari fitnah kehidupan dan kematian.",
            "HR. Bukhari no. 1377"
        ),
        ModelDoa(
            "Doa Perlindungan",
            "Doa Berlindung dari Lemah dan Malas",
            "اَللّٰهُمَّ إِنِّيْ أَعُوْذُ بِكَ مِنَ الْعَجْزِ وَالْكَسَلِ، وَالْجُبْنِ وَالْبُخْلِ، وَالْهَرَمِ، وَعَذَابِ الْقَبْرِ",
            "Allahumma inni a'udzu bika minal 'ajzi wal kasal, wal jubni wal bukhl, wal haram, wa 'adzabil qabr",
            "Ya Allah, sesungguhnya aku berlindung kepada-Mu dari kelemahan dan kemalasan, kepengecutan dan kekikiran, usia yang sangat tua dan lemah, serta azab kubur.",
            "HR. Bukhari no. 6367 dan Muslim no. 2706"
        ),
    )
}
