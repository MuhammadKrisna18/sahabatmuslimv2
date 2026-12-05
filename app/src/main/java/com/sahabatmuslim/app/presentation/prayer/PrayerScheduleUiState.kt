package com.sahabatmuslim.app.presentation.prayer

import com.sahabatmuslim.app.domain.model.DailyPrayerSchedule
import com.sahabatmuslim.app.domain.model.PrayerType
import com.sahabatmuslim.app.domain.model.UserLocation

data class PrayerScheduleUiState(
    val isLoadingLocation: Boolean = false,
    val location: UserLocation? = null,
    val schedule: DailyPrayerSchedule? = null,
    val alarmPreferences: Map<PrayerType, Boolean> = emptyMap(),
    val errorMessage: String? = null
)
