package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.AppReleaseCatalog
import com.example.data.model.LoyaltyTier
import com.example.data.model.MandiCity
import com.example.data.repository.PreferencesManager
import com.example.data.repository.ScrapRepository
import com.example.ui.screens.MalikIcScreen
import com.example.ui.screens.RatesScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.ScrapViewModel
import com.example.util.SellerPhotoQuoteHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h915dp")
class ReleaseAndCustomerFeaturesTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun sellerPhotoQuoteHelper_computesCityRates_clampsNonFinite_andSanitizesMessage() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        ScrapRepository.initLocal(ctx)
        val rates = ScrapRepository.getRatesForCity(MandiCity.PAKPATTAN)
        val preset = SellerPhotoQuoteHelper.lotPresets.first()

        // Valid calculation
        val validEst = SellerPhotoQuoteHelper.computeEstimate(
            preset = preset,
            quantity = 10.0,
            conditionMultiplier = 1.0,
            cityRates = rates
        )
        assertTrue(validEst.lowEstimatePkr > 0.0)
        assertTrue(validEst.highEstimatePkr >= validEst.lowEstimatePkr)

        // Adversarial NaN / Infinity qty bounds
        val safeEst = SellerPhotoQuoteHelper.computeEstimate(
            preset = preset,
            quantity = Double.NaN,
            conditionMultiplier = Double.POSITIVE_INFINITY,
            cityRates = rates
        )
        assertTrue(safeEst.midEstimatePkr.isFinite() && safeEst.midEstimatePkr > 0.0)

        val formatted = SellerPhotoQuoteHelper.formatInquiryMessage(
            sellerName = "Ali\u0000\nDealer",
            sellerPhone = "0300-1234567;tel:999",
            city = MandiCity.PAKPATTAN,
            preset = preset,
            quantity = 10.0,
            conditionLabel = "Full ICs Intact",
            estimate = validEst,
            loyaltyTier = LoyaltyTier.SILVER,
            notes = "Urgent\u0007 Biltee"
        )
        assertTrue(formatted.length <= 1950)
        assertFalse(formatted.contains("\u0000"))
        assertTrue(formatted.contains("Silver Partner"))
        assertTrue(formatted.contains("Pakpattan"))
    }

    @Test
    fun personalLoyaltyProgression_promotesFromStandardToSilverToGold() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val vm = ScrapViewModel()
        vm.loadLocalPreferences(ctx)

        val initialVol = PreferencesManager.getPersonalTradeVolumePkr(ctx)
        assertTrue(initialVol >= 0.0)

        // Record 60,000 PKR inquiry activity -> unlocks Silver Partner (+1.5%)
        vm.recordSellerPhotoQuoteActivity(ctx, 60_000.0)
        assertEquals(LoyaltyTier.SILVER, vm.personalLoyaltyStatus.value.tier)

        // Record another 150,000 PKR -> crosses 200k threshold -> unlocks Gold VIP (+3.0%)
        vm.recordSellerPhotoQuoteActivity(ctx, 150_000.0)
        assertEquals(LoyaltyTier.GOLD, vm.personalLoyaltyStatus.value.tier)
    }

    @Test
    fun ratesScreen_showsPersistentMandiBulletin_andOpensSellerPhotoQuoteDialog() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val vm = ScrapViewModel()
        vm.loadLocalPreferences(ctx)

        composeTestRule.setContent {
            MyApplicationTheme(darkTheme = false) {
                RatesScreen(
                    viewModel = vm,
                    onNavigateToCalculator = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        // Expand "More" tools in Simple Customer View to verify all advanced tools remain reachable
        composeTestRule.onNodeWithTag("rates_more_tools_toggle").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        // Persistent Mandi Bulletin CTA + dismiss button visible
        composeTestRule.onNodeWithTag("broadcast_announcement_banner").assertIsDisplayed()
        composeTestRule.onNodeWithTag("bulletin_whatsapp_cta").assertIsDisplayed()

        // Open Seller Photo + Instant Quote dialog from quick chip
        composeTestRule.onNodeWithTag("open_seller_photo_quote_button").performScrollTo().assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("seller_quote_pick_photo_box").assertIsDisplayed()
        composeTestRule.onNodeWithTag("seller_quote_estimate_card").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("seller_quote_qty_input").performScrollTo().performTextReplacement("15")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("seller_quote_share_whatsapp_button").assertIsDisplayed()
    }

    @Test
    fun malikIcScreen_showsVipLoyaltyCardAndSellPhotoButton_andCatalogAtV28() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val vm = ScrapViewModel()
        vm.loadLocalPreferences(ctx)

        assertEquals(9, AppReleaseCatalog.latestRelease().versionCode)
        assertEquals("3.1", AppReleaseCatalog.latestRelease().versionName)

        composeTestRule.setContent {
            MyApplicationTheme(darkTheme = false) {
                MalikIcScreen(viewModel = vm)
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("malik_ic_sell_lot_button").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("customer_vip_loyalty_card").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("vip_card_claim_whatsapp_button").performScrollTo().assertIsDisplayed()
    }
}
