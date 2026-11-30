package com.nordcab.meter.location

import kotlinx.coroutines.flow.Flow

/** Display-only position. It is never a measurement input for the meter. */
data class GpsFix(
    val latitude: Double,
    val longitude: Double,
    val accuracyMetres: Float?,
    val elapsedRealtimeNanos: Long,
    val simulated: Boolean,
)

enum class GpsStatus { INACTIVE, PERMISSION_REQUIRED, PRECISE_REQUIRED, NO_PROVIDER, DISABLED, WAITING, CURRENT, SIMULATED, STALE, INVALID, ERROR }
data class GpsState(val status: GpsStatus, val fix: GpsFix? = null)

interface LocationSource { fun observe(): Flow<GpsState> }

object GpsFreshness {
    // UI freshness policy only; not an assessed metrological threshold.
    const val MAX_AGE_NANOS = 30_000_000_000L
    fun assess(fix: GpsFix, nowNanos: Long, previousNanos: Long = 0L): GpsStatus {
        if (!fix.latitude.isFinite() || !fix.longitude.isFinite() ||
            fix.latitude !in -90.0..90.0 || fix.longitude !in -180.0..180.0 ||
            fix.accuracyMetres?.let { !it.isFinite() || it < 0f } == true ||
            fix.elapsedRealtimeNanos <= 0L || fix.elapsedRealtimeNanos > nowNanos ||
            fix.elapsedRealtimeNanos < previousNanos
        ) return GpsStatus.INVALID
        if (nowNanos - fix.elapsedRealtimeNanos >= MAX_AGE_NANOS) return GpsStatus.STALE
        return if (fix.simulated) GpsStatus.SIMULATED else GpsStatus.CURRENT
    }
}
