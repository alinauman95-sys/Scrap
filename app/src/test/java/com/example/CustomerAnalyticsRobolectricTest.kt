package com.example

import android.content.Context
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import com.example.data.repository.CustomerAnalyticsManager
import com.example.data.repository.CustomerTargetedOffer
import com.example.data.repository.CustomerTargetedOffersManager
import com.example.data.repository.LeadPriorityTier
import com.example.data.repository.LiveCustomerFilter
import com.example.data.repository.LiveCustomerSortOrder
import com.example.data.repository.PreferencesManager
import com.example.ui.screens.AdminCustomerAnalyticsSection
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.ScrapViewModel
import com.example.util.RateAlertNotifier
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h915dp")
class CustomerAnalyticsRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun deviceIdAndNotificationPrefsPersistReliably() {
        val context = ApplicationProvider.getApplicationContext<Context>()

        val id1 = PreferencesManager.getOrCreateDeviceId(context)
        val id2 = PreferencesManager.getOrCreateDeviceId(context)
        assertEquals(id1, id2)
        assertTrue(id1.length >= 12)

        assertFalse(PreferencesManager.hasAskedNotificationPermission(context))
        PreferencesManager.setHasAskedNotificationPermission(context, true)
        assertTrue(PreferencesManager.hasAskedNotificationPermission(context))

        PreferencesManager.setLastNotificationAt(context, 1_750_000_000_000L)
        assertEquals(1_750_000_000_000L, PreferencesManager.getLastNotificationAt(context))

        PreferencesManager.setLastNotifiedAnnouncement(context, "New 5G board rate Rs. 950")
        assertEquals("New 5G board rate Rs. 950", PreferencesManager.getLastNotifiedAnnouncement(context))
    }

    @Test
    fun rateAlertNotifierChecksInAppSwitchAndPermissionState() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        PreferencesManager.setPriceAlertsEnabled(context, false)
        assertFalse(RateAlertNotifier.areAlertsActiveForDevice(context))

        PreferencesManager.setPriceAlertsEnabled(context, true)
        // Robolectric SDK 34 defaults to POST_NOTIFICATIONS denied unless granted
        assertEquals(
            RateAlertNotifier.hasNotificationPermission(context),
            RateAlertNotifier.areAlertsActiveForDevice(context)
        )
    }

    @Test
    fun aggregateInstallations_countsGuestSignedInOnlineAndNotificationMetrics() {
        val nowMs = 1_760_000_000_000L
        val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date(nowMs))

        val docs = listOf(
            // 1. Live guest customer with notifications active + delivered alert
            CustomerAnalyticsManager.RawInstallationDoc(
                docId = "dev_guest_live_001",
                userId = "guest_dev_guest_live_001",
                deviceModel = "Samsung SM-A546E",
                city = "Pakpattan",
                networkInfo = "Jazz 4G/5G",
                customerPhone = "03001234567",
                customerName = "Bilal Mobile",
                lastActiveAt = nowMs - 60_000L, // 1 min ago -> online
                lastActiveDate = todayStr,
                appVersion = "2.5",
                language = "ur",
                notificationsEnabled = true,
                notificationPermissionGranted = true,
                alertsSwitchEnabled = true,
                lastNotificationAt = nowMs - 120_000L,
                firstSeenAt = nowMs - 30 * 60_000L,
                sessionCount = 3,
                quotesCount = 2,
                lastQuoteTotalPkr = 14_500.0,
                lastSearchedIc = "KM3V6001CM"
            ),
            // 2. Live guest customer with OS notifications blocked + enum city casing "LAHORE"
            CustomerAnalyticsManager.RawInstallationDoc(
                docId = "dev_guest_blocked_002",
                userId = "guest_dev_guest_blocked_002",
                deviceModel = "Infinix Note 30",
                city = "LAHORE",
                networkInfo = "Wi-Fi Internet",
                customerPhone = "",
                customerName = "",
                lastActiveAt = nowMs - 3 * 60_000L, // 3 min ago -> online
                lastActiveDate = todayStr,
                appVersion = "2.5",
                language = "en",
                notificationsEnabled = false,
                notificationPermissionGranted = false,
                alertsSwitchEnabled = true,
                lastNotificationAt = 0L,
                firstSeenAt = nowMs - 10 * 60_000L,
                sessionCount = 1
            ),
            // 3. Offline signed-in device active earlier today with notifications ON + delivered
            CustomerAnalyticsManager.RawInstallationDoc(
                docId = "dev_signed_in_003",
                userId = "admin-uid-xyz",
                deviceModel = "Xiaomi Redmi Note 13",
                city = "Karachi",
                networkInfo = "Zong 4G/5G",
                customerPhone = "03129876543",
                customerName = "Malik Trader",
                lastActiveAt = nowMs - 20 * 60_000L, // 20 min ago -> offline
                lastActiveDate = todayStr,
                appVersion = "2.5",
                language = "ur",
                notificationsEnabled = true,
                notificationPermissionGranted = true,
                alertsSwitchEnabled = true,
                lastNotificationAt = nowMs - 3_600_000L,
                firstSeenAt = nowMs - 10 * 24 * 60 * 60_000L,
                sessionCount = 5,
                quotesCount = 1,
                lastQuoteTotalPkr = 3_200.0,
                adminTag = "VIP Dealer"
            ),
            // 4. Older install from yesterday with in-app switch turned off + PAKPATTAN enum casing
            CustomerAnalyticsManager.RawInstallationDoc(
                docId = "dev_guest_old_004",
                userId = "guest_dev_guest_old_004",
                deviceModel = "Tecno Camon 20",
                city = "PAKPATTAN",
                networkInfo = "Telenor 4G/5G",
                customerPhone = "",
                customerName = "",
                lastActiveAt = nowMs - 2 * 24 * 60 * 60_000L, // 2 days ago
                lastActiveDate = "2020-01-01",
                appVersion = "2.4",
                language = "en",
                notificationsEnabled = false,
                notificationPermissionGranted = true,
                alertsSwitchEnabled = false,
                lastNotificationAt = 0L,
                firstSeenAt = nowMs - 5 * 24 * 60 * 60_000L,
                sessionCount = 1
            )
        )

        val result = CustomerAnalyticsManager.aggregateInstallations(docs, nowMs)

        assertEquals(4, result.totalInstalledUsers)
        assertEquals(2, result.onlineUsersNow)
        assertEquals(3, result.activeToday)
        assertEquals(2, result.registeredDealersCount)
        assertEquals(2, result.notificationsEnabledCount)
        assertEquals(2, result.notificationsBlockedCount)
        assertEquals(2, result.notificationsDeliveredCount)
        // Canonical city merging: "Pakpattan" + "PAKPATTAN" -> "Pakpattan" (2), "LAHORE" -> "Lahore" (1)
        assertEquals(2, result.cityBreakdown["Pakpattan"])
        assertEquals(1, result.cityBreakdown["Lahore"])
        assertEquals(1, result.networkBreakdown["Jazz"])
        assertEquals(1, result.networkBreakdown["Wi-Fi"])

        // New CRM Pipeline & Retention KPIs
        assertEquals(2, result.newTodayCount)
        assertEquals(2, result.repeatUsersCount)
        assertEquals(1, result.uncontactedHotLeadsCount) // Bilal Mobile has no adminTag & no directOfferActive
        assertEquals(17_700.0, result.totalPipelinePkr, 0.01)

        // Online devices should sort before offline devices
        assertTrue(result.recentDevices[0].isOnline)
        assertTrue(result.recentDevices[1].isOnline)
        assertFalse(result.recentDevices[2].isOnline)

        // Lead tiers & scoring
        val hotLead = result.recentDevices.first { it.deviceId == "dev_guest_live_001" }
        assertEquals(LeadPriorityTier.HOT_LEAD, hotLead.leadTier)
        assertTrue(hotLead.leadScore >= 70)

        // Guest vs Signed-In flags
        assertTrue(hotLead.isGuestDevice)
        assertFalse(result.recentDevices.first { it.deviceId == "dev_signed_in_003" }.isGuestDevice)
    }

    @Test
    fun aggregateInstallations_doesNotTruncateOver250DevicesAndSupportsNewFiltersAndSorting() {
        val nowMs = 1_760_000_000_000L
        val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date(nowMs))

        val manyDocs = (1..275).map { idx ->
            CustomerAnalyticsManager.RawInstallationDoc(
                docId = "dev_scale_$idx",
                userId = "guest_scale_$idx",
                deviceModel = "Device #$idx",
                city = if (idx % 2 == 0) "LAHORE" else "Pakpattan",
                networkInfo = "Jazz 4G/5G",
                customerPhone = if (idx == 20) "03005551234" else "",
                customerName = if (idx == 20) "Big Lot Dealer" else "",
                lastActiveAt = nowMs - idx * 60_000L,
                serverUpdatedAtMs = if (idx == 5) nowMs - 60_000L else 0L, // skew test on #5
                lastActiveDate = todayStr,
                appVersion = if (idx == 270) "1.9" else "2.9",
                language = "ur",
                notificationsEnabled = true,
                notificationPermissionGranted = true,
                alertsSwitchEnabled = true,
                lastNotificationAt = 0L,
                firstSeenAt = if (idx <= 3) nowMs - 10_000L else nowMs - 5 * 24 * 60 * 60_000L,
                sessionCount = if (idx == 10) 6 else 1,
                quotesCount = if (idx == 20) 2 else 0,
                lastQuoteTotalPkr = if (idx == 20) 25_000.0 else 0.0
            )
        }

        val aggregated = CustomerAnalyticsManager.aggregateInstallations(
            docs = manyDocs,
            nowMs = nowMs,
            latestVersionName = "2.9"
        )
        assertEquals(275, aggregated.recentDevices.size)
        assertEquals(1, aggregated.clockSkewDevicesCount)
        assertEquals(137, aggregated.cityBreakdown["Lahore"])
        assertEquals(138, aggregated.cityBreakdown["Pakpattan"])

        // Follow-Up filter finds uncontacted high-intent dev #20
        val followUps = CustomerAnalyticsManager.filterDevices(
            devices = aggregated.recentDevices,
            filter = LiveCustomerFilter.UNCONTACTED_HOT,
            todayDateStr = todayStr
        )
        assertEquals(1, followUps.size)
        assertEquals("dev_scale_20", followUps.first().deviceId)

        // City filter normalizes enum string "LAHORE" -> "Lahore"
        val lahoreDevices = CustomerAnalyticsManager.filterDevices(
            devices = aggregated.recentDevices,
            filter = LiveCustomerFilter.ALL,
            cityFilter = "LAHORE",
            todayDateStr = todayStr
        )
        assertEquals(137, lahoreDevices.size)

        // Highest PKR sorting puts dev #20 first
        val byPkr = CustomerAnalyticsManager.sortDevices(
            devices = aggregated.recentDevices,
            sortOrder = LiveCustomerSortOrder.HIGHEST_QUOTE_PKR,
            latestVersionName = "2.9"
        )
        assertEquals("dev_scale_20", byPkr.first().deviceId)

        // Outdated-first sorting puts dev #270 first
        val byOutdated = CustomerAnalyticsManager.sortDevices(
            devices = aggregated.recentDevices,
            sortOrder = LiveCustomerSortOrder.OUTDATED_FIRST,
            latestVersionName = "2.9"
        )
        assertEquals("dev_scale_270", byOutdated.first().deviceId)
    }

    @Test
    fun targetedOffers_normalizeCityAndDeduplicateEstimateTelemetry() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()

        val broadcastLahore = CustomerTargetedOffer(
            offerId = "broadcast_current",
            targetType = "CITY",
            targetValue = "LAHORE",
            title = "Lahore Bonus",
            message = "+Rs 100/board",
            active = true,
            sentAt = 5_000L
        )
        val matched = CustomerTargetedOffersManager.selectMatchingOffer(
            personalOffer = null,
            broadcastOffer = broadcastLahore,
            cityName = "Lahore",
            appVersionName = "2.9",
            dismissedSentAt = 0L
        )
        assertNotNull(matched)
        assertEquals("Lahore Bonus", matched?.title)

        val initialCount = PreferencesManager.getQuotesCount(ctx)
        val countAfterEstimate = PreferencesManager.recordEstimateOrShareActivity(ctx, 8_500.0)
        assertEquals(initialCount + 1, countAfterEstimate)
        // Immediate duplicate WhatsApp share with same lot total does not inflate quotesCount
        val countAfterImmediateShare = PreferencesManager.recordEstimateOrShareActivity(ctx, 8_500.0)
        assertEquals(countAfterEstimate, countAfterImmediateShare)
        // Changed lot amount increments cleanly
        val countAfterUpdatedLot = PreferencesManager.recordEstimateOrShareActivity(ctx, 12_000.0)
        assertEquals(countAfterEstimate + 1, countAfterUpdatedLot)
    }

    @Test
    fun adminCustomerAnalyticsSection_displaysInstallPipelineAndNotificationReachCards() {
        val vm = ScrapViewModel()
        composeTestRule.setContent {
            MyApplicationTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    AdminCustomerAnalyticsSection(viewModel = vm)
                }
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("analytics_refresh_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("analytics_total_installs").assertIsDisplayed()
        composeTestRule.onNodeWithTag("analytics_online_now").assertIsDisplayed()
        composeTestRule.onNodeWithTag("admin_customer_analytics_list")
            .performScrollToNode(hasTestTag("analytics_pipeline_strip"))
        composeTestRule.onNodeWithTag("analytics_pipeline_strip").assertIsDisplayed()
        composeTestRule.onNodeWithTag("analytics_followup_tile").assertIsDisplayed()
        composeTestRule.onNodeWithTag("admin_customer_analytics_list")
            .performScrollToNode(hasTestTag("analytics_notification_card"))
        composeTestRule.onNodeWithTag("analytics_notification_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("analytics_notif_active").assertIsDisplayed()
        composeTestRule.onNodeWithTag("analytics_notif_delivered").assertIsDisplayed()
        composeTestRule.onNodeWithText("Alerts Reach", substring = true).assertIsDisplayed()
        composeTestRule.onNodeWithTag("admin_customer_analytics_list")
            .performScrollToNode(hasTestTag("live_sort_smart_lead_score"))
        composeTestRule.onNodeWithTag("live_sort_smart_lead_score").assertIsDisplayed()
        composeTestRule.onNodeWithTag("live_sort_nearest_first").assertIsDisplayed()
        composeTestRule.onNodeWithTag("live_filter_nearby_150km").assertIsDisplayed()
    }

    @Test
    fun estimateCityDistanceKm_andNearbyFilterAndNearestSortWorkAccurately() {
        val sameCity = CustomerAnalyticsManager.estimateCityDistanceKm("PAKPATTAN", "Pakpattan")
        assertEquals(0, sameCity)

        val nearbySahiwal = CustomerAnalyticsManager.estimateCityDistanceKm("Sahiwal", "Pakpattan")
        assertNotNull(nearbySahiwal)
        assertTrue(nearbySahiwal!! in 35..80)

        val lahoreKm = CustomerAnalyticsManager.estimateCityDistanceKm("LAHORE", "Pakpattan")
        assertNotNull(lahoreKm)
        assertTrue(lahoreKm!! in 160..240)

        val karachiKm = CustomerAnalyticsManager.estimateCityDistanceKm("Karachi", "Pakpattan")
        assertNotNull(karachiKm)
        assertTrue(karachiKm!! > 800)

        assertEquals(null, CustomerAnalyticsManager.estimateCityDistanceKm("UnknownTown", "Pakpattan"))

        val nowMs = 1_760_000_000_000L
        val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date(nowMs))
        val docs = listOf(
            CustomerAnalyticsManager.RawInstallationDoc(
                docId = "dev_karachi",
                userId = "u_karachi",
                deviceModel = "Phone K",
                city = "Karachi",
                networkInfo = "Jazz 4G",
                customerPhone = "",
                customerName = "",
                lastActiveAt = nowMs - 30_000L,
                lastActiveDate = todayStr,
                appVersion = "2.9",
                language = "ur",
                notificationsEnabled = true,
                notificationPermissionGranted = true,
                alertsSwitchEnabled = true,
                lastNotificationAt = 0L
            ),
            CustomerAnalyticsManager.RawInstallationDoc(
                docId = "dev_sahiwal",
                userId = "u_sahiwal",
                deviceModel = "Phone S",
                city = "Sahiwal",
                networkInfo = "Zong 4G",
                customerPhone = "",
                customerName = "",
                lastActiveAt = nowMs - 2 * 60_000L,
                lastActiveDate = todayStr,
                appVersion = "2.9",
                language = "ur",
                notificationsEnabled = true,
                notificationPermissionGranted = true,
                alertsSwitchEnabled = true,
                lastNotificationAt = 0L
            ),
            CustomerAnalyticsManager.RawInstallationDoc(
                docId = "dev_pakpattan",
                userId = "u_pakpattan",
                deviceModel = "Phone P",
                city = "Pakpattan",
                networkInfo = "Wi-Fi",
                customerPhone = "",
                customerName = "",
                lastActiveAt = nowMs - 4 * 60_000L,
                lastActiveDate = todayStr,
                appVersion = "2.9",
                language = "ur",
                notificationsEnabled = true,
                notificationPermissionGranted = true,
                alertsSwitchEnabled = true,
                lastNotificationAt = 0L
            )
        )

        val aggregated = CustomerAnalyticsManager.aggregateInstallations(
            docs = docs,
            nowMs = nowMs,
            referenceCity = "Pakpattan"
        )
        assertEquals("Pakpattan", aggregated.referenceCity)
        assertEquals(2, aggregated.nearby150KmCount)

        val nearbyOnly = CustomerAnalyticsManager.filterDevices(
            devices = aggregated.recentDevices,
            filter = LiveCustomerFilter.NEARBY_150KM,
            todayDateStr = todayStr
        )
        assertEquals(setOf("dev_pakpattan", "dev_sahiwal"), nearbyOnly.map { it.deviceId }.toSet())

        val nearestFirst = CustomerAnalyticsManager.sortDevices(
            devices = aggregated.recentDevices,
            sortOrder = LiveCustomerSortOrder.NEAREST_FIRST
        )
        assertEquals(listOf("dev_pakpattan", "dev_sahiwal", "dev_karachi"), nearestFirst.map { it.deviceId })
        assertTrue(
            CustomerAnalyticsManager.formatDistanceLabel(
                distanceKm = 0,
                customerCity = "Pakpattan",
                baseCity = "Pakpattan",
                isUrdu = false
            ).contains("Same City")
        )
    }
}
