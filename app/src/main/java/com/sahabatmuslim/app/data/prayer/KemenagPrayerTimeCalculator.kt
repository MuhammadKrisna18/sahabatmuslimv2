package com.sahabatmuslim.app.data.prayer

import com.sahabatmuslim.app.domain.model.PrayerType
import java.util.Calendar
import java.util.TimeZone
import kotlin.math.PI
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

class KemenagPrayerTimeCalculator {

    fun calculate(
        latitude: Double,
        longitude: Double,
        calendar: Calendar
    ): Map<PrayerType, Long> {
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH) + 1
        val day = calendar.get(Calendar.DAY_OF_MONTH)
        val timezoneOffsetHours = TimeZone.getDefault().getOffset(calendar.timeInMillis) / 3_600_000.0

        val julianDay = toJulianDay(year, month, day) - longitude / 360.0
        val sun = computeSolarPosition(julianDay)

        val dhuhrHour = fixHour(12.0 + timezoneOffsetHours - longitude / 15.0 - sun.equationOfTime)
        val fajrHour = dhuhrHour - sunAngleTime(latitude, sun.declination, FAJR_ANGLE)
        val sunriseHour = dhuhrHour - sunAngleTime(latitude, sun.declination, SUNRISE_ANGLE)
        val asrHour = dhuhrHour + asrTimeOffset(latitude, sun.declination)
        val maghribHour = dhuhrHour + sunAngleTime(latitude, sun.declination, SUNRISE_ANGLE)
        val ishaHour = dhuhrHour + sunAngleTime(latitude, sun.declination, ISHA_ANGLE)

        return mapOf(
            PrayerType.FAJR to toEpochMillis(calendar, fajrHour + IHTIYAT_MINUTES / 60.0),
            PrayerType.SUNRISE to toEpochMillis(calendar, sunriseHour),
            PrayerType.DHUHR to toEpochMillis(calendar, dhuhrHour + IHTIYAT_MINUTES / 60.0),
            PrayerType.ASR to toEpochMillis(calendar, asrHour + IHTIYAT_MINUTES / 60.0),
            PrayerType.MAGHRIB to toEpochMillis(calendar, maghribHour + IHTIYAT_MINUTES / 60.0),
            PrayerType.ISHA to toEpochMillis(calendar, ishaHour + IHTIYAT_MINUTES / 60.0)
        )
    }

    private fun toJulianDay(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2.0 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun computeSolarPosition(julianDay: Double): SolarPosition {
        val d = julianDay - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sinDeg(g) + 0.020 * sinDeg(2.0 * g))
        val e = 23.439 - 0.00000036 * d

        val ra = radToDeg(atan2(cosDeg(e) * sinDeg(l), cosDeg(l))) / 15.0
        val eqt = q / 15.0 - fixHour(ra)
        val decl = radToDeg(asin(sinDeg(e) * sinDeg(l)))

        return SolarPosition(declination = decl, equationOfTime = eqt)
    }

    private fun sunAngleTime(latitude: Double, declination: Double, angle: Double): Double {
        val numerator = -sinDeg(angle) - sinDeg(latitude) * sinDeg(declination)
        val denominator = cosDeg(latitude) * cosDeg(declination)
        val cosHa = (numerator / denominator).coerceIn(-1.0, 1.0)
        return radToDeg(acos(cosHa)) / 15.0
    }

    private fun asrTimeOffset(latitude: Double, declination: Double): Double {
        val shadowAngle = radToDeg(atan(1.0 / (1.0 + tanDeg(kotlin.math.abs(latitude - declination)))))
        return sunAngleTime(latitude, declination, -shadowAngle)
    }

    private fun toEpochMillis(baseCalendar: Calendar, hourOfDay: Double): Long {
        val normalized = fixHour(hourOfDay)
        val hours = floor(normalized).toInt()
        val minutesFloat = (normalized - hours) * 60.0
        val minutes = floor(minutesFloat).toInt()
        val seconds = ((minutesFloat - minutes) * 60.0).toInt()

        val result = baseCalendar.clone() as Calendar
        result.set(Calendar.HOUR_OF_DAY, hours)
        result.set(Calendar.MINUTE, minutes)
        result.set(Calendar.SECOND, seconds)
        result.set(Calendar.MILLISECOND, 0)
        return result.timeInMillis
    }

    private fun fixAngle(angle: Double): Double {
        var result = angle % 360.0
        if (result < 0) result += 360.0
        return result
    }

    private fun fixHour(hour: Double): Double {
        var result = hour % 24.0
        if (result < 0) result += 24.0
        return result
    }

    private fun degToRad(deg: Double): Double = deg * PI / 180.0
    private fun radToDeg(rad: Double): Double = rad * 180.0 / PI
    private fun sinDeg(deg: Double): Double = sin(degToRad(deg))
    private fun cosDeg(deg: Double): Double = cos(degToRad(deg))
    private fun tanDeg(deg: Double): Double = tan(degToRad(deg))

    private data class SolarPosition(
        val declination: Double,
        val equationOfTime: Double
    )

    companion object {
        private const val FAJR_ANGLE = 20.0
        private const val SUNRISE_ANGLE = 0.833
        private const val ISHA_ANGLE = 18.0
        private const val IHTIYAT_MINUTES = 2.0
    }
}
