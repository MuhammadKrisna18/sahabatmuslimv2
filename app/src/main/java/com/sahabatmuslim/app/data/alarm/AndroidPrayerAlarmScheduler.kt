package com.sahabatmuslim.app.data.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.sahabatmuslim.app.domain.model.PrayerType
import com.sahabatmuslim.app.domain.scheduler.PrayerAlarmScheduler

class AndroidPrayerAlarmScheduler(
    private val context: Context
) : PrayerAlarmScheduler {

    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    override fun schedule(prayerType: PrayerType, triggerAtMillis: Long) {
        val pendingIntent = createPendingIntent(prayerType)
        val canScheduleExact = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }

        if (canScheduleExact) {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent
            )
        } else {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent
            )
        }
    }

    override fun cancel(prayerType: PrayerType) {
        alarmManager.cancel(createPendingIntent(prayerType))
    }

    private fun createPendingIntent(prayerType: PrayerType): PendingIntent {
        val intent = Intent(context, AdhanAlarmReceiver::class.java).apply {
            putExtra(AdhanAlarmReceiver.EXTRA_PRAYER_TYPE, prayerType.name)
        }
        return PendingIntent.getBroadcast(
            context,
            prayerType.ordinal + 1000,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
