package com.sahabatmuslim.app.domain.usecase

import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

class CalculateQiblaBearingUseCase {

    operator fun invoke(latitude: Double, longitude: Double): Float {
        val userLatRad = Math.toRadians(latitude)
        val userLonRad = Math.toRadians(longitude)
        val kaabaLatRad = Math.toRadians(KAABA_LATITUDE)
        val kaabaLonRad = Math.toRadians(KAABA_LONGITUDE)

        val deltaLon = kaabaLonRad - userLonRad
        val y = sin(deltaLon) * cos(kaabaLatRad)
        val x = cos(userLatRad) * sin(kaabaLatRad) -
            sin(userLatRad) * cos(kaabaLatRad) * cos(deltaLon)

        val bearingDeg = (atan2(y, x) * 180.0 / PI + 360.0) % 360.0
        return bearingDeg.toFloat()
    }

    companion object {
        private const val KAABA_LATITUDE = 21.422487
        private const val KAABA_LONGITUDE = 39.826206
    }
}
