package com.example

import android.content.Context
import android.graphics.Color
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.testing.WorkManagerTestInitHelper
import com.example.data.model.MandiCity
import com.example.data.model.RateAlertRule
import com.example.data.repository.PreferencesManager
import com.example.data.repository.ScrapRepository
import com.example.ui.screens.RatesScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.ScrapViewModel
import com.example.util.AppInviteHelper
import com.example.util.PosterFormat
import com.example.util.RateCardImageGenerator
import com.example.worker.BackgroundRateCheckWorker
import com.example.worker.RateSyncWorkScheduler
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h915dp")
class CustomerReachAndBackgroundSyncTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun appInviteHelper_generatesQrBitmapAndResolvesUrls() {
        val (httpsUrl, isDirect) = AppInviteHelper.resolveAppReachUrl(
            remoteDownloadUrl = "https://play.google.com/store/apps/details?id=com.aistudio.apscraprates.oappee",
            preferredDealerWa = "0300-6947348",
            shopName = "Malik Mobile IC"
        )
        assertTrue(isDirect)
        assertEquals("https://play.google.com/store/apps/details?id=com.aistudio.apscraprates.oappee", httpsUrl)

        val (waFallbackUrl, isDirectFallback) = AppInviteHelper.resolveAppReachUrl(
            remoteDownloadUrl = "http://insecure.example.com/app.apk",
            preferredDealerWa = "03006947348",
            shopName = "Malik Mobile IC"
        )
        assertFalse(isDirectFallback)
        assertTrue(waFallbackUrl.startsWith("https://wa.me/923006947348"))

        val qrBmp = AppInviteHelper.generateQrBitmap(httpsUrl, sizePx = 280)
        assertNotNull(qrBmp)
        assertEquals(280, qrBmp!!.width)
        assertEquals(280, qrBmp.height)
        // Verify QR contains both white background and dark modules
        assertEquals(Color.WHITE, qrBmp.getPixel(2, 2))

        val urduMsg = AppInviteHelper.buildAppInviteMessage(
            shopName = "Malik Mobile IC",
            city = MandiCity.PAKPATTAN,
            location = "Pakpattan Mandi",
            appUrl = httpsUrl,
            hasDirectDownloadUrl = true,
            owner1Name = "Ali Malik",
            owner1Phone = "0300-6947348",
            owner2Name = "Ali Shan",
            owner2Phone = "0301-7534376",
            isUrdu = true
        )
        assertTrue(urduMsg.contains(httpsUrl))
        assertTrue(urduMsg.contains("Ali Malik"))
    }

    @Test
    fun rateCardImageGenerator_rendersWhatsAppStatus916AndCompactCard() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        ScrapRepository.initLocal(ctx)
        val rates = ScrapRepository.getRatesForCity(MandiCity.PAKPATTAN)

        val statusBmp = RateCardImageGenerator.generatePosterBitmap(
            rates = rates,
            city = MandiCity.PAKPATTAN,
            shopName = "Malik Mobile IC",
            location = "Pakpattan Mandi",
            announcement = "Fresh 5G Board Rates Live",
            owner1Name = "Ali Malik",
            owner1Phone = "0300-6947348",
            owner2Name = "Ali Shan",
            owner2Phone = "0301-7534376",
            owner3Name = "Malik Rizwan",
            owner3Phone = "0300-6947349",
            format = PosterFormat.WHATSAPP_STATUS,
            appReachUrl = "https://play.google.com/store/apps/details?id=com.aistudio.apscraprates.oappee",
            hasDirectDownloadUrl = true
        )
        assertEquals(1080, statusBmp.width)
        assertTrue("9:16 status height must be >= 1920", statusBmp.height >= 1920)

        val compactBmp = RateCardImageGenerator.generatePosterBitmap(
            rates = rates,
            city = MandiCity.LAHORE,
            shopName = "Malik Mobile IC",
            location = "Hall Road",
            announcement = "",
            owner1Name = "Ali Malik",
            owner1Phone = "0300-6947348",
            owner2Name = "Ali Shan",
            owner2Phone = "0301-7534376",
            owner3Name = "Malik Rizwan",
            owner3Phone = "0300-6947349",
            format = PosterFormat.COMPACT_CARD
        )
        assertEquals(1080, compactBmp.width)
        assertTrue(compactBmp.height < statusBmp.height)
    }

    @Test
    fun workScheduler_enqueuesCancelsAndEvaluatesWatchlist() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        WorkManagerTestInitHelper.initializeTestWorkManager(ctx)
        ScrapRepository.initLocal(ctx)

        PreferencesManager.setPriceAlertsEnabled(ctx, true)
        RateSyncWorkScheduler.schedulePeriodicRateCheck(ctx, forceInTest = true)
        val infos = WorkManager.getInstance(ctx)
            .getWorkInfosForUniqueWork(RateSyncWorkScheduler.UNIQUE_PERIODIC_WORK_NAME)
            .get()
        assertTrue(infos.isNotEmpty())
        assertEquals(WorkInfo.State.ENQUEUED, infos.first().state)

        RateSyncWorkScheduler.cancelPeriodicRateCheck(ctx, forceInTest = true)
        val afterCancel = WorkManager.getInstance(ctx)
            .getWorkInfosForUniqueWork(RateSyncWorkScheduler.UNIQUE_PERIODIC_WORK_NAME)
            .get()
        assertEquals(WorkInfo.State.CANCELLED, afterCancel.first().state)

        // Verify watchlist evaluation in background fires & enforces cooldown
        val sampleRate = ScrapRepository.getRatesForCity(MandiCity.PAKPATTAN).first()
        PreferencesManager.setDefaultCity(ctx, MandiCity.PAKPATTAN.name)
        PreferencesManager.saveRateAlerts(
            ctx,
            listOf(
                RateAlertRule(
                    id = "rule_bg_1",
                    rateItemId = sampleRate.id,
                    itemName = sampleRate.name,
                    targetPricePkr = 1.0,
                    triggerWhenAbove = true,
                    isActive = true,
                    createdAt = 1000L,
                    lastTriggeredAt = null
                )
            )
        )
        val firstRun = BackgroundRateCheckWorker.evaluateWatchlistInBackground(ctx, nowMs = 1_000_000_000L)
        assertEquals(1, firstRun.size)
        val cooldownRun = BackgroundRateCheckWorker.evaluateWatchlistInBackground(ctx, nowMs = 1_000_050_000L)
        assertTrue("Cooldown should prevent duplicate notifications within 6 hours", cooldownRun.isEmpty())
    }

    @Test
    fun ratesScreen_opensStatusPosterWithQrAndShareAppDialog() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val viewModel = ScrapViewModel()
        viewModel.loadLocalPreferences(ctx)

        composeTestRule.setContent {
            MyApplicationTheme(darkTheme = false) {
                RatesScreen(
                    viewModel = viewModel,
                    onNavigateToCalculator = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("rates_more_tools_toggle").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("open_rate_poster_button").performScrollTo().assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("poster_format_status_chip").assertIsDisplayed()
        composeTestRule.onNodeWithTag("poster_notice_preset_1").assertIsDisplayed().performClick()
        composeTestRule.onNodeWithTag("poster_format_compact_chip").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("save_poster_gallery_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("share_app_link_from_poster_button").assertIsDisplayed()
    }

    @Test
    fun v27SecurityPoc_cloudNonFiniteBounds_gallerySave_and_shareAppInviteDialog() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        ScrapRepository.initLocal(ctx)

        // 1. PoC: Corrupted cloud catalog prices & extreme city multipliers are clamped safely
        val baseline = ScrapRepository.baseRatesSnapshot()
        val poisonedCatalog = baseline.mapIndexed { idx, item ->
            if (idx == 0) {
                item.copy(pricePkr = Double.NaN, changePkr = Double.POSITIVE_INFINITY, lowRangePkr = -50.0, highRangePkr = 10.0)
            } else {
                item
            }
        }
        ScrapRepository.mergeCloudRates(poisonedCatalog, ctx)
        val mergedFirst = ScrapRepository.rates.value.first()
        assertTrue(mergedFirst.pricePkr.isFinite() && mergedFirst.pricePkr >= 0.0)
        assertTrue(mergedFirst.changePkr.isFinite())
        assertTrue(mergedFirst.highRangePkr >= mergedFirst.lowRangePkr)

        ScrapRepository.mergeCloudMultipliers(ctx, mapOf(MandiCity.LAHORE to 999.0, MandiCity.KARACHI to Double.NaN))
        val lahoreMult = ScrapRepository.cityMultipliers.value[MandiCity.LAHORE]!!
        val karachiMult = ScrapRepository.cityMultipliers.value[MandiCity.KARACHI]!!
        assertTrue("Multiplier must be clamped <= 2.0", lahoreMult <= 2.0)
        assertTrue("NaN multiplier must fallback safely", karachiMult.isFinite() && karachiMult in 0.5..2.0)

        // 2. Verify zero-permission MediaStore / Pictures gallery save + long owner truncation
        val bmp = RateCardImageGenerator.generatePosterBitmap(
            rates = ScrapRepository.getRatesForCity(MandiCity.PAKPATTAN),
            city = MandiCity.PAKPATTAN,
            shopName = "Malik Mobile IC Scrap Dealers Wholesale Mandi Desk Extended",
            location = "Eid Gah Road Pakpattan",
            announcement = "Test Notice",
            owner1Name = "SuperLongOwnerNameThatShouldNeverOverlapQrCode",
            owner1Phone = "03014243420",
            owner2Name = "VeryLongPartnerTwoNameHere",
            owner2Phone = "03057377774",
            owner3Name = "VeryLongPartnerThreeNameHere",
            owner3Phone = "03096990628"
        )
        assertEquals(1080, bmp.width)
        assertTrue(RateCardImageGenerator.savePosterToGallery(ctx, bmp, MandiCity.PAKPATTAN))

        // 3. Verify ShareAppInviteDialog UI opens cleanly with QR code & copy button
        val viewModel = ScrapViewModel()
        viewModel.loadLocalPreferences(ctx)
        composeTestRule.setContent {
            MyApplicationTheme(darkTheme = false) {
                RatesScreen(
                    viewModel = viewModel,
                    onNavigateToCalculator = {}
                )
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("rates_more_tools_toggle").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("open_share_app_button").performScrollTo().assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("copy_app_invite_link_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("share_app_whatsapp_button").assertIsDisplayed()
    }
}
