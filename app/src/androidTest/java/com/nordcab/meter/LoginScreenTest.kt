package com.nordcab.meter

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LoginScreenTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    @Test
    fun credentialsCannotBypassUncommissionedDevice() {
        compose.onNodeWithText(compose.activity.getString(R.string.login_title)).assertIsDisplayed()
        compose.onNodeWithText(compose.activity.getString(R.string.login_driver_id)).performTextInput("TEST-012")
        compose.onNodeWithText(compose.activity.getString(R.string.login_password)).performTextInput("synthetic-test-input")
        compose.onNodeWithContentDescription(compose.activity.getString(R.string.login_show_password)).performClick()
        compose.onNodeWithContentDescription(compose.activity.getString(R.string.login_hide_password)).assertIsDisplayed()
        compose.onNodeWithText(compose.activity.getString(R.string.login_sign_in)).assertIsNotEnabled()
    }

    @Test
    fun recreationClearsCredentialInputAndVisibility() {
        compose.onNodeWithText(compose.activity.getString(R.string.login_driver_id)).performTextInput("TEST-012")
        compose.onNodeWithText(compose.activity.getString(R.string.login_password)).performTextInput("synthetic-test-input")
        compose.onNodeWithContentDescription(compose.activity.getString(R.string.login_show_password)).performClick()
        compose.activityRule.scenario.recreate()
        compose.onNodeWithText(compose.activity.getString(R.string.login_password)).assertTextEquals(compose.activity.getString(R.string.login_password), "")
        compose.onNodeWithContentDescription(compose.activity.getString(R.string.login_show_password)).assertIsDisplayed()
        compose.onNodeWithText(compose.activity.getString(R.string.login_sign_in)).assertIsNotEnabled()
    }
}
