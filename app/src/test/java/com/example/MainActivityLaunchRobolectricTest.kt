package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import com.example.data.model.RemoteAppReleaseConfig
import com.example.data.repository.ScrapRepository
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h915dp")
class MainActivityLaunchRobolectricTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    @After
    fun cleanUpRemoteReleaseState() {
        ScrapRepository.mergeRemoteReleaseConfig(null, null)
    }

    @Test
    fun mainActivityLaunchesAndNavigatesAllCustomerTabsCleanly() {
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("header_settings_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("nav_rates").assertIsDisplayed()
        composeTestRule.onNodeWithTag("rates_search_input").assertIsDisplayed()

        // Toggle Day/Night & Urdu language from header
        composeTestRule.onNodeWithTag("header_day_night_toggle").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("header_language_toggle").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("header_day_night_toggle").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("header_language_toggle").performClick()
        composeTestRule.waitForIdle()

        // Interact with Rates filters & Favorites
        composeTestRule.onNodeWithTag("category_pill_mobiles").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("category_pill_all").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("favorites_filter_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("favorites_filter_button").performClick()
        composeTestRule.waitForIdle()

        // Navigate across all bottom nav tabs and cloud rates shortcut
        composeTestRule.onNodeWithTag("nav_trends").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("trends_screen_scroll").assertIsDisplayed()

        composeTestRule.onNodeWithTag("nav_ic_checker").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("ic_input_field").assertIsDisplayed()
        composeTestRule.onNodeWithTag("ic_input_field").performTextInput("KMQE")
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("nav_calculator_fab").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("customer_selector_button").assertIsDisplayed()

        composeTestRule.onNodeWithTag("nav_malik_ic").performClick()
        composeTestRule.waitForIdle()

        // Turn off Simple View in Settings to verify Full Mode header shortcuts remain accessible
        composeTestRule.onNodeWithTag("header_settings_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("settings_switch_simple_mode").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("settings_close_button").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("header_cloud_rates_button").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("nav_rates").performClick()
        composeTestRule.waitForIdle()

        // 1-Tap Instant POS Quick Toggle in Header opens Billing POS & toggles back
        composeTestRule.onNodeWithTag("header_pos_quick_toggle").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("pos_quick_search_input").assertIsDisplayed()
        composeTestRule.onNodeWithTag("header_pos_quick_toggle").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("rates_search_input").assertIsDisplayed()

        // Open Settings bottom sheet, test What's New dialog & return cleanly to Rates
        composeTestRule.onNodeWithTag("header_settings_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("settings_bottom_sheet").assertIsDisplayed()
        composeTestRule.onNodeWithTag("settings_whats_new_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("changelog_got_it_button").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("rates_search_input").assertIsDisplayed()
    }

    @Test
    fun mainActivityOpensAdminAuthDialogWithoutCrash() {
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("header_brand_logo").performTouchInput { longClick() }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("admin_auth_dialog").assertIsDisplayed()
        composeTestRule.onNodeWithTag("admin_auth_close_button").performClick()
        composeTestRule.waitForIdle()
    }

    @Test
    fun remoteUpdateBannerAndDialogAppearWhenNewerRemoteVersionPublished() {
        composeTestRule.waitForIdle()
        composeTestRule.runOnUiThread {
            ScrapRepository.mergeRemoteReleaseConfig(
                null,
                RemoteAppReleaseConfig(
                    latestVersionCode = BuildConfig.VERSION_CODE + 1,
                    latestVersionName = "3.0",
                    updateMessage = "New live Mandi rates and bug fixes available.",
                    updateDownloadUrl = "",
                    isForceUpdate = false
                )
            )
        }
        composeTestRule.waitForIdle()
        composeTestRule.mainClock.advanceTimeBy(350)
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("remote_update_available_banner").assertIsDisplayed()
        composeTestRule.onNodeWithTag("open_remote_update_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("remote_update_dialog_btn").assertIsDisplayed()
        composeTestRule.onNodeWithTag("remote_update_later_btn").performClick()
        composeTestRule.waitForIdle()
    }

    @Test
    fun mainActivityTogglesThemeAndLanguageWithoutCrash() {
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("header_settings_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("settings_bottom_sheet").assertIsDisplayed()
        composeTestRule.onNodeWithTag("day_night_night_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("lang_choice_urdu").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("lang_choice_english").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("day_night_day_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("settings_close_button").performClick()
        composeTestRule.waitForIdle()
    }
}
