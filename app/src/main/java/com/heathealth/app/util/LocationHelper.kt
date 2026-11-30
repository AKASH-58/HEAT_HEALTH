package com.heathealth.app.util

import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.core.content.ContextCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import com.heathealth.app.network.OpenMeteoApiService
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

data class DeviceLocationResult(
    val latitude: Double,
    val longitude: Double,
    val locationLabel: String
)

object LocationHelper {
    private const val TAG = "LocationHelper"
    private var lastDeliveredLocation: Location? = null

    private val openMeteoGeoService: OpenMeteoApiService by lazy {
        Retrofit.Builder()
            .baseUrl("https://geocoding-api.open-meteo.com/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(OpenMeteoApiService::class.java)
    }

    fun hasLocationPermission(context: Context): Boolean {
        val fine = ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        val coarse = ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        return fine || coarse
    }

    @SuppressLint("MissingPermission")
    fun fetchDeviceLocation(
        context: Context,
        onLocationRetrieved: (DeviceLocationResult) -> Unit,
        onFailed: (String) -> Unit = {}
    ) {
        if (!hasLocationPermission(context)) {
            Log.w(TAG, "Location permission not granted.")
            onFailed("Location permission not granted.")
            return
        }

        val systemLocation = getBestSystemLastKnownLocation(context)

        try {
            val fusedClient = LocationServices.getFusedLocationProviderClient(context)

            fusedClient.lastLocation.addOnSuccessListener { lastLoc: Location? ->
                val bestLoc = pickFreshestLocation(lastLoc, systemLocation)
                if (bestLoc != null) {
                    Log.d(TAG, "Using last known location: lat=${bestLoc.latitude}, lng=${bestLoc.longitude}")
                    deliverLocationResult(context, bestLoc, onLocationRetrieved)
                }

                val cancelSource = CancellationTokenSource()
                fusedClient.getCurrentLocation(
                    Priority.PRIORITY_HIGH_ACCURACY,
                    cancelSource.token
                ).addOnSuccessListener { freshLoc: Location? ->
                    if (freshLoc != null) {
                        Log.d(TAG, "Fresh PRIORITY_HIGH_ACCURACY location retrieved: lat=${freshLoc.latitude}, lng=${freshLoc.longitude}")
                        deliverLocationResult(context, freshLoc, onLocationRetrieved)
                    } else if (bestLoc == null) {
                        fetchBalancedOrSystemLocation(context, fusedClient, onLocationRetrieved, onFailed)
                    }
                }.addOnFailureListener { e ->
                    Log.w(TAG, "getCurrentLocation PRIORITY_HIGH_ACCURACY failed: ${e.message}")
                    if (bestLoc == null) {
                        fetchBalancedOrSystemLocation(context, fusedClient, onLocationRetrieved, onFailed)
                    }
                }
            }.addOnFailureListener { e ->
                Log.w(TAG, "fusedClient.lastLocation failed: ${e.message}")
                if (systemLocation != null) {
                    deliverLocationResult(context, systemLocation, onLocationRetrieved)
                }
                fetchBalancedOrSystemLocation(context, fusedClient, onLocationRetrieved, onFailed)
            }
        } catch (e: Throwable) {
            Log.e(TAG, "Error initializing FusedLocationProviderClient: ${e.message}", e)
            if (systemLocation != null) {
                deliverLocationResult(context, systemLocation, onLocationRetrieved)
            } else {
                fetchLocationViaSystemManager(context, onLocationRetrieved, onFailed)
            }
        }
    }

    private fun deliverLocationResult(
        context: Context,
        location: Location,
        onLocationRetrieved: (DeviceLocationResult) -> Unit
    ) {
        lastDeliveredLocation = location
        CoroutineScope(Dispatchers.IO).launch {
            val result = buildLocationResult(context, location.latitude, location.longitude)
            withContext(Dispatchers.Main) {
                onLocationRetrieved(result)
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun fetchBalancedOrSystemLocation(
        context: Context,
        fusedClient: FusedLocationProviderClient,
        onLocationRetrieved: (DeviceLocationResult) -> Unit,
        onFailed: (String) -> Unit
    ) {
        val cancelSource = CancellationTokenSource()
        fusedClient.getCurrentLocation(
            Priority.PRIORITY_BALANCED_POWER_ACCURACY,
            cancelSource.token
        ).addOnSuccessListener { loc: Location? ->
            if (loc != null) {
                Log.d(TAG, "PRIORITY_BALANCED_POWER_ACCURACY location: lat=${loc.latitude}, lng=${loc.longitude}")
                deliverLocationResult(context, loc, onLocationRetrieved)
            } else {
                fetchLocationViaSystemManager(context, onLocationRetrieved, onFailed)
            }
        }.addOnFailureListener {
            fetchLocationViaSystemManager(context, onLocationRetrieved, onFailed)
        }
    }

    @SuppressLint("MissingPermission")
    private fun getBestSystemLastKnownLocation(context: Context): Location? {
        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return null
        var best: Location? = null
        try {
            val providers = locationManager.getProviders(true)
            for (provider in providers) {
                val loc = locationManager.getLastKnownLocation(provider) ?: continue
                if (best == null || loc.time > best.time) {
                    best = loc
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "Error querying system last known location: ${e.message}")
        }
        return best
    }

    private fun pickFreshestLocation(loc1: Location?, loc2: Location?): Location? {
        if (loc1 == null) return loc2
        if (loc2 == null) return loc1
        return if (loc1.time >= loc2.time) loc1 else loc2
    }

    @SuppressLint("MissingPermission")
    private fun fetchLocationViaSystemManager(
        context: Context,
        onLocationRetrieved: (DeviceLocationResult) -> Unit,
        onFailed: (String) -> Unit
    ) {
        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
        if (locationManager == null) {
            onFailed("Location service unavailable.")
            return
        }

        val bestLocation = getBestSystemLastKnownLocation(context)
        if (bestLocation != null) {
            Log.d(TAG, "SystemManager last known location: lat=${bestLocation.latitude}, lng=${bestLocation.longitude}")
            deliverLocationResult(context, bestLocation, onLocationRetrieved)
            return
        }

        try {
            val provider = when {
                locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER) -> LocationManager.NETWORK_PROVIDER
                locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) -> LocationManager.GPS_PROVIDER
                else -> null
            }

            if (provider != null) {
                var received = false
                val handler = Handler(Looper.getMainLooper())

                val listener = object : LocationListener {
                    override fun onLocationChanged(location: Location) {
                        if (received) return
                        received = true
                        try {
                            locationManager.removeUpdates(this)
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                        Log.d(TAG, "LocationListener updated: lat=${location.latitude}, lng=${location.longitude}")
                        deliverLocationResult(context, location, onLocationRetrieved)
                    }

                    @Deprecated("Deprecated in API 29")
                    override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
                    override fun onProviderEnabled(provider: String) {}
                    override fun onProviderDisabled(provider: String) {}
                }

                handler.postDelayed({
                    if (!received) {
                        received = true
                        try {
                            locationManager.removeUpdates(listener)
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                        Log.w(TAG, "Single location update request timed out after 8s.")
                        onFailed("Location update request timed out.")
                    }
                }, 8000L)

                locationManager.requestSingleUpdate(provider, listener, Looper.getMainLooper())
            } else {
                onFailed("Location providers disabled.")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed requesting location update: ${e.message}")
            onFailed(e.localizedMessage ?: "Unable to fetch location.")
        }
    }

    suspend fun buildLocationResult(context: Context, lat: Double, lng: Double): DeviceLocationResult = withContext(Dispatchers.IO) {
        var label: String? = null

        // 1. Primary: Android System Geocoder
        try {
            val geocoder = Geocoder(context, Locale.getDefault())
            @Suppress("DEPRECATION")
            val addresses = geocoder.getFromLocation(lat, lng, 1)
            if (!addresses.isNullOrEmpty()) {
                val addr = addresses[0]
                val subLocality = addr.subLocality
                val locality = addr.locality ?: addr.subAdminArea ?: addr.adminArea
                val country = addr.countryName

                label = when {
                    !subLocality.isNullOrEmpty() && !locality.isNullOrEmpty() -> "$subLocality, $locality"
                    !locality.isNullOrEmpty() && !country.isNullOrEmpty() -> "$locality, $country"
                    !locality.isNullOrEmpty() -> locality
                    !addr.adminArea.isNullOrEmpty() -> "${addr.adminArea}, ${country ?: ""}".trimEnd(',', ' ')
                    else -> null
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "Android Geocoder lookup error for ($lat, $lng): ${e.message}")
        }

        // 2. Backup: Open-Meteo Reverse Geocoding API if Android Geocoder returned null
        if (label.isNullOrBlank()) {
            try {
                val geoResponse = openMeteoGeoService.reverseGeocode(lat, lng, 1)
                val firstResult = geoResponse.results?.firstOrNull()
                if (firstResult != null) {
                    val name = firstResult.name
                    val admin1 = firstResult.admin1
                    val country = firstResult.country
                    label = when {
                        !name.isNullOrBlank() && !admin1.isNullOrBlank() -> "$name, $admin1"
                        !name.isNullOrBlank() && !country.isNullOrBlank() -> "$name, $country"
                        !name.isNullOrBlank() -> name
                        else -> null
                    }
                }
            } catch (e: Exception) {
                Log.w(TAG, "Open-Meteo Reverse Geocode error for ($lat, $lng): ${e.message}")
            }
        }

        val finalLabel = label ?: "Device Location (${String.format(Locale.US, "%.2f", lat)}, ${String.format(Locale.US, "%.2f", lng)})"
        Log.d(TAG, "Built DeviceLocationResult: lat=$lat, lng=$lng, label='$finalLabel'")
        DeviceLocationResult(lat, lng, finalLabel)
    }
}
