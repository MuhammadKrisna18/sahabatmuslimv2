package com.sahabatmuslim.app.domain.repository

import kotlinx.coroutines.flow.Flow

interface CompassRepository {
    fun observeAzimuthDegrees(latitude: Double?, longitude: Double?): Flow<Float>
    fun hasCompassSensor(): Boolean
}
