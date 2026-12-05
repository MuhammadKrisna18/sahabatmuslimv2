package com.sahabatmuslim.app.domain.model

data class DailyPrayerSchedule(
    val dateFormatted: String,
    val locationName: String,
    val prayers: List<PrayerTime>,
    val nextPrayer: PrayerTime?
)
