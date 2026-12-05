package com.sahabatmuslim.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_location")
data class LocationEntity(
    @PrimaryKey
    val id: Int = 1,
    val latitude: Double,
    val longitude: Double,
    val cityName: String,
    val countryName: String,
    val updatedAtMillis: Long
)
