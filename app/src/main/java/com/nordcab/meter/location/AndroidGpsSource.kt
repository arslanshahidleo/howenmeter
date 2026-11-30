package com.nordcab.meter.location

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.os.Looper
import android.os.SystemClock
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch

/** Uses the same platform GPS provider demonstrated by the Howen bench diagnostics. */
class AndroidGpsSource(context: Context) : LocationSource {
    private val app = context.applicationContext
    override fun observe(): Flow<GpsState> = callbackFlow {
        val fine = app.checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val coarse = app.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (!fine) {
            trySend(GpsState(if (coarse) GpsStatus.PRECISE_REQUIRED else GpsStatus.PERMISSION_REQUIRED))
            close()
            return@callbackFlow
        }
        val manager = app.getSystemService(LocationManager::class.java)
        if (manager == null || !manager.allProviders.contains(LocationManager.GPS_PROVIDER)) {
            trySend(GpsState(GpsStatus.NO_PROVIDER))
            close()
            return@callbackFlow
        }
        var expiration: Job? = null
        var previousNanos = 0L
        val listener = object : LocationListener {
            override fun onLocationChanged(location: Location) {
                expiration?.cancel()
                val fix = GpsFix(
                    location.latitude, location.longitude,
                    if (location.hasAccuracy()) location.accuracy else null,
                    location.elapsedRealtimeNanos,
                    if (Build.VERSION.SDK_INT >= 31) location.isMock else @Suppress("DEPRECATION") location.isFromMockProvider,
                )
                val now = SystemClock.elapsedRealtimeNanos()
                val status = GpsFreshness.assess(fix, now, previousNanos)
                val usable = status == GpsStatus.CURRENT || status == GpsStatus.SIMULATED
                trySend(GpsState(status, if (usable) fix else null))
                if (usable) {
                    previousNanos = fix.elapsedRealtimeNanos
                    expiration = launch {
                        val remaining = GpsFreshness.MAX_AGE_NANOS - (now - fix.elapsedRealtimeNanos)
                        delay(remaining / 1_000_000L + 1L)
                        trySend(GpsState(GpsStatus.STALE))
                    }
                }
            }
            override fun onProviderDisabled(provider: String) {
                expiration?.cancel()
                trySend(GpsState(GpsStatus.DISABLED))
            }
            override fun onProviderEnabled(provider: String) {
                trySend(GpsState(GpsStatus.WAITING))
            }
            @Deprecated("Required for older OEM implementations")
            override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) = Unit
        }
        try {
            trySend(GpsState(if (manager.isProviderEnabled(LocationManager.GPS_PROVIDER)) GpsStatus.WAITING else GpsStatus.DISABLED))
            // No lastKnownLocation: a cached fix must not be presented as a current position.
            manager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 1_000L, 0f, listener, Looper.getMainLooper())
        } catch (_: SecurityException) {
            trySend(GpsState(GpsStatus.PERMISSION_REQUIRED))
            close()
        } catch (_: IllegalArgumentException) {
            trySend(GpsState(GpsStatus.NO_PROVIDER))
            close()
        }
        awaitClose {
            expiration?.cancel()
            // Unregister even when permission was revoked; no location data is persisted.
            manager.removeUpdates(listener)
        }
    }
}
