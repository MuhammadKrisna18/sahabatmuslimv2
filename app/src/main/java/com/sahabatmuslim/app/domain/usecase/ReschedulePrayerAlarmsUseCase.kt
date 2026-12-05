package com.sahabatmuslim.app.domain.usecase

import com.sahabatmuslim.app.domain.model.UserLocation
import com.sahabatmuslim.app.domain.repository.PrayerAlarmRepository

class ReschedulePrayerAlarmsUseCase(
    private val prayerAlarmRepository: PrayerAlarmRepository
) {
    suspend operator fun invoke(location: UserLocation) {
        prayerAlarmRepository.scheduleAlarmsForLocation(location)
    }
}
