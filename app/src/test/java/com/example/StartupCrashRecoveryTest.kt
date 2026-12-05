package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import com.example.util.StartupCrashGuard
import org.junit.After
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h915dp")
class StartupCrashRecoveryTest {

    @get:Rule
    val composeRule = createEmptyComposeRule()

    @After
    fun tearDown() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        StartupCrashGuard.clearCrashReport(context)
    }

    @Test
    fun applicationClassIsRegisteredAndPendingCrashShowsStandaloneRecoveryScreen() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertTrue(
            "Expected MalikScrapApplication instance",
            context is MalikScrapApplication
        )

        StartupCrashGuard.recordTestCrashReport(
            context = context,
            report = "SimulatedStartupCrash: TestException at com.example.StartupTest:1"
        )

        ActivityScenario.launch(MainActivity::class.java).use {
            composeRule.waitForIdle()
            composeRule.onNodeWithTag("startup_crash_recovery_dialog").assertIsDisplayed()
            composeRule.onNodeWithTag("startup_crash_report_text")
                .assertTextContains("SimulatedStartupCrash", substring = true)
            composeRule.onNodeWithTag("crash_recovery_copy_button").assertIsDisplayed()
            composeRule.onNodeWithTag("crash_recovery_continue_button").assertIsDisplayed()
            composeRule.onNodeWithTag("crash_recovery_reset_button")
                .assertIsDisplayed()
                .performClick()
            composeRule.waitForIdle()
            assertNull(StartupCrashGuard.getPendingCrashReport(context))
        }
    }
}
