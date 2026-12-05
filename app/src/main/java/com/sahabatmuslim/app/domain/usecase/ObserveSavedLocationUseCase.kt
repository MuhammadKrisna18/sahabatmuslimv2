package com.sahabatmuslim.app.domain.usecase

import com.sahabatmuslim.app.domain.model.UserLocation
import com.sahabatmuslim.app.domain.repository.LocationRepository
import kotlinx.coroutines.flow.Flow

class ObserveSavedLocationUseCase(
    private val locationRepository: LocationRepository
) {
    operator fun invoke(): Flow<UserLocation?> {
        return locationRepository.observeSavedLocation()
    }
}
