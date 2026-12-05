package com.sahabatmuslim.app.data.repository

import com.sahabatmuslim.app.data.local.LocationDao
import com.sahabatmuslim.app.data.local.toDomain
import com.sahabatmuslim.app.data.local.toEntity
import com.sahabatmuslim.app.data.location.FusedLocationDataSource
import com.sahabatmuslim.app.data.location.GeocoderAddressResolver
import com.sahabatmuslim.app.domain.model.UserLocation
import com.sahabatmuslim.app.domain.repository.LocationRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class LocationRepositoryImpl(
    private val locationDao: LocationDao,
    private val fusedLocationDataSource: FusedLocationDataSource,
    private val geocoderAddressResolver: GeocoderAddressResolver
) : LocationRepository {

    override fun observeSavedLocation(): Flow<UserLocation?> {
        return locationDao.observeLocation().map { entity ->
            entity?.toDomain()
        }
    }

    override suspend fun detectAndSaveCurrentLocation(): Result<UserLocation> {
        return runCatching {
            val coordinates = fusedLocationDataSource.getCurrentCoordinates()
            val address = geocoderAddressResolver.resolve(
                latitude = coordinates.latitude,
                longitude = coordinates.longitude
            )
            val userLocation = UserLocation(
                latitude = coordinates.latitude,
                longitude = coordinates.longitude,
                cityName = address.cityName,
                countryName = address.countryName,
                updatedAtMillis = System.currentTimeMillis()
            )
            locationDao.upsertLocation(userLocation.toEntity())
            userLocation
        }
    }
}
