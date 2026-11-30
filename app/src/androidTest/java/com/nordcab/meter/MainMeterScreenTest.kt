package com.nordcab.meter

import androidx.compose.ui.test.*
import androidx.activity.compose.setContent
import androidx.compose.runtime.mutableStateOf
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.ui.Modifier
import com.nordcab.meter.ui.TripSwipeButton
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MainMeterScreenTest {
    @get:Rule val compose = createAndroidComposeRule<MeterPreviewActivity>()

    @Test fun estimateIsOnDemandAndCannotInventAFare() {
        compose.onNodeWithText("Calculate estimate").assertDoesNotExist()
        compose.onNodeWithText("Estimate fare").performClick()
        compose.onNodeWithContentDescription("From").performTextReplacement("Synthetic pickup")
        compose.onNodeWithContentDescription("To").performTextReplacement("Synthetic destination")
        compose.onNodeWithText("Calculate estimate").assertIsNotEnabled()
        compose.onNodeWithText("Meter not commissioned").assertExists()
        compose.waitForIdle()
        compose.onNodeWithText("Close").performClick()
        compose.waitUntil(5_000) { compose.onAllNodesWithText("Calculate estimate").fetchSemanticsNodes().isEmpty() }
        compose.onNodeWithText("Calculate estimate").assertDoesNotExist()
        compose.onNodeWithText("Estimate fare").performClick()
        compose.onNodeWithText("Synthetic pickup").assertDoesNotExist()
        compose.onNodeWithText("Synthetic destination").assertDoesNotExist()
    }

    @Test fun sampleIsLabelledAndEditsInvalidateItWithoutChangingMeterFare() {
        compose.onNodeWithText("Estimate fare").performClick()
        compose.onNodeWithText("Sample only").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("890 – 950").assertExists()
        compose.onNodeWithText("48,2 km").assertExists()
        compose.onNodeWithText("38 mins").assertExists()
        compose.onNodeWithText("Apply to Fixed").assertIsNotEnabled()
        compose.onNodeWithContentDescription("To").performScrollTo().performTextReplacement("Different destination")
        compose.onNodeWithText("890 – 950").assertDoesNotExist()
        compose.onNodeWithText("248,50").assertIsDisplayed()
        androidx.test.espresso.Espresso.closeSoftKeyboard()
        compose.waitForIdle()
        compose.onNodeWithText("Calculate estimate").assertIsNotEnabled()
        compose.onNodeWithText("248,50").assertIsDisplayed()
        compose.onNodeWithText("Stop trip").assertDoesNotExist()
    }

    @Test fun backClosesPanelWithoutLeavingMeter() {
        compose.onNodeWithText("Estimate fare").performClick()
        compose.onNodeWithText("Calculate estimate").assertIsDisplayed()
        compose.waitForIdle()
        androidx.test.espresso.Espresso.pressBack()
        compose.waitUntil(5_000) { compose.onAllNodesWithText("Calculate estimate").fetchSemanticsNodes().isEmpty() }
        compose.onNodeWithText("Calculate estimate").assertDoesNotExist()
        compose.onNodeWithText("FARE").assertIsDisplayed()
    }

    @Test fun recreationDiscardsAddressDraftAndLeavesSetupBlocked() {
        compose.onNodeWithText("Estimate fare").performClick()
        compose.onNodeWithContentDescription("To").performTextReplacement("Synthetic destination")
        compose.activityRule.scenario.recreate()
        compose.onNodeWithText("Calculate estimate").assertDoesNotExist()
        compose.onNodeWithText("Meter not commissioned").assertIsDisplayed()
        compose.onNodeWithText("Phone not connected").assertIsDisplayed()
    }
    private fun openPreviewShift() {
        compose.onNodeWithText("Start Shift").performClick()
        compose.onNodeWithText("Confirm Start Shift").performClick()
    }

    @Test fun shiftConfirmationGatesTripSetup() {
        val startTrip = compose.onNodeWithContentDescription("Start trip")
        startTrip.performTouchInput { swipeRight() }
        compose.onNodeWithText("Start a shift first").assertIsDisplayed()
        compose.onNodeWithText("CONFIGURE TRIP PARAMETERS").assertDoesNotExist()
        compose.onNodeWithText("Cancel").performClick()
        compose.onNodeWithText("Start Shift").performClick()
        compose.onNodeWithText("Cancel").performClick()
        compose.onNodeWithText("Start Shift").assertIsDisplayed()
        openPreviewShift()
        startTrip.performTouchInput { swipeRight() }
        compose.onNodeWithText("CONFIGURE TRIP PARAMETERS").assertIsDisplayed()
        compose.onNodeWithContentDescription("Dismiss tariff selection").performClick()
        compose.onNodeWithText("End Shift").performClick()
        compose.onNodeWithText("Cancel").performClick()
        compose.onNodeWithText("End Shift").assertIsDisplayed()
        compose.onNodeWithText("End Shift").performClick()
        compose.onNodeWithText("Confirm End Shift").performClick()
        startTrip.performTouchInput { swipeRight() }
        compose.onNodeWithText("Start a shift first").assertIsDisplayed()
    }

    @Test fun startRequiresTariffAndCannotFabricateATrip() {
        openPreviewShift()
        compose.onNodeWithContentDescription("Start trip").performTouchInput { swipeRight() }
        compose.onNodeWithText("CONFIGURE TRIP PARAMETERS").assertIsDisplayed()
        compose.onNodeWithContentDescription("1–4 Passengers").assertIsSelected()
        compose.onNodeWithContentDescription("Metered Fare").assertIsSelected()
        compose.onNodeWithText("REFERENCE RATES · DAY").assertExists()
        compose.onNodeWithContentDescription("Fixed fare (NOK)").assertIsNotEnabled()
        compose.onNodeWithContentDescription("5–8 Passengers").performClick().assertIsSelected()
        compose.onNodeWithText("NOK 214,00").assertExists()
        compose.onNodeWithText("NOK 97,00").assertDoesNotExist()
        compose.onNodeWithContentDescription("Agreed Fixed Price").performScrollTo().performClick().assertIsSelected()
        compose.onNodeWithContentDescription("Fixed fare (NOK)").performScrollTo().performTextInput("250")
        compose.onNodeWithText("Engage Taximeter & Start Trip").assertIsNotEnabled()
        compose.onNodeWithText("Cancel").performClick()
        compose.onNodeWithText("Stop trip").assertDoesNotExist()
        compose.onNodeWithContentDescription("Start trip").performTouchInput { swipeRight() }
        compose.onNodeWithContentDescription("1–4 Passengers").assertIsSelected()
        compose.onNodeWithContentDescription("Metered Fare").assertIsSelected()
        compose.onNodeWithText("250").assertDoesNotExist()
        compose.onNodeWithText("Engage Taximeter & Start Trip").assertIsNotEnabled()
    }

    @Test fun tariffRecreationAndDismissDiscardDraft() {
        openPreviewShift()
        compose.onNodeWithContentDescription("Start trip").performTouchInput { swipeRight() }
        compose.onNodeWithContentDescription("Agreed Fixed Price").performScrollTo().performClick()
        compose.onNodeWithContentDescription("Fixed fare (NOK)").performScrollTo().performTextInput("500")
        compose.activityRule.scenario.recreate()
        compose.onNodeWithText("CONFIGURE TRIP PARAMETERS").assertDoesNotExist()
        compose.onNodeWithContentDescription("Start trip").performTouchInput { swipeRight() }
        compose.onNodeWithText("500").assertDoesNotExist()
        compose.onNodeWithContentDescription("Dismiss tariff selection").performClick()
        compose.onNodeWithText("CONFIGURE TRIP PARAMETERS").assertDoesNotExist()
        compose.onNodeWithText("248,50").assertIsDisplayed()
    }

    @Test fun startSwipeRejectsTapShortDragAndCancel() {
        openPreviewShift()
        val start = compose.onNodeWithContentDescription("Start trip")
        start.performTouchInput { click() }
        compose.onNodeWithText("CONFIGURE TRIP PARAMETERS").assertDoesNotExist()
        start.performTouchInput { swipe(centerLeft, androidx.compose.ui.geometry.Offset(width * 0.25f, center.y), 300) }
        compose.onNodeWithText("CONFIGURE TRIP PARAMETERS").assertDoesNotExist()
        start.performTouchInput { down(centerLeft); moveTo(centerRight); cancel() }
        compose.onNodeWithText("CONFIGURE TRIP PARAMETERS").assertDoesNotExist()
        compose.onNodeWithContentDescription("Stop trip").assertDoesNotExist()
        compose.onNodeWithText("CONFIGURE TRIP PARAMETERS").assertDoesNotExist()
        start.performTouchInput { swipeRight() }
        compose.onNodeWithText("CONFIGURE TRIP PARAMETERS").assertIsDisplayed()
    }

    @Test fun singleControlChangesWithAcknowledgedStateAndRoutesSwipe() {
        val active = mutableStateOf(false)
        var starts = 0
        var stops = 0
        compose.activity.runOnUiThread {
            compose.activity.setContent {
                TripSwipeButton(active.value, true, Modifier.fillMaxWidth(), { starts++ }, { stops++ })
            }
        }
        compose.onNodeWithContentDescription("Start trip").performTouchInput { swipeRight() }
        compose.runOnIdle { org.junit.Assert.assertEquals(1, starts); active.value = true }
        compose.onNodeWithContentDescription("Start trip").assertDoesNotExist()
        compose.onNodeWithContentDescription("Stop trip").performTouchInput { swipeRight() }
        compose.runOnIdle { org.junit.Assert.assertEquals(1, stops); active.value = false }
        compose.onNodeWithContentDescription("Start trip").assertIsDisplayed()
        compose.onNodeWithContentDescription("Stop trip").assertDoesNotExist()
    }

    @Test fun designPreviewKeepsNavigationVisibleAndClearlyLabelsDummyValues() {
        compose.onNodeWithText("DESIGN PREVIEW · DUMMY VALUES").assertIsDisplayed()
        compose.onNodeWithText("248,50").assertIsDisplayed()
        compose.onNodeWithText("History").assertIsDisplayed()
        compose.onNodeWithText("Shift").assertIsDisplayed()
        compose.onNodeWithText("More").assertIsDisplayed()
        compose.onNodeWithText("Stop trip").assertDoesNotExist()
        compose.onNodeWithText("METER COMMISSIONED").assertDoesNotExist()
    }}



