package com.sahabatmuslim.app.domain.repository

import com.sahabatmuslim.app.domain.model.PrayerType
import com.sahabatmuslim.app.domain.model.UserLocation
import kotlinx.coroutines.flow.Flow

interface PrayerAlarmRepository {
    fun observeAlarmPreferences(): Flow<Map<PrayerType, Boolean>>
    suspend fun setAlarmEnabled(prayerType: PrayerType, enabled: Boolean)
    suspend fun scheduleAlarmsForLocation(location: UserLocation)
}
