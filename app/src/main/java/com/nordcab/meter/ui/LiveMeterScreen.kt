package com.nordcab.meter.ui

import kotlinx.coroutines.awaitCancellation
import java.util.Locale
import android.Manifest
import android.content.Intent
import androidx.core.net.toUri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.nordcab.meter.location.*
import com.nordcab.meter.maps.LiveLocationMap

@Composable
fun LiveMeterScreen(displayValues: MeterDisplayValues? = null) {
    val context = LocalContext.current
    val source = remember(context) { AndroidGpsSource(context) }
    LiveMeterScreen(source, displayValues)
}

/** Injectable source keeps GPS access separate from screen rendering and metering. */
@Composable
fun LiveMeterScreen(source: LocationSource, displayValues: MeterDisplayValues? = null) {
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    var gps by remember { mutableStateOf(GpsState(GpsStatus.INACTIVE)) }
    var permissionRevision by remember { mutableIntStateOf(0) }
    val permissions = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { permissionRevision++ }
    LaunchedEffect(source, lifecycle, permissionRevision) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            try { source.observe().collect { gps = it }; awaitCancellation() }
            finally { gps = GpsState(GpsStatus.INACTIVE) }
        }
    }
    // Sources that complete after a denied permission must retain their explanatory state.
    MainMeterScreen(
        locationMessage = gpsDescription(gps),
        displayValues = displayValues,
        mapContent = { estimatorOpen ->
            LiveLocationMap(
                gps = gps,
                estimatorOpen = estimatorOpen,
                requestPermission = {
                    permissions.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
                },
                openLocationSettings = { context.startActivity(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)) },
                openAppSettings = { context.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, "package:${context.packageName}".toUri())) },
            )
        },
    )
}

fun gpsDescription(state: GpsState): String = when (state.status) {
    GpsStatus.INACTIVE -> "Location paused"
    GpsStatus.PERMISSION_REQUIRED -> "Location permission required"
    GpsStatus.PRECISE_REQUIRED -> "Enable precise location for satellite GPS"
    GpsStatus.NO_PROVIDER -> "GPS provider unavailable on this device"
    GpsStatus.DISABLED -> "Device location is switched off"
    GpsStatus.WAITING -> "Waiting for a GPS fix — clear sky helps"
    GpsStatus.CURRENT -> state.fix?.accuracyMetres?.let { "GPS location · reported accuracy ±${String.format(Locale.getDefault(), "%.1f", it)} m" } ?: "GPS location · accuracy unavailable"
    GpsStatus.SIMULATED -> "Simulated GPS location · not a live antenna fix"
    GpsStatus.STALE -> "GPS signal lost · current location unavailable"
    GpsStatus.INVALID -> "Invalid or out-of-order GPS update"
    GpsStatus.ERROR -> "GPS unavailable"
}




