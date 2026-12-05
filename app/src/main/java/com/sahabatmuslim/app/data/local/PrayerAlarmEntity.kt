package com.sahabatmuslim.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "prayer_alarm_preferences")
data class PrayerAlarmEntity(
    @PrimaryKey
    val prayerType: String,
    val isEnabled: Boolean
)
