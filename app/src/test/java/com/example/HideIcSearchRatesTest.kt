package com.example

import android.app.Application
import androidx.compose.material3.Surface
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.RemoteAppReleaseConfig
import com.example.data.repository.IcDecoderEngine
import com.example.data.repository.PreferencesManager
import com.example.data.repository.ScrapRepository
import com.example.ui.components.SettingsBottomSheet
import com.example.ui.screens.IcCheckerScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.ScrapViewModel
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h915dp")
class HideIcSearchRatesTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var app: Application

    @Before
    fun setUp() {
        app = ApplicationProvider.getApplicationContext()
        ScrapRepository.initLocal(app)
        IcDecoderEngine.initFromAssets(app)
        PreferencesManager.setHideIcSearchRates(app, false)
        PreferencesManager.setHideIcSearchRatesForCustomers(app, true)
        ScrapRepository.mergeRemoteReleaseConfig(app, RemoteAppReleaseConfig(hideIcSearchRatesForCustomers = true))
        PreferencesManager.setAppLanguage(app, "en")
    }

    @Test
    fun preferences_defaultsLocalFalse_andRemoteCustomerHideTrue_survivesReleaseClear() {
        assertFalse(PreferencesManager.isHideIcSearchRates(app))
        assertTrue(PreferencesManager.isHideIcSearchRatesForCustomers(app))

        PreferencesManager.setHideIcSearchRatesForCustomers(app, false)
        PreferencesManager.clearRemoteReleaseConfig(app)
        assertFalse(PreferencesManager.isHideIcSearchRatesForCustomers(app))

        PreferencesManager.setHideIcSearchRates(app, true)
        assertTrue(PreferencesManager.isHideIcSearchRates(app))
    }

    @Test
    fun settingsSwitch_lockedWhenAdminHidesForCustomers_andUnlocksWhenAdminAllows() {
        val vm = ScrapViewModel()
        vm.loadLocalPreferences(app)

        composeTestRule.setContent {
            MyApplicationTheme {
                Surface {
                    SettingsBottomSheet(viewModel = vm)
                }
            }
        }

        val toggle = composeTestRule.onNodeWithTag("settings_switch_hide_ic_search_rates")
        toggle.performScrollTo()
        toggle.assertIsDisplayed()
        toggle.assertIsOn()
        toggle.assertIsNotEnabled()
        composeTestRule.onNodeWithText("Currently hidden by Admin for all customers", substring = true).assertIsDisplayed()

        // Admin turns global customer hide OFF -> customer local toggle unlocks
        ScrapRepository.mergeRemoteReleaseConfig(app, RemoteAppReleaseConfig(hideIcSearchRatesForCustomers = false))
        composeTestRule.waitForIdle()

        toggle.assertIsOff()
        toggle.performClick()
        composeTestRule.waitForIdle()

        assertTrue(vm.hideIcSearchRates.value)
        assertTrue(PreferencesManager.isHideIcSearchRates(app))
        toggle.assertIsOn()
    }

    @Test
    fun icCheckerScreen_hidesForCustomersByDefault_andRespectsAdminToggle() {
        val vm = ScrapViewModel()
        vm.loadLocalPreferences(app)
        vm.performIcSearch("KMQE10013M-B318")

        composeTestRule.setContent {
            MyApplicationTheme {
                Surface {
                    IcCheckerScreen(
                        viewModel = vm,
                        onNavigateToCalculator = {}
                    )
                }
            }
        }

        composeTestRule.waitForIdle()
        // Default remote customer flag = true -> hidden for customers right now
        assertTrue(
            "Expected PKR rates hidden for customers by default",
            composeTestRule.onAllNodesWithText("Rs. ", substring = true).fetchSemanticsNodes().isEmpty()
        )
        assertTrue(
            "Expected IC part number to remain visible when rates are hidden",
            composeTestRule.onAllNodesWithText("KMQE10013M-B318", substring = true).fetchSemanticsNodes().isNotEmpty()
        )

        // Admin enables rates for all customers -> visible immediately
        ScrapRepository.mergeRemoteReleaseConfig(app, RemoteAppReleaseConfig(hideIcSearchRatesForCustomers = false))
        composeTestRule.waitForIdle()
        assertTrue(
            "Expected PKR rate visible after Admin turns global hide OFF",
            composeTestRule.onAllNodesWithText("Rs. 500", substring = true).fetchSemanticsNodes().isNotEmpty()
        )

        // Customer locally enables Hide Rates -> hidden again
        vm.setHideIcSearchRates(true, app)
        composeTestRule.waitForIdle()
        assertTrue(
            "Expected PKR rates hidden when local Hide Rates is ON",
            composeTestRule.onAllNodesWithText("Rs. ", substring = true).fetchSemanticsNodes().isEmpty()
        )
    }
}
