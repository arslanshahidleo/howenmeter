package com.nordcab.meter.location

import org.junit.Assert.assertEquals
import org.junit.Test

class GpsFreshnessTest {
    private val now = 100_000_000_000L
    private fun fix(lat: Double = 59.0, lon: Double = 10.0, time: Long = now, accuracy: Float? = 5f, simulated: Boolean = false) =
        GpsFix(lat, lon, accuracy, time, simulated)

    @Test fun freshSatelliteFixAndZeroCoordinatesAreValid() {
        assertEquals(GpsStatus.CURRENT, GpsFreshness.assess(fix(lat = 0.0, lon = 0.0), now))
        assertEquals(GpsStatus.CURRENT, GpsFreshness.assess(fix(accuracy = null), now))
    }
    @Test fun thirtySecondBoundaryExpires() {
        assertEquals(GpsStatus.CURRENT, GpsFreshness.assess(fix(time = now - 29_999_999_999L), now))
        assertEquals(GpsStatus.STALE, GpsFreshness.assess(fix(time = now - 30_000_000_000L), now))
    }
    @Test fun invalidCoordinatesAndAccuracyAreNotRendered() {
        listOf(fix(lat = Double.NaN), fix(lon = Double.POSITIVE_INFINITY), fix(lat = 90.1), fix(lon = -180.1), fix(accuracy = -1f), fix(accuracy = Float.NaN)).forEach {
            assertEquals(GpsStatus.INVALID, GpsFreshness.assess(it, now))
        }
    }
    @Test fun futureAndMissingMonotonicTimesAreRejected() {
        assertEquals(GpsStatus.INVALID, GpsFreshness.assess(fix(time = now + 1), now))
        assertEquals(GpsStatus.INVALID, GpsFreshness.assess(fix(time = 0), now))
    }
    @Test fun outOfOrderUpdateIsExplicitlyInvalid() {
        assertEquals(GpsStatus.INVALID, GpsFreshness.assess(fix(time = now - 1), now, previousNanos = now))
    }
    @Test fun simulatedFixNeverClaimsSatelliteReception() {
        assertEquals(GpsStatus.SIMULATED, GpsFreshness.assess(fix(simulated = true), now))
    }
}
