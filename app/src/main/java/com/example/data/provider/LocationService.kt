package com.example.data.provider

import android.annotation.SuppressLint
import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import android.os.Looper
import androidx.core.location.LocationManagerCompat
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

data class GpsReading(
    val latitude: Double,
    val longitude: Double,
    val accuracyMeters: Float,
    val speedMps: Float,
    val bearing: Float,
    val isLiveGps: Boolean,
    val providerName: String,
    val timestampMillis: Long,
    val isLocationEnabled: Boolean = true,
    val isPrecise: Boolean = false,
)

class LocationService(context: Context) {
    private val appContext = context.applicationContext
    private val fusedClient = LocationServices.getFusedLocationProviderClient(appContext)
    private val locationManager = appContext.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    private val sensorManager = appContext.getSystemService(Context.SENSOR_SERVICE) as SensorManager

    fun isLocationEnabled(): Boolean = runCatching {
        LocationManagerCompat.isLocationEnabled(locationManager)
    }.getOrDefault(false)

    @SuppressLint("MissingPermission")
    fun requestSingleFreshFix(
        highAccuracy: Boolean = true,
        hasPrecisePermission: Boolean = true,
        onResult: (GpsReading?) -> Unit,
    ) {
        if (!isLocationEnabled()) {
            onResult(null)
            return
        }
        val priority = if (highAccuracy && hasPrecisePermission) {
            Priority.PRIORITY_HIGH_ACCURACY
        } else {
            Priority.PRIORITY_BALANCED_POWER_ACCURACY
        }
        runCatching {
            fusedClient.getCurrentLocation(priority, null)
                .addOnSuccessListener { loc ->
                    if (loc != null) {
                        onResult(
                            GpsReading(
                                latitude = loc.latitude,
                                longitude = loc.longitude,
                                accuracyMeters = loc.accuracy,
                                speedMps = loc.speed,
                                bearing = loc.bearing,
                                isLiveGps = true,
                                providerName = if (hasPrecisePermission) "Fused GPS (Live)" else "Approximate Location",
                                timestampMillis = loc.time,
                                isLocationEnabled = true,
                                isPrecise = hasPrecisePermission && loc.accuracy <= 60f,
                            )
                        )
                    } else {
                        val fallback = runCatching {
                            locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER)
                                ?: locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
                        }.getOrNull()
                        onResult(
                            fallback?.let {
                                GpsReading(
                                    latitude = it.latitude,
                                    longitude = it.longitude,
                                    accuracyMeters = it.accuracy,
                                    speedMps = it.speed,
                                    bearing = it.bearing,
                                    isLiveGps = true,
                                    providerName = "Last Known Device Location",
                                    timestampMillis = it.time,
                                    isLocationEnabled = true,
                                    isPrecise = hasPrecisePermission && it.accuracy <= 60f,
                                )
                            }
                        )
                    }
                }
                .addOnFailureListener {
                    onResult(null)
                }
        }.onFailure {
            onResult(null)
        }
    }

    @SuppressLint("MissingPermission")
    fun observeGpsLocation(
        highAccuracy: Boolean = true,
        hasPrecisePermission: Boolean = true,
    ): Flow<GpsReading> = callbackFlow {
        val locationEnabled = isLocationEnabled()
        if (!locationEnabled) {
            trySend(
                GpsReading(
                    latitude = 33.6844,
                    longitude = 73.0479,
                    accuracyMeters = 0f,
                    speedMps = 0f,
                    bearing = 0f,
                    isLiveGps = false,
                    providerName = "Device GPS Disabled — Turn on Location",
                    timestampMillis = System.currentTimeMillis(),
                    isLocationEnabled = false,
                    isPrecise = false,
                )
            )
        } else {
            trySend(
                GpsReading(
                    latitude = 33.6844,
                    longitude = 73.0479,
                    accuracyMeters = 0f,
                    speedMps = 0f,
                    bearing = 0f,
                    isLiveGps = false,
                    providerName = "Acquiring Live GPS Fix…",
                    timestampMillis = System.currentTimeMillis(),
                    isLocationEnabled = true,
                    isPrecise = hasPrecisePermission,
                )
            )
        }

        var latestTimestampMs = 0L

        fun emitLocation(loc: Location, source: String) {
            if (loc.latitude.isNaN() || loc.longitude.isNaN()) return
            if (loc.time < latestTimestampMs && latestTimestampMs != 0L) return
            latestTimestampMs = loc.time
            trySend(
                GpsReading(
                    latitude = loc.latitude,
                    longitude = loc.longitude,
                    accuracyMeters = loc.accuracy,
                    speedMps = loc.speed,
                    bearing = loc.bearing,
                    isLiveGps = true,
                    providerName = source,
                    timestampMillis = loc.time,
                    isLocationEnabled = true,
                    isPrecise = hasPrecisePermission && loc.accuracy <= 60f,
                )
            )
        }

        // Check Fused lastLocation + GPS/Network lastKnownLocation for immediate fix
        runCatching {
            fusedClient.lastLocation.addOnSuccessListener { loc ->
                if (loc != null) emitLocation(loc, if (hasPrecisePermission) "Fused GPS" else "Approximate Location")
            }
        }
        runCatching {
            val cached = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER)
                ?: locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
            cached?.let { emitLocation(it, "Device Location (Cached)") }
        }

        val effectiveHighAccuracy = highAccuracy && hasPrecisePermission
        val intervalMs = if (effectiveHighAccuracy) 2500L else 8000L
        val minDistM = if (effectiveHighAccuracy) 3f else 15f
        val priority = if (effectiveHighAccuracy) {
            Priority.PRIORITY_HIGH_ACCURACY
        } else {
            Priority.PRIORITY_BALANCED_POWER_ACCURACY
        }

        // Trigger an immediate active fix
        runCatching {
            fusedClient.getCurrentLocation(priority, null).addOnSuccessListener { loc ->
                if (loc != null) emitLocation(loc, if (hasPrecisePermission) "Fused GPS (Live)" else "Approximate Network GPS")
            }
        }

        val fusedCallback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                result.lastLocation?.let {
                    emitLocation(it, if (hasPrecisePermission) "Fused GPS (Live)" else "Approximate Network GPS")
                }
            }
        }

        val gpsListener = object : LocationListener {
            override fun onLocationChanged(location: Location) {
                emitLocation(location, "Hardware GPS (Offline Capable)")
            }

            override fun onProviderEnabled(provider: String) {
                requestSingleFreshFix(highAccuracy, hasPrecisePermission) { fresh ->
                    if (fresh != null) trySend(fresh)
                }
            }

            override fun onProviderDisabled(provider: String) {
                if (!isLocationEnabled()) {
                    trySend(
                        GpsReading(
                            latitude = 33.6844,
                            longitude = 73.0479,
                            accuracyMeters = 0f,
                            speedMps = 0f,
                            bearing = 0f,
                            isLiveGps = false,
                            providerName = "Device GPS Disabled — Turn on Location",
                            timestampMillis = System.currentTimeMillis(),
                            isLocationEnabled = false,
                            isPrecise = false,
                        )
                    )
                }
            }

            @Deprecated("Deprecated in Android API")
            override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
        }

        runCatching {
            val request = LocationRequest.Builder(priority, intervalMs)
                .setMinUpdateDistanceMeters(minDistM)
                .setMinUpdateIntervalMillis(1500L)
                .build()
            fusedClient.requestLocationUpdates(request, fusedCallback, Looper.getMainLooper())
        }

        runCatching {
            if (locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                locationManager.requestLocationUpdates(
                    LocationManager.GPS_PROVIDER,
                    intervalMs,
                    minDistM,
                    gpsListener,
                    Looper.getMainLooper(),
                )
            }
        }

        runCatching {
            if (locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
                locationManager.requestLocationUpdates(
                    LocationManager.NETWORK_PROVIDER,
                    intervalMs,
                    minDistM,
                    gpsListener,
                    Looper.getMainLooper(),
                )
            }
        }

        awaitClose {
            runCatching { fusedClient.removeLocationUpdates(fusedCallback) }
            runCatching { locationManager.removeUpdates(gpsListener) }
        }
    }

    fun observeCompassBearing(): Flow<Float> = callbackFlow {
        val accel = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val magnet = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)
        if (accel == null || magnet == null) {
            trySend(0f)
            awaitClose { }
            return@callbackFlow
        }

        val gravity = FloatArray(3)
        val geomagnetic = FloatArray(3)
        var hasGravity = false
        var hasMagnet = false
        val rotationMatrix = FloatArray(9)
        val orientation = FloatArray(3)

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                when (event.sensor.type) {
                    Sensor.TYPE_ACCELEROMETER -> {
                        System.arraycopy(event.values, 0, gravity, 0, 3)
                        hasGravity = true
                    }
                    Sensor.TYPE_MAGNETIC_FIELD -> {
                        System.arraycopy(event.values, 0, geomagnetic, 0, 3)
                        hasMagnet = true
                    }
                }
                if (hasGravity && hasMagnet && SensorManager.getRotationMatrix(rotationMatrix, null, gravity, geomagnetic)) {
                    SensorManager.getOrientation(rotationMatrix, orientation)
                    val azimuthDeg = Math.toDegrees(orientation[0].toDouble()).toFloat()
                    trySend((azimuthDeg + 360f) % 360f)
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }

        sensorManager.registerListener(listener, accel, SensorManager.SENSOR_DELAY_UI)
        sensorManager.registerListener(listener, magnet, SensorManager.SENSOR_DELAY_UI)

        awaitClose {
            sensorManager.unregisterListener(listener)
        }
    }
}
