package com.sahabatmuslim.app.domain.model

data class Surah(
    val number: Int,
    val name: String,
    val arabicName: String,
    val translationName: String,
    val revelationType: String,
    val ayahCount: Int
)
