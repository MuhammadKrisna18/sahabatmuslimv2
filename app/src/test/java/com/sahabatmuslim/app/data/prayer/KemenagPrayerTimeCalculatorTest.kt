package com.sahabatmuslim.app.data.prayer

import com.sahabatmuslim.app.domain.model.PrayerType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class KemenagPrayerTimeCalculatorTest {

    @Test
    fun calculate_jakarta_returnsOrderedPrayerTimes() {
        TimeZone.setDefault(TimeZone.getTimeZone("Asia/Jakarta"))
        val calendar = Calendar.getInstance().apply {
            set(2026, Calendar.JUNE, 15, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val calculator = KemenagPrayerTimeCalculator()
        val times = calculator.calculate(
            latitude = -6.2088,
            longitude = 106.8456,
            calendar = calendar
        )

        assertEquals(6, times.size)

        val fajr = times.getValue(PrayerType.FAJR)
        val sunrise = times.getValue(PrayerType.SUNRISE)
        val dhuhr = times.getValue(PrayerType.DHUHR)
        val asr = times.getValue(PrayerType.ASR)
        val maghrib = times.getValue(PrayerType.MAGHRIB)
        val isha = times.getValue(PrayerType.ISHA)

        assertTrue(fajr < sunrise)
        assertTrue(sunrise < dhuhr)
        assertTrue(dhuhr < asr)
        assertTrue(asr < maghrib)
        assertTrue(maghrib < isha)
    }
}
