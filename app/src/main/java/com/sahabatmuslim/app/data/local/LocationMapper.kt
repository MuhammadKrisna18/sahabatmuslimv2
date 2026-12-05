package com.sahabatmuslim.app.data.local

import com.sahabatmuslim.app.domain.model.UserLocation

fun LocationEntity.toDomain(): UserLocation {
    return UserLocation(
        latitude = latitude,
        longitude = longitude,
        cityName = cityName,
        countryName = countryName,
        updatedAtMillis = updatedAtMillis
    )
}

fun UserLocation.toEntity(): LocationEntity {
    return LocationEntity(
        id = 1,
        latitude = latitude,
        longitude = longitude,
        cityName = cityName,
        countryName = countryName,
        updatedAtMillis = updatedAtMillis
    )
}
