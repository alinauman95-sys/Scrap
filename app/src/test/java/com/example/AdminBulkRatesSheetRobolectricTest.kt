package com.example

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextReplacement
import com.example.data.repository.ScrapRepository
import com.example.ui.components.AdminBulkRatesSheetSection
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.ScrapViewModel
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h915dp")
class AdminBulkRatesSheetRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @After
    fun resetRates() {
        ScrapRepository.resetToDefaultRates(null)
    }

    @Test
    fun bulkRatesSheetFiltersEditsAndRevertsMultipleItemsOnSinglePage() {
        val vm = ScrapViewModel()
        val rates = vm.allRates.value
        val first = rates[0]
        val second = rates[1]

        composeTestRule.setContent {
            MyApplicationTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    AdminBulkRatesSheetSection(viewModel = vm)
                }
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("admin_bulk_rates_sheet").assertIsDisplayed()
        composeTestRule.onNodeWithTag("bulk_price_input_${first.id}").assertIsDisplayed()

        // Edit first item inline
        composeTestRule.onNodeWithTag("bulk_price_input_${first.id}")
            .performTextReplacement((first.pricePkr + 120.0).toInt().toString())
        composeTestRule.waitForIdle()

        // Scroll list to second item and edit it inline on the same page
        composeTestRule.onNodeWithTag("bulk_rates_list")
            .performScrollToNode(hasTestTag("bulk_price_input_${second.id}"))
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("bulk_price_input_${second.id}")
            .performTextReplacement((second.pricePkr + 80.0).toInt().toString())
        composeTestRule.waitForIdle()

        // Sticky Save All button appears for both edited items
        composeTestRule.onNodeWithTag("bulk_save_all_rates_btn").assertIsDisplayed()

        // Scroll back to first item and revert it individually
        composeTestRule.onNodeWithTag("bulk_rates_list")
            .performScrollToNode(hasTestTag("bulk_revert_${first.id}"))
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("bulk_revert_${first.id}").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("bulk_save_all_rates_btn").assertIsDisplayed()

        // Reset remaining edit cleanly
        composeTestRule.onNodeWithTag("bulk_reset_edits_btn").performClick()
        composeTestRule.waitForIdle()

        // Filter search finds a specific item cleanly
        composeTestRule.onNodeWithTag("bulk_rates_search_input")
            .performTextReplacement(second.name.take(8))
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("bulk_price_input_${second.id}").assertIsDisplayed()
    }
}
