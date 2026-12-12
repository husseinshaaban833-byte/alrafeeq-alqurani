package com.example.util

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.os.Build
import androidx.core.content.ContextCompat
import com.example.data.local.QuranCatalog
import com.example.data.model.CityLocation
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import java.util.Locale
import java.util.TimeZone
import kotlin.coroutines.resume
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext

object LocationHelper {

    fun hasLocationPermission(context: Context): Boolean =
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

    @SuppressLint("MissingPermission")
    suspend fun fetchBestCurrentLocation(context: Context): CityLocation? {
        if (!hasLocationPermission(context)) return null
        val fused = LocationServices.getFusedLocationProviderClient(context)
        val rawLocation = suspendCancellableCoroutine<android.location.Location?> { cont ->
            val tokenSource = CancellationTokenSource()
            cont.invokeOnCancellation { tokenSource.cancel() }
            fused.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, tokenSource.token)
                .addOnSuccessListener { current ->
                    if (current != null) {
                        if (cont.isActive) cont.resume(current)
                    } else {
                        fused.lastLocation
                            .addOnSuccessListener { last ->
                                if (cont.isActive) cont.resume(last)
                            }
                            .addOnFailureListener {
                                if (cont.isActive) cont.resume(null)
                            }
                    }
                }
                .addOnFailureListener {
                    fused.lastLocation
                        .addOnSuccessListener { last ->
                            if (cont.isActive) cont.resume(last)
                        }
                        .addOnFailureListener {
                            if (cont.isActive) cont.resume(null)
                        }
                }
        } ?: return null

        return resolveCityFromCoordinates(context, rawLocation.latitude, rawLocation.longitude)
    }

    suspend fun resolveCityFromCoordinates(
        context: Context,
        lat: Double,
        lon: Double
    ): CityLocation = withContext(Dispatchers.IO) {
        val tz = TimeZone.getDefault()
        val tzOffsetHours = tz.getOffset(System.currentTimeMillis()) / 3_600_000.0

        // 1. Try offline catalog match within ~45 km first for clean Arabic city/country names
        val nearestCatalog = QuranCatalog.cities.minByOrNull { city ->
            PrayerTimesCalculator.haversineDistanceKm(lat, lon, city.latitude, city.longitude)
        }
        val nearestDistanceKm = nearestCatalog?.let {
            PrayerTimesCalculator.haversineDistanceKm(lat, lon, it.latitude, it.longitude)
        } ?: Double.MAX_VALUE

        if (nearestCatalog != null && nearestDistanceKm <= 45.0) {
            return@withContext CityLocation(
                nameArabic = nearestCatalog.nameArabic,
                countryArabic = nearestCatalog.countryArabic,
                latitude = lat,
                longitude = lon,
                timeZoneOffsetHours = tzOffsetHours,
                timeZoneId = tz.id
            )
        }

        // 2. Try Android Geocoder with Arabic locale
        val geocoded = runCatching {
            val geocoder = Geocoder(context, Locale.forLanguageTag("ar"))
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                suspendCancellableCoroutine { cont ->
                    geocoder.getFromLocation(lat, lon, 1) { list ->
                        if (cont.isActive) cont.resume(list.firstOrNull())
                    }
                }
            } else {
                @Suppress("DEPRECATION")
                geocoder.getFromLocation(lat, lon, 1)?.firstOrNull()
            }
        }.getOrNull()

        val cityName = geocoded?.locality?.takeIf { it.isNotBlank() }
            ?: geocoded?.subAdminArea?.takeIf { it.isNotBlank() }
            ?: geocoded?.adminArea?.takeIf { it.isNotBlank() }
            ?: "موقعك الحالي"
        val countryName = geocoded?.countryName?.takeIf { it.isNotBlank() } ?: ""

        CityLocation(
            nameArabic = cityName,
            countryArabic = countryName,
            latitude = lat,
            longitude = lon,
            timeZoneOffsetHours = tzOffsetHours,
            timeZoneId = tz.id
        )
    }

    fun hasTraveledSignificantly(
        oldLat: Double,
        oldLon: Double,
        newLat: Double,
        newLon: Double,
        thresholdKm: Double = 5.0
    ): Boolean = PrayerTimesCalculator.haversineDistanceKm(oldLat, oldLon, newLat, newLon) >= thresholdKm
}
