package com.lutfi.nusantaraai

data class BatasJuz(val s: Int, val a: Int, val sEnd: Int, val aEnd: Int)

object DataQuran {
    val DAFTAR_BATAS_JUZ = listOf(
        BatasJuz(1, 1, 2, 141), BatasJuz(2, 142, 2, 252), BatasJuz(2, 253, 3, 92),
        BatasJuz(3, 93, 4, 23), BatasJuz(4, 24, 4, 147), BatasJuz(4, 148, 5, 81),
        BatasJuz(5, 82, 6, 110), BatasJuz(6, 111, 7, 87), BatasJuz(7, 88, 8, 40),
        BatasJuz(8, 41, 9, 92), BatasJuz(9, 93, 11, 5), BatasJuz(11, 6, 12, 52),
        BatasJuz(12, 53, 14, 52), BatasJuz(15, 1, 16, 128), BatasJuz(17, 1, 18, 74),
        BatasJuz(18, 75, 20, 135), BatasJuz(21, 1, 22, 78), BatasJuz(23, 1, 25, 20),
        BatasJuz(25, 21, 27, 55), BatasJuz(27, 56, 29, 45), BatasJuz(29, 46, 33, 30),
        BatasJuz(33, 31, 36, 27), BatasJuz(36, 28, 39, 31), BatasJuz(39, 32, 41, 46),
        BatasJuz(41, 47, 45, 37), BatasJuz(46, 1, 51, 30), BatasJuz(51, 31, 57, 29),
        BatasJuz(58, 1, 66, 12), BatasJuz(67, 1, 77, 50), BatasJuz(78, 1, 114, 6)
    )

    fun ambilDataSurah(): List<ModelSurah> {
        return listOf(
            ModelSurah(1, "Al-Fatihah", 7), ModelSurah(2, "Al-Baqarah", 286), ModelSurah(3, "Ali 'Imran", 200),
            ModelSurah(4, "An-Nisa'", 176), ModelSurah(5, "Al-Ma'idah", 120), ModelSurah(6, "Al-An'am", 165),
            ModelSurah(7, "Al-A'raf", 206), ModelSurah(8, "Al-Anfal", 75), ModelSurah(9, "At-Taubah", 129),
            ModelSurah(10, "Yunus", 109), ModelSurah(11, "Hud", 123), ModelSurah(12, "Yusuf", 111),
            ModelSurah(13, "Ar-Ra'd", 43), ModelSurah(14, "Ibrahim", 52), ModelSurah(15, "Al-Hijr", 99),
            ModelSurah(16, "An-Nahl", 128), ModelSurah(17, "Al-Isra'", 111), ModelSurah(18, "Al-Kahf", 110),
            ModelSurah(19, "Maryam", 98), ModelSurah(20, "Ta-Ha", 135), ModelSurah(21, "Al-Anbiya", 112),
            ModelSurah(22, "Al-Hajj", 78), ModelSurah(23, "Al-Mu'minun", 118), ModelSurah(24, "An-Nur", 64),
            ModelSurah(25, "Al-Furqan", 77), ModelSurah(26, "Asy-Syu'ara'", 227), ModelSurah(27, "An-Naml", 93),
            ModelSurah(28, "Al-Qasas", 88), ModelSurah(29, "Al-'Ankabut", 69), ModelSurah(30, "Ar-Rum", 60),
            ModelSurah(31, "Luqman", 34), ModelSurah(32, "As-Sajdah", 30), ModelSurah(33, "Al-Ahzab", 73),
            ModelSurah(34, "Saba'", 54), ModelSurah(35, "Fatir", 45), ModelSurah(36, "Yasin", 83),
            ModelSurah(37, "As-Saffat", 182), ModelSurah(38, "Sad", 88), ModelSurah(39, "Az-Zumar", 75),
            ModelSurah(40, "Ghafir", 85), ModelSurah(41, "Fussilat", 54), ModelSurah(42, "Asy-Syura", 53),
            ModelSurah(43, "Az-Zukhruf", 89), ModelSurah(44, "Ad-Dukhan", 59), ModelSurah(45, "Al-Jasiyah", 37),
            ModelSurah(46, "Al-Ahqaf", 35), ModelSurah(47, "Muhammad", 38), ModelSurah(48, "Al-Fath", 29),
            ModelSurah(49, "Al-Hujurat", 18), ModelSurah(50, "Qaf", 45), ModelSurah(51, "Az-Zariyat", 60),
            ModelSurah(52, "At-Tur", 49), ModelSurah(53, "An-Najm", 62), ModelSurah(54, "Al-Qamar", 55),
            ModelSurah(55, "Ar-Rahman", 78), ModelSurah(56, "Al-Waqi'ah", 96), ModelSurah(57, "Al-Hadid", 29),
            ModelSurah(58, "Al-Mujadilah", 22), ModelSurah(59, "Al-Hasyr", 24), ModelSurah(60, "Al-Mumtahanah", 13),
            ModelSurah(61, "As-Saff", 14), ModelSurah(62, "Al-Jumu'ah", 11), ModelSurah(63, "Al-Munafiqun", 11),
            ModelSurah(64, "At-Tagabun", 18), ModelSurah(65, "At-Talaq", 12), ModelSurah(66, "At-Tahrim", 12),
            ModelSurah(67, "Al-Mulk", 30), ModelSurah(68, "Al-Qalam", 52), ModelSurah(69, "Al-Haqqah", 52),
            ModelSurah(70, "Al-Ma'arij", 44), ModelSurah(71, "Nuh", 28), ModelSurah(72, "Al-Jinn", 28),
            ModelSurah(73, "Al-Muzzammil", 20), ModelSurah(74, "Al-Muddassir", 56), ModelSurah(75, "Al-Qiyamah", 40),
            ModelSurah(76, "Al-Insan", 31), ModelSurah(77, "Al-Mursalat", 50), ModelSurah(78, "An-Naba'", 40),
            ModelSurah(79, "An-Nazi'at", 46), ModelSurah(80, "'Abasa", 42), ModelSurah(81, "At-Takwir", 29),
            ModelSurah(82, "Al-Infitar", 19), ModelSurah(83, "Al-Mutaffifin", 36), ModelSurah(84, "Al-Insyiqaq", 25),
            ModelSurah(85, "Al-Buruj", 22), ModelSurah(86, "At-Tariq", 17), ModelSurah(87, "Al-A'la", 19),
            ModelSurah(88, "Al-Gasyiyah", 26), ModelSurah(89, "Al-Fajr", 30), ModelSurah(90, "Al-Balad", 20),
            ModelSurah(91, "Asy-Syams", 15), ModelSurah(92, "Al-Lail", 21), ModelSurah(93, "Ad-Duha", 11),
            ModelSurah(94, "Asy-Syarh", 8), ModelSurah(95, "At-Tin", 8), ModelSurah(96, "Al-'Alaq", 19),
            ModelSurah(97, "Al-Qadr", 5), ModelSurah(98, "Al-Bayyinah", 8), ModelSurah(99, "Az-Zalzalah", 8),
            ModelSurah(100, "Al-'Adiyat", 11), ModelSurah(101, "Al-Qari'ah", 11), ModelSurah(102, "At-Takasur", 8),
            ModelSurah(103, "Al-'Asr", 3), ModelSurah(104, "Al-Humazah", 9), ModelSurah(105, "Al-Fil", 5),
            ModelSurah(106, "Quraisy", 4), ModelSurah(107, "Al-Ma'un", 7), ModelSurah(108, "Al-Kausar", 3),
            ModelSurah(109, "Al-Kafirun", 6), ModelSurah(110, "An-Nasr", 3), ModelSurah(111, "Al-Lahab", 5),
            ModelSurah(112, "Al-Ikhlas", 4), ModelSurah(113, "Al-Falaq", 5), ModelSurah(114, "An-Nas", 6)
        )
    }
}