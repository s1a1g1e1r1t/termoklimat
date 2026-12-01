package com.example.data.sensors

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.os.Build
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.coroutines.resume

data class ResolvedCoordinates(
    val latitude: Double,
    val longitude: Double,
    val cityName: String
)

class LocationPermissionException : Exception()
class CoordinatesUnavailableException : Exception()

class DeviceLocationProvider(private val context: Context) {

    fun hasCoarseLocationPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    @SuppressLint("MissingPermission")
    suspend fun getCurrentLocation(locale: Locale = Locale.getDefault()): Result<ResolvedCoordinates> = runCatching {
        if (!hasCoarseLocationPermission()) {
            throw LocationPermissionException()
        }

        val location = getFusedLocation() ?: getLastKnownPlatformLocation()
            ?: throw CoordinatesUnavailableException()

        val cityName = resolveCityName(location.latitude, location.longitude, locale)
            ?: String.format(Locale.US, "%.2f°, %.2f°", location.latitude, location.longitude)

        ResolvedCoordinates(
            latitude = location.latitude,
            longitude = location.longitude,
            cityName = cityName
        )
    }

    @SuppressLint("MissingPermission")
    private suspend fun getFusedLocation(): Location? = suspendCancellableCoroutine { cont ->
        runCatching {
            val fusedClient = LocationServices.getFusedLocationProviderClient(context)
            val cts = CancellationTokenSource()
            cont.invokeOnCancellation { cts.cancel() }

            fusedClient.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, cts.token)
                .addOnSuccessListener { current ->
                    if (current != null) {
                        if (cont.isActive) cont.resume(current)
                    } else {
                        fusedClient.lastLocation
                            .addOnSuccessListener { last -> if (cont.isActive) cont.resume(last) }
                            .addOnFailureListener { if (cont.isActive) cont.resume(null) }
                    }
                }
                .addOnFailureListener {
                    if (cont.isActive) cont.resume(null)
                }
        }.onFailure {
            if (cont.isActive) cont.resume(null)
        }
    }

    @SuppressLint("MissingPermission")
    private fun getLastKnownPlatformLocation(): Location? {
        val manager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            ?: return null
        val providers = listOf(
            LocationManager.NETWORK_PROVIDER,
            LocationManager.PASSIVE_PROVIDER,
            LocationManager.GPS_PROVIDER
        )
        return providers.mapNotNull { provider ->
            runCatching { manager.getLastKnownLocation(provider) }.getOrNull()
        }.maxByOrNull { it.time }
    }

    private suspend fun resolveCityName(lat: Double, lon: Double, locale: Locale): String? = withContext(Dispatchers.IO) {
        if (!Geocoder.isPresent()) return@withContext null
        val geocoder = Geocoder(context, locale)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            suspendCancellableCoroutine { cont ->
                runCatching {
                    geocoder.getFromLocation(lat, lon, 1) { addresses ->
                        if (cont.isActive) cont.resume(extractCity(addresses.firstOrNull()))
                    }
                }.onFailure {
                    if (cont.isActive) cont.resume(null)
                }
            }
        } else {
            @Suppress("DEPRECATION")
            runCatching {
                extractCity(geocoder.getFromLocation(lat, lon, 1)?.firstOrNull())
            }.getOrNull()
        }
    }

    private fun extractCity(address: Address?): String? {
        if (address == null) return null
        return address.locality
            ?: address.subAdminArea
            ?: address.adminArea
            ?: address.countryName
    }
}
