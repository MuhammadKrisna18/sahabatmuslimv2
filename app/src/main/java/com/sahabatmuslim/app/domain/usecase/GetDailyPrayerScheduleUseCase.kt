package com.sahabatmuslim.app.domain.usecase

import com.sahabatmuslim.app.domain.model.DailyPrayerSchedule
import com.sahabatmuslim.app.domain.model.UserLocation
import com.sahabatmuslim.app.domain.repository.PrayerScheduleRepository

class GetDailyPrayerScheduleUseCase(
    private val prayerScheduleRepository: PrayerScheduleRepository
) {
    operator fun invoke(
        location: UserLocation,
        timestampMillis: Long = System.currentTimeMillis()
    ): DailyPrayerSchedule {
        return prayerScheduleRepository.getDailySchedule(location, timestampMillis)
    }
}
