package com.example

import android.content.Context
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import com.example.data.repository.ScrapRepository
import com.example.ui.screens.AdminCustomizationScreen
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
class AdminBoardYieldMapTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun adminBoardYieldMap_selectsHotspotsSwitchesProfileAndAddsToPosLot() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        ScrapRepository.resetToDefaultRates(context)
        val vm = ScrapViewModel()
        vm.loadLocalPreferences(context)

        composeTestRule.setContent {
            MaterialTheme {
                AdminCustomizationScreen(viewModel = vm)
            }
        }
        composeTestRule.waitForIdle()

        // Navigate to the Admin-only Board Map tab
        composeTestRule
            .onNodeWithTag("admin_tab_board_map")
            .performScrollTo()
            .performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("admin_board_yield_map_root").assertIsDisplayed()

        // Switch board profile to 4G eMCP Board
        composeTestRule.onNodeWithTag("board_profile_standard_4g").performClick()
        composeTestRule.waitForIdle()

        // Verify live 4G eMCP catalog rate link on Inspector card
        composeTestRule
            .onNodeWithTag("admin_board_yield_map_root")
            .performScrollToNode(hasTestTag("board_zone_inspector_card"))
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("128GB EMCP").assertIsDisplayed()

        // Scroll back to real PCB photograph (item index 1) and tap CPU/SoC hotspot directly
        composeTestRule
            .onNodeWithTag("admin_board_yield_map_root")
            .performScrollToIndex(1)
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("board_zone_cpu_soc").performClick()
        composeTestRule.waitForIdle()

        composeTestRule
            .onNodeWithTag("admin_board_yield_map_root")
            .performScrollToNode(hasTestTag("board_zone_inspector_card"))
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("SoC / CPU Processor").assertIsDisplayed()

        // Switch back to Storage Flash IC via dedicated zone pill bar (item index 2)
        composeTestRule
            .onNodeWithTag("admin_board_yield_map_root")
            .performScrollToIndex(2)
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("board_zone_pill_storage_ic").performClick()
        composeTestRule.waitForIdle()

        // Scroll directly to the inspector Add button and click it
        composeTestRule
            .onNodeWithTag("admin_board_yield_map_root")
            .performScrollToNode(hasTestTag("board_zone_inspector_card"))
        composeTestRule.waitForIdle()
        composeTestRule
            .onNodeWithTag("board_zone_add_lot")
            .performScrollTo()
            .performClick()
        composeTestRule.waitForIdle()

        assertTrue(vm.lotItems.value.isNotEmpty())
        assertEquals("128GB EMCP", vm.lotItems.value.first().name)
        assertEquals(5700.0, vm.lotItems.value.first().unitPricePkr, 0.01)
    }
}
