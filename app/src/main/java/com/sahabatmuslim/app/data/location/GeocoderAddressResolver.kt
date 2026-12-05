package com.sahabatmuslim.app.data.location

import android.content.Context
import android.location.Address
import android.location.Geocoder
import android.os.Build
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.coroutines.resume

class GeocoderAddressResolver(private val context: Context) {

    suspend fun resolve(latitude: Double, longitude: Double): ResolvedAddress = withContext(Dispatchers.IO) {
        if (!Geocoder.isPresent()) {
            return@withContext fallbackAddress(latitude, longitude)
        }

        val geocoder = Geocoder(context, Locale("id", "ID"))
        val addresses = runCatching {
            fetchAddresses(geocoder, latitude, longitude)
        }.getOrDefault(emptyList())

        val first = addresses.firstOrNull() ?: return@withContext fallbackAddress(latitude, longitude)
        val city = first.subAdminArea
            ?: first.locality
            ?: first.adminArea
            ?: formatCoordinates(latitude, longitude)
        val country = first.countryName ?: "Indonesia"

        ResolvedAddress(
            cityName = city,
            countryName = country
        )
    }

    private suspend fun fetchAddresses(
        geocoder: Geocoder,
        latitude: Double,
        longitude: Double
    ): List<Address> {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return suspendCancellableCoroutine { continuation ->
                geocoder.getFromLocation(latitude, longitude, 1) { result ->
                    if (continuation.isActive) {
                        continuation.resume(result)
                    }
                }
            }
        }
        @Suppress("DEPRECATION")
        return geocoder.getFromLocation(latitude, longitude, 1).orEmpty()
    }

    private fun fallbackAddress(latitude: Double, longitude: Double): ResolvedAddress {
        return ResolvedAddress(
            cityName = formatCoordinates(latitude, longitude),
            countryName = ""
        )
    }

    private fun formatCoordinates(latitude: Double, longitude: Double): String {
        return String.format(Locale.US, "%.4f, %.4f", latitude, longitude)
    }
}

data class ResolvedAddress(
    val cityName: String,
    val countryName: String
)
