package com.nordcab.meter

import androidx.activity.compose.setContent
import com.nordcab.meter.ui.*
import com.nordcab.meter.ui.theme.MeterAppTheme
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import org.junit.Rule
import org.junit.Test

class OperationsScreenTest {
    @get:Rule val compose = createAndroidComposeRule<MeterPreviewActivity>()

    @Test fun noInjectedRecordsShowsEmptyStateWithoutSamples() {
        compose.activity.runOnUiThread {
            compose.activity.setContent {
                MeterAppTheme { OperationsDialog(OperationsPage.HISTORY, OperationsDisplay(), {}, {}) }
            }
        }
        compose.onNodeWithText("No trips in this period").assertIsDisplayed()
        compose.onNodeWithText("DESIGN PREVIEW · SAMPLE RECORDS").assertDoesNotExist()
        compose.onNodeWithText("SAMPLE-102").assertDoesNotExist()
    }

    @Test fun historyFiltersAndDetailsDoNotChangeTheMeter() {
        compose.onNodeWithText("History").performClick()
        compose.onNodeWithText("Trip history").assertIsDisplayed()
        compose.onNodeWithText("DESIGN PREVIEW · SAMPLE RECORDS").assertIsDisplayed()
        compose.onNodeWithText("Today").performClick()
        compose.onNodeWithText("SAMPLE-101").assertDoesNotExist()
        compose.onNodeWithText("SAMPLE-102").performScrollTo().performClick()
        compose.onNodeWithText("Trip SAMPLE-102").assertIsDisplayed()
        compose.onNodeWithText("Back to history").performClick()
        compose.onNodeWithText("Close").performClick()
        compose.onNodeWithText("248,50").assertIsDisplayed()
    }

    @Test fun shiftSummaryCannotOpenOrCloseAnActualShift() {
        compose.onNodeWithText("Shift").performClick()
        compose.onNodeWithText("Start shift").assertIsNotEnabled()
        compose.onNodeWithText("End shift").assertIsNotEnabled()
        compose.onNodeWithText("SAMPLE-SHIFT-01 ·", substring = true).performScrollTo().performClick()
        compose.onNodeWithText("Payment breakdown").assertExists()
        compose.onNodeWithText("Back to shifts").performClick()
        compose.onNodeWithText("Close").performClick()
    }

    @Test fun paymentDraftCannotChargeAndIsClearedWhenClosed() {
        compose.onNodeWithText("More").performClick()
        compose.onNodeWithText("Payments").performScrollTo().performClick()
        compose.onNodeWithText("General Credit").performScrollTo().performClick()
        compose.onNodeWithText("Reference number").performScrollTo().performTextInput("SYNTHETIC-REFERENCE")
        compose.onNodeWithText("Finish & record payment").performScrollTo().assertIsNotEnabled()
        compose.onNodeWithText("Close").performClick()
        compose.onNodeWithText("More").performClick()
        compose.onNodeWithText("Payments").performScrollTo().performClick()
        compose.onNodeWithText("General Credit").performScrollTo().performClick()
        compose.onNodeWithText("SYNTHETIC-REFERENCE").assertDoesNotExist()
        compose.onNodeWithText("Wasted Trip").performScrollTo().performClick()
        compose.onNodeWithText("Wasted trip reason").assertExists()
        compose.activityRule.scenario.recreate()
        compose.onNodeWithText("Finish & record payment").assertDoesNotExist()
        compose.onNodeWithText("248,50").assertIsDisplayed()
    }
}
