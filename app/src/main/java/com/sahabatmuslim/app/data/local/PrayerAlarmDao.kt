package com.sahabatmuslim.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PrayerAlarmDao {
    @Query("SELECT * FROM prayer_alarm_preferences")
    fun observeAll(): Flow<List<PrayerAlarmEntity>>

    @Query("SELECT * FROM prayer_alarm_preferences")
    suspend fun getAllOnce(): List<PrayerAlarmEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: PrayerAlarmEntity)
}
