package com.example

import android.content.Context
import android.content.Intent
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import com.example.ui.QuickIcSearchActivity
import com.example.ui.WhatsAppScanPermissionActivity
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h891dp")
class WhatsAppBubbleActivitiesTest {

    @get:Rule
    val composeTestRule = createEmptyComposeRule()

    @Test
    fun permissionActivity_rendersOverlayPermissionCard() {
        ActivityScenario.launch(WhatsAppScanPermissionActivity::class.java).use {
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("whatsapp_bubble_permission_card", useUnmergedTree = true).assertIsDisplayed()
            composeTestRule.onNodeWithTag("whatsapp_bubble_grant_btn", useUnmergedTree = true).assertIsDisplayed()
        }
    }

    @Test
    fun quickIcSearchActivity_handlesSharedTextFromWhatsApp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val intent = Intent(context, QuickIcSearchActivity::class.java).apply {
            action = Intent.ACTION_SEND
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, "KMQE10013M-B318")
        }
        ActivityScenario.launch<QuickIcSearchActivity>(intent).use {
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("quick_popup_ic_input")
                .assertIsDisplayed()
                .assertTextContains("KMQE10013M-B318", substring = true)
            composeTestRule.onNodeWithTag("quick_popup_result_card", useUnmergedTree = true)
                .performScrollTo()
                .assertIsDisplayed()
            composeTestRule.onNodeWithTag("quick_popup_copy_btn", useUnmergedTree = true)
                .performScrollTo()
                .assertIsDisplayed()
        }
    }
}
