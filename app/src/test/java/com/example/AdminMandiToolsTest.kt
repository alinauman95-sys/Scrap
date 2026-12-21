package com.example

import android.content.Context
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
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
class AdminMandiToolsTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun adminSettingsLauncher_andAllSixOfflineToolsWorkEndToEnd() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        ScrapRepository.resetToDefaultRates(context)
        val vm = ScrapViewModel()
        vm.loadLocalPreferences(context)
        vm.setAdminModeForTest(true)

        composeTestRule.setContent {
            MaterialTheme {
                AdminCustomizationScreen(viewModel = vm)
            }
        }
        composeTestRule.waitForIdle()

        // 1. Open Admin Settings tab & verify All-in-One 6-Tool Quick Launcher + Stealth Switch
        composeTestRule
            .onNodeWithTag("admin_tab_settings")
            .performScrollTo()
            .performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("admin_settings_stealth_switch").assertIsDisplayed()
        composeTestRule.onNodeWithTag("admin_settings_open_tool_sample_lot").assertIsDisplayed()

        // 2. Click Sample Lot quick-launcher inside Admin Settings -> jumps to PRO_TOOLS
        composeTestRule.onNodeWithTag("admin_settings_open_tool_sample_lot").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("admin_mandi_tools_root").assertIsDisplayed()
        composeTestRule.onNodeWithTag("sample_lot_tool_card").assertIsDisplayed()

        // Push Mixed Bori Sample Bid to POS Lot
        composeTestRule.onNodeWithTag("sample_lot_add_btn").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertTrue(vm.lotItems.value.any { it.name.contains("Mixed Bori Bid") })

        // 3. Switch to Stealth Margin pill & toggle stealth ON
        composeTestRule
            .onNodeWithTag("admin_tool_pill_stealth")
            .performScrollTo()
            .performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("stealth_tool_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("stealth_mode_switch").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertTrue(vm.isStealthModeEnabled.value)

        // 4. Switch to Laptop Grader pill & push all laptop parts to POS Lot
        composeTestRule
            .onNodeWithTag("admin_tool_pill_laptop_bundle")
            .performScrollTo()
            .performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("laptop_bundle_tool_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("laptop_bundle_add_lot_btn").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertTrue(vm.lotItems.value.any { it.name == "Laptop Green IC" })

        // 5. Switch to Khata PDF pill
        composeTestRule
            .onNodeWithTag("admin_tool_pill_khata_ledger")
            .performScrollTo()
            .performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("khata_statement_tool_card").assertIsDisplayed()

        // 6. Switch to Fraud Guide pill
        composeTestRule
            .onNodeWithTag("admin_tool_pill_fraud_guide")
            .performScrollTo()
            .performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("fraud_checklist_tool_card").assertIsDisplayed()

        // 7. Switch to Gold/Copper Hold Advisor pill
        composeTestRule
            .onNodeWithTag("admin_tool_pill_gold_copper")
            .performScrollTo()
            .performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("gold_copper_tool_card").assertIsDisplayed()

        // Ensure Stealth cleanly resets when Admin locks out
        vm.setAdminModeForTest(false)
        assertEquals(false, vm.isStealthModeEnabled.value)
    }
}
