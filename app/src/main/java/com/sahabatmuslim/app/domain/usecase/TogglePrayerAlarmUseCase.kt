package com.sahabatmuslim.app.domain.usecase

import com.sahabatmuslim.app.domain.model.PrayerType
import com.sahabatmuslim.app.domain.repository.PrayerAlarmRepository

class TogglePrayerAlarmUseCase(
    private val prayerAlarmRepository: PrayerAlarmRepository
) {
    suspend operator fun invoke(prayerType: PrayerType, enabled: Boolean) {
        prayerAlarmRepository.setAlarmEnabled(prayerType, enabled)
    }
}
