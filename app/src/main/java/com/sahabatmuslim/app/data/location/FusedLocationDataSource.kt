package com.sahabatmuslim.app.data.location

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.tasks.await

class FusedLocationDataSource(context: Context) {
    private val fusedLocationClient = LocationServices.getFusedLocationProviderClient(context)

    @SuppressLint("MissingPermission")
    suspend fun getCurrentCoordinates(): Coordinates {
        val cancellationToken = CancellationTokenSource()
        val currentLocation: Location? = runCatching {
            fusedLocationClient
                .getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, cancellationToken.token)
                .await()
        }.getOrNull()

        val resolvedLocation = currentLocation ?: runCatching {
            fusedLocationClient.lastLocation.await()
        }.getOrNull()

        if (resolvedLocation == null) {
            throw IllegalStateException("Lokasi tidak dapat ditemukan. Pastikan GPS aktif.")
        }

        return Coordinates(
            latitude = resolvedLocation.latitude,
            longitude = resolvedLocation.longitude
        )
    }
}

data class Coordinates(
    val latitude: Double,
    val longitude: Double
)
