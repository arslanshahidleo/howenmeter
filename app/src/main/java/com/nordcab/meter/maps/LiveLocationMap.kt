package com.nordcab.meter.maps

import android.content.ComponentCallbacks2
import android.content.res.Configuration
import androidx.core.graphics.createBitmap
import androidx.compose.ui.res.booleanResource
import android.graphics.Canvas
import android.graphics.Paint
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.android.gms.common.ConnectionResult
import com.google.android.gms.common.GoogleApiAvailability
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.GoogleMapOptions
import com.google.android.gms.maps.MapView
import com.google.android.gms.maps.model.*
import com.nordcab.meter.R
import com.nordcab.meter.location.GpsFix
import com.nordcab.meter.location.GpsState
import com.nordcab.meter.location.GpsStatus
import com.nordcab.meter.ui.gpsDescription
import kotlinx.coroutines.delay

@Composable
fun LiveLocationMap(
    gps: GpsState,
    estimatorOpen: Boolean,
    requestPermission: () -> Unit,
    openLocationSettings: () -> Unit,
    openAppSettings: () -> Unit,
) {
    val context = LocalContext.current
    val configured = booleanResource(R.bool.maps_key_configured)
    var attempt by remember { mutableIntStateOf(0) }
    val servicesAvailable = remember(attempt, configured) {
        configured && GoogleApiAvailability.getInstance().isGooglePlayServicesAvailable(context) == ConnectionResult.SUCCESS
    }
    var loaded by remember(attempt) { mutableStateOf(false) }
    var timedOut by remember(attempt) { mutableStateOf(false) }
    var recenter by remember { mutableIntStateOf(0) }
    LaunchedEffect(configured, servicesAvailable, attempt) {
        if (configured && servicesAvailable) {
            delay(20_000)
            if (!loaded) timedOut = true
        }
    }
    Box(Modifier.fillMaxSize().background(Color(0xFFECEDE9))) {
        if (configured && servicesAvailable) {
            key(attempt) {
                NativeGoogleMap(gps.fix, estimatorOpen, recenter) { loaded = true; timedOut = false }
            }
        }
        if (!estimatorOpen) {
            Surface(
                Modifier.align(Alignment.TopStart).padding(start = 16.dp, top = 84.dp).widthIn(max = 300.dp),
                shape = RoundedCornerShape(12.dp), color = Color.White,
            ) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(gpsDescription(gps), fontSize = 13.sp)
                    when (gps.status) {
                        GpsStatus.PERMISSION_REQUIRED, GpsStatus.PRECISE_REQUIRED -> {
                            Text("Used only while this screen is visible. No trip history is recorded.", fontSize = 11.sp, color = Color.DarkGray)
                            Row {
                                TextButton(onClick = requestPermission) { Text("Enable location") }
                                TextButton(onClick = openAppSettings) { Text("Settings") }
                            }
                        }
                        GpsStatus.DISABLED -> TextButton(onClick = openLocationSettings) { Text("Location settings") }
                        else -> Unit
                    }
                }
            }
            val notice = when {
                !configured -> "Google Maps setup required" to "Add the restricted Maps SDK key, then rebuild. GPS can work before map setup."
                !servicesAvailable -> "Google Play services unavailable" to "Install or update supported Google Play services on this device, then retry."
                timedOut -> "Map has not loaded" to "Check internet, API key restrictions and Maps SDK activation."
                !loaded -> "Loading Google Maps…" to "The map needs an internet connection."
                else -> null
            }
            notice?.let { (title, detail) ->
                Surface(Modifier.align(Alignment.BottomStart).padding(start = 16.dp, bottom = 56.dp).widthIn(max = 330.dp), shape = RoundedCornerShape(12.dp), color = Color.White) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(title, fontSize = 16.sp)
                        Text(detail, fontSize = 12.sp, color = Color.DarkGray)
                        if (configured && (!servicesAvailable || timedOut)) TextButton(onClick = { attempt++ }) { Text("Retry map") }
                    }
                }
            }
            if (configured && servicesAvailable) {
                FilledTonalButton(
                    onClick = { recenter++ }, enabled = gps.fix != null,
                    modifier = Modifier.align(Alignment.BottomEnd).padding(end = 16.dp, bottom = 56.dp),
                ) { Text("My location") }
            }
        }
    }
}

@Composable
private fun NativeGoogleMap(fix: GpsFix?, estimatorOpen: Boolean, recenter: Int, onLoaded: () -> Unit) {
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val density = LocalDensity.current
    val obscuredRight = with(density) { if (estimatorOpen) 374.dp.roundToPx() else 0 }
    val latestOnLoaded by rememberUpdatedState(onLoaded)
    val controller = remember { MapPositionController() }
    val view = remember(context) {
        MapView(context, GoogleMapOptions().mapColorScheme(MapColorScheme.LIGHT)).apply { onCreate(null) }
    }
    DisposableEffect(view, lifecycle) {
        var alive = true
        var started = false
        var resumed = false
        view.getMapAsync { map ->
            if (alive) {
                controller.attach(map)
                map.setOnMapLoadedCallback { if (alive) latestOnLoaded() }
            }
        }
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> { view.onStart(); started = true }
                Lifecycle.Event.ON_RESUME -> { view.onResume(); resumed = true }
                Lifecycle.Event.ON_PAUSE -> { view.onPause(); resumed = false }
                Lifecycle.Event.ON_STOP -> { view.onStop(); started = false; controller.clearFix() }
                else -> Unit
            }
        }
        val memory = object : ComponentCallbacks2 {
            override fun onConfigurationChanged(newConfig: Configuration) = Unit
            override fun onLowMemory() { view.onLowMemory() }
            override fun onTrimMemory(level: Int) { if (level >= ComponentCallbacks2.TRIM_MEMORY_RUNNING_LOW) view.onLowMemory() }
        }
        context.registerComponentCallbacks(memory)
        lifecycle.addObserver(observer)
        onDispose {
            alive = false
            lifecycle.removeObserver(observer)
            context.unregisterComponentCallbacks(memory)
            if (resumed) view.onPause()
            if (started) view.onStop()
            controller.detach()
            view.onDestroy()
        }
    }
    AndroidView(factory = { view }, modifier = Modifier.fillMaxSize(), update = {
        controller.update(fix, obscuredRight, recenter)
    })
}

/** Holds only the current foreground display fix. Never stores camera/coordinates in saved state. */
private class MapPositionController {
    private var map: GoogleMap? = null
    private var marker: Marker? = null
    private var accuracy: Circle? = null
    private var fix: GpsFix? = null
    private var rightPadding = 0
    private var recenterRevision = 0
    private var follow = true

    fun attach(value: GoogleMap) {
        map = value
        value.uiSettings.isMapToolbarEnabled = false
        value.uiSettings.isMyLocationButtonEnabled = false
        value.uiSettings.isZoomControlsEnabled = false
        value.isIndoorEnabled = false
        value.setOnCameraMoveStartedListener { reason ->
            if (reason == GoogleMap.OnCameraMoveStartedListener.REASON_GESTURE) follow = false
        }
        // No MyLocation layer/fused provider: the marker exclusively uses our GPS source.
        value.moveCamera(CameraUpdateFactory.zoomTo(2f))
        render()
    }
    fun update(next: GpsFix?, right: Int, recenter: Int) {
        fix = next
        rightPadding = right
        if (recenter != recenterRevision) { follow = true; recenterRevision = recenter }
        render()
    }
    private fun render() {
        val targetMap = map ?: return
        // Move attribution and controls into the area not covered by the estimate sheet.
        targetMap.setPadding(0, 0, rightPadding, 0)
        val position = fix
        if (position == null) { clearFix(); return }
        val point = LatLng(position.latitude, position.longitude)
        if (marker == null) {
            val bitmap = createBitmap(32, 32)
            val canvas = Canvas(bitmap)
            val paint = Paint(Paint.ANTI_ALIAS_FLAG)
            paint.color = android.graphics.Color.WHITE
            canvas.drawCircle(16f, 16f, 13f, paint)
            paint.color = android.graphics.Color.rgb(42, 131, 239)
            canvas.drawCircle(16f, 16f, 10f, paint)
            marker = targetMap.addMarker(MarkerOptions().position(point).anchor(.5f, .5f).icon(BitmapDescriptorFactory.fromBitmap(bitmap)))
        }
        marker?.position = point
        marker?.title = if (position.simulated) "Simulated GPS position" else "Current GPS position"
        if (position.accuracyMetres != null) {
            if (accuracy == null) accuracy = targetMap.addCircle(CircleOptions().center(point).strokeWidth(0f).fillColor(0x222A83EF))
            accuracy?.center = point
            accuracy?.radius = position.accuracyMetres.toDouble()
        } else { accuracy?.remove(); accuracy = null }
        if (follow) targetMap.moveCamera(CameraUpdateFactory.newLatLngZoom(point, 16f))
    }
    fun clearFix() {
        marker?.remove(); marker = null
        accuracy?.remove(); accuracy = null
        fix = null
    }
    fun detach() { clearFix(); map?.setOnMapLoadedCallback(null); map?.setOnCameraMoveStartedListener(null); map = null }
}

