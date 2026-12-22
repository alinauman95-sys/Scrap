package com.example

import android.content.Context
import android.graphics.Bitmap
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.example.data.repository.IcScannerEngine
import com.example.data.repository.ScrapRepository
import com.example.ui.screens.AdminCustomizationScreen
import com.example.ui.screens.IcCheckerScreen
import com.example.ui.viewmodel.ScrapViewModel
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class WhatsAppBubbleScanTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun cropMiddleWhatsAppRegion_trimsStatusAndNavBarsForPortraitScreenshots() {
        val portrait = Bitmap.createBitmap(1080, 2400, Bitmap.Config.ARGB_8888)
        val cropped = IcScannerEngine.cropMiddleWhatsAppRegion(portrait)
        assertTrue(cropped.width == 1080)
        assertTrue(cropped.height in 1900..2100)
        if (!portrait.isRecycled) portrait.recycle()
        if (!cropped.isRecycled) cropped.recycle()

        val small = Bitmap.createBitmap(400, 300, Bitmap.Config.ARGB_8888)
        val unchanged = IcScannerEngine.cropMiddleWhatsAppRegion(small)
        assertTrue(unchanged.width == 400 && unchanged.height == 300)
        if (!small.isRecycled) small.recycle()
    }

    @Test
    fun icCheckerScreen_showsWhatsAppFloatingBubbleButton() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val vm = ScrapViewModel()
        vm.loadLocalPreferences(context)
        vm.setAdminModeForTest(true)

        composeTestRule.setContent {
            MaterialTheme {
                IcCheckerScreen(
                    viewModel = vm,
                    onNavigateToCalculator = {}
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("whatsapp_bubble_scan_btn").assertIsDisplayed()
    }

    @Test
    fun adminSettings_showsWhatsAppFloatingBubbleLauncher() {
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
        composeTestRule.onNodeWithTag("admin_tab_settings").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("admin_settings_wa_bubble_btn").performScrollTo().assertIsDisplayed()
    }
}
