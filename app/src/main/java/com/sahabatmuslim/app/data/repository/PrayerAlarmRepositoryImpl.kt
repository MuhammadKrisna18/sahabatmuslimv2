package com.sahabatmuslim.app.data.repository

import com.sahabatmuslim.app.data.local.LocationDao
import com.sahabatmuslim.app.data.local.PrayerAlarmDao
import com.sahabatmuslim.app.data.local.PrayerAlarmEntity
import com.sahabatmuslim.app.data.local.toDomain
import com.sahabatmuslim.app.data.prayer.KemenagPrayerTimeCalculator
import com.sahabatmuslim.app.domain.model.PrayerType
import com.sahabatmuslim.app.domain.model.UserLocation
import com.sahabatmuslim.app.domain.repository.PrayerAlarmRepository
import com.sahabatmuslim.app.domain.scheduler.PrayerAlarmScheduler
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import java.util.Calendar

class PrayerAlarmRepositoryImpl(
    private val prayerAlarmDao: PrayerAlarmDao,
    private val locationDao: LocationDao,
    private val calculator: KemenagPrayerTimeCalculator,
    private val alarmScheduler: PrayerAlarmScheduler
) : PrayerAlarmRepository {

    override fun observeAlarmPreferences(): Flow<Map<PrayerType, Boolean>> {
        return prayerAlarmDao.observeAll().map { entities ->
            val savedMap = entities.associate { it.prayerType to it.isEnabled }
            PrayerType.entries.associateWith { type ->
                savedMap[type.name] ?: defaultEnabledFor(type)
            }
        }
    }

    override suspend fun setAlarmEnabled(prayerType: PrayerType, enabled: Boolean) {
        prayerAlarmDao.upsert(
            PrayerAlarmEntity(
                prayerType = prayerType.name,
                isEnabled = enabled
            )
        )
        val savedLocation = locationDao.observeLocation().firstOrNull()?.toDomain()
        if (savedLocation != null) {
            scheduleAlarmsForLocation(savedLocation)
        } else if (!enabled) {
            alarmScheduler.cancel(prayerType)
        }
    }

    override suspend fun scheduleAlarmsForLocation(location: UserLocation) {
        val nowMillis = System.currentTimeMillis()
        val todayCalendar = Calendar.getInstance().apply { timeInMillis = nowMillis }
        val tomorrowCalendar = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            add(Calendar.DAY_OF_YEAR, 1)
        }

        val todayTimes = calculator.calculate(location.latitude, location.longitude, todayCalendar)
        val tomorrowTimes = calculator.calculate(location.latitude, location.longitude, tomorrowCalendar)

        val savedMap = prayerAlarmDao.getAllOnce().associate { it.prayerType to it.isEnabled }

        PrayerType.entries.forEach { type ->
            if (type == PrayerType.SUNRISE) {
                alarmScheduler.cancel(type)
                return@forEach
            }

            val isEnabled = savedMap[type.name] ?: defaultEnabledFor(type)
            if (!isEnabled) {
                alarmScheduler.cancel(type)
                return@forEach
            }

            val todayTrigger = todayTimes[type] ?: return@forEach
            val triggerMillis = if (todayTrigger > nowMillis) {
                todayTrigger
            } else {
                tomorrowTimes[type] ?: return@forEach
            }

            alarmScheduler.schedule(type, triggerMillis)
        }
    }

    private fun defaultEnabledFor(type: PrayerType): Boolean {
        return type != PrayerType.SUNRISE
    }
}
