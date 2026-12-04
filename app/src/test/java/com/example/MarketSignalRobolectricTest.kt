package com.example

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.example.ui.screens.TrendsScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.ScrapViewModel
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h915dp")
class MarketSignalRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun trendsScreenDisplaysMarketSignalAdvisorAndTogglesDetailsCleanly() {
        val vm = ScrapViewModel()

        composeTestRule.setContent {
            MyApplicationTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    TrendsScreen(viewModel = vm)
                }
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("market_signal_advisor_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("refresh_market_signal_btn").assertIsDisplayed()

        // Toggle details section off & back on cleanly
        composeTestRule.onNodeWithTag("toggle_signal_details_btn").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("toggle_signal_details_btn").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("market_signal_advisor_card").assertIsDisplayed()
    }
}
