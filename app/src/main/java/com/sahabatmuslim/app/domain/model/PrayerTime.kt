package com.sahabatmuslim.app.domain.model

data class PrayerTime(
    val type: PrayerType,
    val timeInMillis: Long,
    val formattedTime: String
)
