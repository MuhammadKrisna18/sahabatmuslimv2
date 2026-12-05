package com.sahabatmuslim.app.domain.scheduler

import com.sahabatmuslim.app.domain.model.PrayerType

interface PrayerAlarmScheduler {
    fun schedule(prayerType: PrayerType, triggerAtMillis: Long)
    fun cancel(prayerType: PrayerType)
}
