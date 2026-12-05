package com.sahabatmuslim.app.domain.usecase

import com.sahabatmuslim.app.domain.model.PrayerType
import com.sahabatmuslim.app.domain.repository.PrayerAlarmRepository
import kotlinx.coroutines.flow.Flow

class ObserveAlarmPreferencesUseCase(
    private val prayerAlarmRepository: PrayerAlarmRepository
) {
    operator fun invoke(): Flow<Map<PrayerType, Boolean>> {
        return prayerAlarmRepository.observeAlarmPreferences()
    }
}
