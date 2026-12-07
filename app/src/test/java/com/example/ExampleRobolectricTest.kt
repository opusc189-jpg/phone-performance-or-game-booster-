package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.example.data.SystemTelemetryRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun appNameAndDefaultLauncherStatusOff() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Pyron Boost", appName)

        val repo = SystemTelemetryRepository(context)
        val defaultHome = repo.getDefaultHomeInfo()
        assertFalse(defaultHome.isPyronDefault)
    }

    @Test
    fun boosterWorksWhenLauncherIsOff() {
        composeRule.waitForIdle()
        // MainActivity opens directly to Booster (never a forced launcher selection screen)
        composeRule.onNodeWithTag("boost_now_button").assertIsDisplayed()
        composeRule.onNodeWithTag("boost_now_button").performClick()
        composeRule.waitForIdle()
        // Booster remains accessible and functional
        composeRule.onNodeWithTag("boost_now_button").assertIsDisplayed()
    }

    @Test
    fun launcherSettingsDisplaysControlsAndConfirmationDialogs() {
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("nav_tab_launcher").performClick()
        composeRule.waitForIdle()

        // 1. Launcher status is OFF by default
        composeRule.onNodeWithTag("launcher_status_badge").assertIsDisplayed()
        composeRule.onNodeWithText("OFF").assertIsDisplayed()

        // 2 & 3. Activate and Deactivate buttons exist and open confirmation dialogs
        composeRule.onNodeWithTag("activate_launcher_button")
            .performScrollTo()
            .assertIsDisplayed()
            .performClick()
        composeRule.waitForIdle()

        // 6. Confirmation dialog before activation
        composeRule.onNodeWithText("Activate PYRON Launcher?").assertIsDisplayed()
        composeRule.onNodeWithTag("cancel_activate_dialog_button").performClick()
        composeRule.waitForIdle()

        // 7. Confirmation dialog before deactivation
        composeRule.onNodeWithTag("deactivate_launcher_button")
            .performScrollTo()
            .assertIsDisplayed()
            .performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Deactivate PYRON Launcher?").assertIsDisplayed()
        composeRule.onNodeWithTag("cancel_deactivate_dialog_button").performClick()
        composeRule.waitForIdle()

        // 4. Preview Launcher button opens Preview Mode without altering default launcher
        composeRule.onNodeWithTag("preview_launcher_button")
            .performScrollTo()
            .assertIsDisplayed()
            .performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("launcher_preview_banner").assertIsDisplayed()
        composeRule.onNodeWithTag("exit_preview_button").performClick()
        composeRule.waitForIdle()

        // 5. Customize Launcher button opens Customize screen
        composeRule.onNodeWithTag("customize_launcher_button")
            .performScrollTo()
            .assertIsDisplayed()
            .performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Customize Launcher").assertIsDisplayed()
        composeRule.onNodeWithTag("customize_back_button").performClick()
        composeRule.waitForIdle()

        // Confirm status is still OFF after all interactions
        composeRule.onNodeWithText("OFF").assertIsDisplayed()
    }
}
