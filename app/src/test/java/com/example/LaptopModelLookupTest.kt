package com.example

import android.content.Context
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.data.repository.ScrapRepository
import com.example.ui.screens.IcCheckerScreen
import com.example.ui.viewmodel.ScrapViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class LaptopModelLookupTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun laptopDbTab_filtersIntelVsNonIntelSearchesAndAddsToLotOrDecodes() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        ScrapRepository.resetToDefaultRates(context)
        val vm = ScrapViewModel()
        vm.loadLocalPreferences(context)

        var navigatedToCalculator = false
        composeTestRule.setContent {
            MaterialTheme {
                IcCheckerScreen(
                    viewModel = vm,
                    onNavigateToCalculator = { navigatedToCalculator = true }
                )
            }
        }
        composeTestRule.waitForIdle()

        // 1. Expand Filters & More in Simple Customer View, then switch to the Laptop DB sub-tab
        composeTestRule.onNodeWithTag("ic_simple_filters_toggle").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("ic_subtab_laptop_lookup").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("laptop_model_lookup_panel").assertIsDisplayed()

        // 2. Filter to Non-Intel ("Bgair Intel Chip") and search Apple M1 / Ryzen
        composeTestRule.onNodeWithTag("laptop_chip_filter_non_intel").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("laptop_model_search_input").performTextInput("M1")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("laptop_card_lap_mac_m1_air").assertIsDisplayed()
        assertEquals(
            0,
            composeTestRule.onAllNodesWithTag("laptop_card_lap_hp_840g3").fetchSemanticsNodes().size
        )

        // Clear search and test vintage Non-Intel Toshiba C655D + Ryzen Non-Intel HP model
        composeTestRule.onNodeWithTag("laptop_model_search_input").performTextClearance()
        composeTestRule.onNodeWithTag("laptop_model_search_input").performTextInput("C655D")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("laptop_card_lap_tosh_c655d_amd_old").assertIsDisplayed()

        composeTestRule.onNodeWithTag("laptop_model_search_input").performTextClearance()
        composeTestRule.onNodeWithTag("laptop_model_search_input").performTextInput("EliteBook 845")
        composeTestRule.waitForIdle()
        composeTestRule
            .onNodeWithTag("laptop_models_list")
            .performScrollToNode(hasTestTag("laptop_card_lap_hp_845g7"))
        composeTestRule.onNodeWithTag("laptop_card_lap_hp_845g7").assertIsDisplayed()

        // 3. Switch to Intel Chip filter and verify vintage D630 + EliteBook 840 G3 Intel card appear
        composeTestRule.onNodeWithTag("laptop_model_search_input").performTextClearance()
        composeTestRule.onNodeWithTag("laptop_chip_filter_intel").performClick()
        composeTestRule.onNodeWithTag("laptop_model_search_input").performTextInput("D630")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("laptop_card_lap_dell_d630_old").assertIsDisplayed()

        composeTestRule.onNodeWithTag("laptop_model_search_input").performTextClearance()
        composeTestRule.onNodeWithTag("laptop_model_search_input").performTextInput("840 G3")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("laptop_card_lap_hp_840g3").assertIsDisplayed()

        // 4. Add HP EliteBook 840 G3 Green IC board rate to Lot Calculator
        composeTestRule
            .onNodeWithTag("laptop_add_lot_lap_hp_840g3")
            .performScrollTo()
            .performClick()
        composeTestRule.waitForIdle()

        assertTrue(navigatedToCalculator)
        assertTrue(vm.lotItems.value.any { it.name.contains("Laptop Green IC", ignoreCase = true) })

        // 5. Also verify Decode IC jumps back to IC Decoder and loads internal IC part number
        composeTestRule
            .onNodeWithTag("laptop_decode_lap_hp_840g3")
            .performScrollTo()
            .performClick()
        composeTestRule.waitForIdle()
        assertEquals("W25Q128JVPIM", vm.icQuery.value)
        composeTestRule.onAllNodesWithText("W25Q128JVPIM").onFirst().assertIsDisplayed()
    }
}
