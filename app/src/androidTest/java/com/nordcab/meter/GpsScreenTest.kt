package com.nordcab.meter

import androidx.activity.compose.setContent
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.lifecycle.Lifecycle
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.nordcab.meter.location.*
import com.nordcab.meter.ui.LiveMeterScreen
import com.nordcab.meter.ui.theme.MeterAppTheme
import kotlinx.coroutines.flow.*
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.util.concurrent.atomic.AtomicInteger

@RunWith(AndroidJUnit4::class)
class GpsScreenTest {
    @get:Rule val compose = createAndroidComposeRule<MeterPreviewActivity>()

    private class FixtureSource : LocationSource {
        val updates = MutableStateFlow(GpsState(GpsStatus.PERMISSION_REQUIRED))
        val active = AtomicInteger(0)
        val starts = AtomicInteger(0)
        override fun observe(): Flow<GpsState> = flow {
            active.incrementAndGet()
            starts.incrementAndGet()
            try { emitAll(updates) } finally { active.decrementAndGet() }
        }
    }
    private fun show(source: FixtureSource) {
        compose.runOnUiThread { compose.activity.setContent { MeterAppTheme { LiveMeterScreen(source) } } }
        compose.waitForIdle()
    }

    @Test fun locationCollectionStopsWhenScreenIsNotVisible() {
        val source = FixtureSource()
        show(source)
        compose.waitUntil(5_000) { source.active.get() == 1 }
        compose.activityRule.scenario.moveToState(Lifecycle.State.CREATED)
        compose.waitUntil(5_000) { source.active.get() == 0 }
        compose.activityRule.scenario.moveToState(Lifecycle.State.RESUMED)
        compose.waitUntil(5_000) { source.active.get() == 1 }
        assertEquals(2, source.starts.get())
    }

    @Test fun permissionSignalLossAndSimulationRemainExplicit() {
        val source = FixtureSource()
        show(source)
        compose.onNodeWithText("Location permission required").assertIsDisplayed()
        compose.onNodeWithText("Enable location").assertIsDisplayed()
        source.updates.value = GpsState(GpsStatus.PRECISE_REQUIRED)
        compose.waitUntil(5_000) { compose.onAllNodesWithText("Enable precise location for satellite GPS").fetchSemanticsNodes().isNotEmpty() }
        source.updates.value = GpsState(GpsStatus.DISABLED)
        compose.waitUntil(5_000) { compose.onAllNodesWithText("Device location is switched off").fetchSemanticsNodes().isNotEmpty() }
        source.updates.value = GpsState(GpsStatus.CURRENT, GpsFix(59.0, 10.0, 0.5f, 1L, false))
        val accuracyText = "GPS location · reported accuracy ±${String.format(java.util.Locale.getDefault(), "%.1f", 0.5f)} m"
        compose.waitUntil(5_000) { compose.onAllNodesWithText(accuracyText).fetchSemanticsNodes().isNotEmpty() }
        source.updates.value = GpsState(GpsStatus.SIMULATED, GpsFix(59.0, 10.0, 5f, 1L, true))
        compose.waitUntil(5_000) { compose.onAllNodesWithText("Simulated GPS location · not a live antenna fix").fetchSemanticsNodes().isNotEmpty() }
        source.updates.value = GpsState(GpsStatus.STALE)
        compose.waitUntil(5_000) { compose.onAllNodesWithText("GPS signal lost · current location unavailable").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithText("Simulated GPS location · not a live antenna fix").assertDoesNotExist()
        compose.onNodeWithText("Meter not commissioned").assertIsDisplayed()
    }
}

