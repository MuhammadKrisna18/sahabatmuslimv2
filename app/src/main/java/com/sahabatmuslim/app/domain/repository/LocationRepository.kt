package com.sahabatmuslim.app.domain.repository

import com.sahabatmuslim.app.domain.model.UserLocation
import kotlinx.coroutines.flow.Flow

interface LocationRepository {
    fun observeSavedLocation(): Flow<UserLocation?>
    suspend fun detectAndSaveCurrentLocation(): Result<UserLocation>
}
