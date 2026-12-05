package com.sahabatmuslim.app.domain.model

data class UserLocation(
    val latitude: Double,
    val longitude: Double,
    val cityName: String,
    val countryName: String,
    val updatedAtMillis: Long
)
