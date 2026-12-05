package com.sahabatmuslim.app.domain.usecase

import com.sahabatmuslim.app.domain.model.UserLocation
import com.sahabatmuslim.app.domain.repository.LocationRepository

class DetectCurrentLocationUseCase(
    private val locationRepository: LocationRepository
) {
    suspend operator fun invoke(): Result<UserLocation> {
        return locationRepository.detectAndSaveCurrentLocation()
    }
}
