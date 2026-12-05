package com.sahabatmuslim.app.domain.repository

import com.sahabatmuslim.app.domain.model.DailyPrayerSchedule
import com.sahabatmuslim.app.domain.model.UserLocation

interface PrayerScheduleRepository {
    fun getDailySchedule(
        location: UserLocation,
        timestampMillis: Long
    ): DailyPrayerSchedule
}
