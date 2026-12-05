package com.sahabatmuslim.app.data.local

import com.sahabatmuslim.app.domain.model.Ayah
import com.sahabatmuslim.app.domain.model.Surah

fun SurahEntity.toDomain(): Surah {
    return Surah(
        number = number,
        name = name,
        arabicName = arabicName,
        translationName = translationName,
        revelationType = revelationType,
        ayahCount = ayahCount
    )
}

fun AyahEntity.toDomain(): Ayah {
    return Ayah(
        id = id,
        surahNumber = surahNumber,
        ayahNumber = ayahNumber,
        arabicText = arabicText,
        indonesianTranslation = indonesianTranslation,
        isBookmarked = isBookmarked
    )
}
