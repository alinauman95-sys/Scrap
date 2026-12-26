package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.example.data.repository.PreferencesManager
import com.example.ui.components.SettingsBottomSheet
import com.example.ui.screens.IcCheckerScreen
import com.example.ui.screens.RatesScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.ScrapViewModel
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h915dp")
class SimpleCustomerModeTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun ratesScreen_defaultsToSimpleViewAndExpandsAllToolsOnMoreTap() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val vm = ScrapViewModel()
        vm.loadLocalPreferences(ctx)
        assertTrue(vm.simpleCustomerMode.value)

        composeTestRule.setContent {
            MyApplicationTheme(darkTheme = false) {
                RatesScreen(
                    viewModel = vm,
                    onNavigateToCalculator = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        // Heavy banners/pulse/extra chips are hidden by default in Simple Customer View
        assertTrue(composeTestRule.onAllNodesWithTag("rates_market_pulse_strip").fetchSemanticsNodes().isEmpty())
        assertTrue(composeTestRule.onAllNodesWithTag("open_rate_poster_button").fetchSemanticsNodes().isEmpty())
        composeTestRule.onNodeWithTag("rates_search_input").assertIsDisplayed()

        // Tapping "More" cleanly reveals all extra tools with zero features removed
        composeTestRule.onNodeWithTag("rates_more_tools_toggle").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("rates_market_pulse_strip").assertIsDisplayed()
        composeTestRule.onNodeWithTag("open_rate_poster_button").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun icCheckerScreen_collapsesSubTabsAndFiltersInSimpleView() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val vm = ScrapViewModel()
        vm.loadLocalPreferences(ctx)

        composeTestRule.setContent {
            MyApplicationTheme(darkTheme = false) {
                IcCheckerScreen(
                    viewModel = vm,
                    onNavigateToCalculator = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        assertTrue(composeTestRule.onAllNodesWithTag("ic_subtab_laptop_lookup").fetchSemanticsNodes().isEmpty())
        assertTrue(composeTestRule.onAllNodesWithTag("ic_capacity_pill_128gb").fetchSemanticsNodes().isEmpty())
        composeTestRule.onNodeWithTag("ic_input_field").assertIsDisplayed()
        composeTestRule.onNodeWithTag("ic_brand_filter_row").assertIsDisplayed()
        composeTestRule.onNodeWithTag("ic_brand_pill_samsung").assertIsDisplayed()

        composeTestRule.onNodeWithTag("ic_simple_filters_toggle").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("ic_subtab_laptop_lookup").assertIsDisplayed()
        composeTestRule.onNodeWithTag("ic_capacity_pill_128gb").assertIsDisplayed()
    }

    @Test
    fun settingsSwitch_togglesSimpleCustomerModeAndPersists() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val vm = ScrapViewModel()
        vm.loadLocalPreferences(ctx)
        assertTrue(PreferencesManager.isSimpleCustomerMode(ctx))

        composeTestRule.setContent {
            MyApplicationTheme(darkTheme = false) {
                SettingsBottomSheet(viewModel = vm)
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("settings_switch_simple_mode").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        assertFalse(vm.simpleCustomerMode.value)
        assertFalse(PreferencesManager.isSimpleCustomerMode(ctx))
    }
}
