package com.sahabatmuslim.app.data.repository

import com.sahabatmuslim.app.data.prayer.KemenagPrayerTimeCalculator
import com.sahabatmuslim.app.domain.model.DailyPrayerSchedule
import com.sahabatmuslim.app.domain.model.PrayerTime
import com.sahabatmuslim.app.domain.model.PrayerType
import com.sahabatmuslim.app.domain.model.UserLocation
import com.sahabatmuslim.app.domain.repository.PrayerScheduleRepository
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class PrayerScheduleRepositoryImpl(
    private val calculator: KemenagPrayerTimeCalculator
) : PrayerScheduleRepository {

    private val timeFormatter = SimpleDateFormat("HH:mm", Locale("id", "ID"))
    private val dateFormatter = SimpleDateFormat("EEEE, dd MMMM yyyy", Locale("id", "ID"))

    override fun getDailySchedule(
        location: UserLocation,
        timestampMillis: Long
    ): DailyPrayerSchedule {
        val calendar = Calendar.getInstance().apply {
            timeInMillis = timestampMillis
        }

        val calculatedTimes = calculator.calculate(
            latitude = location.latitude,
            longitude = location.longitude,
            calendar = calendar
        )

        val prayers = PrayerType.entries.mapNotNull { type ->
            val millis = calculatedTimes[type] ?: return@mapNotNull null
            PrayerTime(
                type = type,
                timeInMillis = millis,
                formattedTime = timeFormatter.format(Date(millis))
            )
        }

        val nextPrayer = prayers.firstOrNull { prayer ->
            prayer.type != PrayerType.SUNRISE && prayer.timeInMillis > timestampMillis
        }

        val locationDisplay = if (location.countryName.isNotBlank()) {
            "${location.cityName}, ${location.countryName}"
        } else {
            location.cityName
        }

        return DailyPrayerSchedule(
            dateFormatted = dateFormatter.format(Date(timestampMillis)),
            locationName = locationDisplay,
            prayers = prayers,
            nextPrayer = nextPrayer
        )
    }
}
