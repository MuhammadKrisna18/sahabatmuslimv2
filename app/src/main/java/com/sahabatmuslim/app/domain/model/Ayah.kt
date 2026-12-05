package com.sahabatmuslim.app.domain.model

data class Ayah(
    val id: Long,
    val surahNumber: Int,
    val ayahNumber: Int,
    val arabicText: String,
    val indonesianTranslation: String,
    val isBookmarked: Boolean
)
