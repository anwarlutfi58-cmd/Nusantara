package com.lutfi.nusantaraai

data class QoriData(
    val id: String,
    val nama: String,
    val linkPerAyat: String,
    val linkPerSurat: String? = null
)

object DataQori {
    // Alamat per ayat: everyayah.com (nama folder diverifikasi 12 Des 2026).
    // Alamat per surat: quranicaudio.com / mp3quran.net.
    val QORI_SURAT_ONLY = listOf(
        QoriData("Mishary_Rashid_Alafasy_128kbps", "Syaikh Mishary Rashid Alafasy", "https://everyayah.com/data/Alafasy_128kbps/", "https://download.quranicaudio.com/quran/mishaari_raashid_al_3afaasee/"),
        QoriData("Abdullah_Matroud_128kbps", "Syaikh Abdullah Matroud", "https://everyayah.com/data/Abdullah_Matroud_128kbps/", "https://download.quranicaudio.com/quran/abdullah_matroud/"),
        QoriData("Hani_Rifai_192kbps", "Syaikh Hani Ar-Rifai", "https://everyayah.com/data/Hani_Rifai_192kbps/", "https://server8.mp3quran.net/hani/"),
        QoriData("Nabil_Rifai_128kbps", "Syaikh Nabil Rifai", "https://everyayah.com/data/Nabil_Rifai_128kbps/", "https://server6.mp3quran.net/nabil/"),
        QoriData("Yousef_Al_Soufi_128kbps", "Syaikh Yousef Al-Soufi", "https://everyayah.com/data/Yousef_Al_Soufi_128kbps/", "https://server8.mp3quran.net/yousef/"),
        QoriData("Mahmoud_Al_Banna_128kbps", "Syaikh Mahmoud Al-Banna", "https://everyayah.com/data/Mahmoud_Al_Banna_128kbps/", "https://cdn.mp3quran.net/audio/mahmoud-banna/r1/"),
        QoriData("Idrees_Abkar_full", "Syaikh Idrees Abkar", "https://cdn.mp3quran.net/audio/idrees-abkar/r1/", "https://cdn.mp3quran.net/audio/idrees-abkar/r1/"),
        QoriData("Saleh_Al_Habdan_full", "Syaikh Saleh Al-Habdan", "https://cdn.mp3quran.net/audio/saleh-habdan/r1/", "https://cdn.mp3quran.net/audio/saleh-habdan/r1/"),
        QoriData("Dawood_Hamza_full", "Syaikh Dawood Hamza", "https://cdn.mp3quran.net/audio/dawood-hamza/r1/", "https://cdn.mp3quran.net/audio/dawood-hamza/r1/"),
        QoriData("Hatem_Fareed_full", "Syaikh Hatem Fareed", "https://cdn.mp3quran.net/audio/hatem-waer/r1/", "https://cdn.mp3quran.net/audio/hatem-waer/r1/"),
        // Tunaiji per surat: mp3quran.net (pusat sama seperti qari full-surat lain,
        // terverifikasi di daftar resmi mp3quran 12 Des 2026, 114 surat).
        QoriData("khalefa_al_tunaiji_64kbps", "Syaikh Khalifa Al-Tunaiji", "https://everyayah.com/data/khalefa_al_tunaiji_64kbps/", "https://cdn.mp3quran.net/audio/khalifa-tunaiji/r1/")
    )

    val QORI_AYAT_ONLY = listOf(
        QoriData("Alafasy_128kbps", "Syaikh Mishary Rashid Alafasy", "https://everyayah.com/data/Alafasy_128kbps/", "https://everyayah.com/data/Alafasy_128kbps/"),
        QoriData("khalefa_al_tunaiji_64kbps", "Syaikh Khalifa Al-Tunaiji", "https://everyayah.com/data/khalefa_al_tunaiji_64kbps/", "https://cdn.mp3quran.net/audio/khalifa-tunaiji/r1/"),
        QoriData("Abdul_Basit_Murattal_192kbps", "Syaikh Abdul Basit (Murattal)", "https://everyayah.com/data/Abdul_Basit_Murattal_192kbps/", "https://everyayah.com/data/Abdul_Basit_Murattal_192kbps/"),
        QoriData("Abdurrahmaan_As-Sudais_192kbps", "Syaikh Abdurrahman As-Sudais", "https://everyayah.com/data/Abdurrahmaan_As-Sudais_192kbps/", "https://everyayah.com/data/Abdurrahmaan_As-Sudais_192kbps/"),
        QoriData("Saood_ash-Shuraym_128kbps", "Syaikh Saud Asy-Syuraim", "https://everyayah.com/data/Saood_ash-Shuraym_128kbps/", "https://everyayah.com/data/Saood_ash-Shuraym_128kbps/"),
        QoriData("Husary_128kbps", "Syaikh Mahmoud Khalil Al-Husary", "https://everyayah.com/data/Husary_128kbps/", "https://everyayah.com/data/Husary_128kbps/"),
        QoriData("Minshawy_Murattal_128kbps", "Syaikh Muhammad Al-Minshawi", "https://everyayah.com/data/Minshawy_Murattal_128kbps/", "https://everyayah.com/data/Minshawy_Murattal_128kbps/"),
        QoriData("Abdullah_Basfar_192kbps", "Syaikh Abdullah Basfar", "https://everyayah.com/data/Abdullah_Basfar_192kbps/", "https://everyayah.com/data/Abdullah_Basfar_192kbps/"),
        QoriData("ahmed_ibn_ali_al_ajamy_128kbps", "Syaikh Ahmed Al-Ajamy", "https://everyayah.com/data/ahmed_ibn_ali_al_ajamy_128kbps/", "https://everyayah.com/data/ahmed_ibn_ali_al_ajamy_128kbps/"),
        QoriData("Hudhaify_128kbps", "Syaikh Ali Al-Huthaify", "https://everyayah.com/data/Hudhaify_128kbps/", "https://everyayah.com/data/Hudhaify_128kbps/"),
        QoriData("Ghamadi_40kbps", "Syaikh Saad Al-Ghamdi", "https://everyayah.com/data/Ghamadi_40kbps/", "https://everyayah.com/data/Ghamadi_40kbps/"),
        QoriData("Hani_Rifai_192kbps", "Syaikh Hani Ar-Rifai", "https://everyayah.com/data/Hani_Rifai_192kbps/", "https://everyayah.com/data/Hani_Rifai_192kbps/"),
        QoriData("Ibrahim_Akhdar_32kbps", "Syaikh Ibrahim Al-Akhdar", "https://everyayah.com/data/Ibrahim_Akhdar_32kbps/", "https://everyayah.com/data/Ibrahim_Akhdar_32kbps/"),
        QoriData("Muhammad_Ayyoub_128kbps", "Syaikh Muhammad Ayyoub", "https://everyayah.com/data/Muhammad_Ayyoub_128kbps/", "https://everyayah.com/data/Muhammad_Ayyoub_128kbps/"),
        QoriData("Muhammad_Jibreel_128kbps", "Syaikh Muhammad Jibreel", "https://everyayah.com/data/Muhammad_Jibreel_128kbps/", "https://everyayah.com/data/Muhammad_Jibreel_128kbps/"),
        QoriData("Mustafa_Ismail_48kbps", "Syaikh Mustafa Ismail", "https://everyayah.com/data/Mustafa_Ismail_48kbps/", "https://everyayah.com/data/Mustafa_Ismail_48kbps/"),
        QoriData("Nasser_Alqatami_128kbps", "Syaikh Nasser Al-Qatami", "https://everyayah.com/data/Nasser_Alqatami_128kbps/", "https://everyayah.com/data/Nasser_Alqatami_128kbps/"),
        QoriData("Sahl_Yassin_128kbps", "Syaikh Sahl Yassin", "https://everyayah.com/data/Sahl_Yassin_128kbps/", "https://everyayah.com/data/Sahl_Yassin_128kbps/"),
        QoriData("Salah_Al_Budair_128kbps", "Syaikh Salah Al-Budair", "https://everyayah.com/data/Salah_Al_Budair_128kbps/", "https://everyayah.com/data/Salah_Al_Budair_128kbps/"),
        QoriData("Yaser_Salamah_128kbps", "Syaikh Yaser Salamah", "https://everyayah.com/data/Yaser_Salamah_128kbps/", "https://everyayah.com/data/Yaser_Salamah_128kbps/"),
        QoriData("Yasser_Ad-Dussary_128kbps", "Syaikh Yasser Ad-Dussary", "https://everyayah.com/data/Yasser_Ad-Dussary_128kbps/", "https://everyayah.com/data/Yasser_Ad-Dussary_128kbps/"),
        QoriData("Akram_AlAlaqimy_128kbps", "Syaikh Akram Al-Alaqimy", "https://everyayah.com/data/Akram_AlAlaqimy_128kbps/", "https://everyayah.com/data/Akram_AlAlaqimy_128kbps/"),
        QoriData("Fares_Abbad_64kbps", "Syaikh Fares Abbad", "https://everyayah.com/data/Fares_Abbad_64kbps/", "https://everyayah.com/data/Fares_Abbad_64kbps/"),
        QoriData("Mohammad_al_Tablaway_128kbps", "Syaikh Mohammad Al-Tablaway", "https://everyayah.com/data/Mohammad_al_Tablaway_128kbps/", "https://everyayah.com/data/Mohammad_al_Tablaway_128kbps/"),
        QoriData("Muhsin_Al_Qasim_192kbps", "Syaikh Abdul Muhsin Al-Qasim", "https://everyayah.com/data/Muhsin_Al_Qasim_192kbps/", "https://everyayah.com/data/Muhsin_Al_Qasim_192kbps/"),
        QoriData("Ali_Jaber_64kbps", "Syaikh Ali Jaber", "https://everyayah.com/data/Ali_Jaber_64kbps/", "https://everyayah.com/data/Ali_Jaber_64kbps/"),
        QoriData("Abdullaah_3awwaad_Al-Juhaynee_128kbps", "Syaikh Abdullah Al-Juhany", "https://everyayah.com/data/Abdullaah_3awwaad_Al-Juhaynee_128kbps/", "https://everyayah.com/data/Abdullaah_3awwaad_Al-Juhaynee_128kbps/"),
        QoriData("Aziz_Alili_128kbps", "Syaikh Aziz Alili", "https://everyayah.com/data/Aziz_Alili_128kbps/", "https://everyayah.com/data/Aziz_Alili_128kbps/"),
        QoriData("Parhizgar_48kbps", "Syaikh Parhizgar", "https://everyayah.com/data/Parhizgar_48kbps/", "https://everyayah.com/data/Parhizgar_48kbps/")
    )
}