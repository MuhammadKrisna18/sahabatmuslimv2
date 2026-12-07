package com.sahabatmuslim.app.presentation.navigation

object AppRoute {
    const val ADZAN = "adzan"
    const val KIBLAT = "kiblat"
    const val QURAN = "quran"
    const val SURAH_DETAIL = "surah_detail/{surahNumber}"

    fun surahDetail(surahNumber: Int): String {
        return "surah_detail/$surahNumber"
    }
}
