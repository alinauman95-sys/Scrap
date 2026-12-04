package com.example

import android.content.Context
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.test.core.app.ApplicationProvider
import com.example.data.repository.CustomerAnalyticsManager
import com.example.data.repository.PreferencesManager
import com.example.ui.screens.AdminCustomerAnalyticsSection
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.ScrapViewModel
import com.example.util.RateAlertNotifier
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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
                lastNotificationAt = nowMs - 120_000L
            ),
            // 2. Live guest customer with OS notifications blocked
            CustomerAnalyticsManager.RawInstallationDoc(
                docId = "dev_guest_blocked_002",
                userId = "guest_dev_guest_blocked_002",
                deviceModel = "Infinix Note 30",
                city = "Lahore",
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
                lastNotificationAt = 0L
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
                lastNotificationAt = nowMs - 3_600_000L
            ),
            // 4. Older install from yesterday with in-app switch turned off
            CustomerAnalyticsManager.RawInstallationDoc(
                docId = "dev_guest_old_004",
                userId = "guest_dev_guest_old_004",
                deviceModel = "Tecno Camon 20",
                city = "Pakpattan",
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
                lastNotificationAt = 0L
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
        assertEquals(2, result.cityBreakdown["Pakpattan"])
        assertEquals(1, result.networkBreakdown["Jazz"])
        assertEquals(1, result.networkBreakdown["Wi-Fi"])

        // Online devices should sort before offline devices
        assertTrue(result.recentDevices[0].isOnline)
        assertTrue(result.recentDevices[1].isOnline)
        assertFalse(result.recentDevices[2].isOnline)

        // Guest vs Signed-In flags
        assertTrue(result.recentDevices.first { it.deviceId == "dev_guest_live_001" }.isGuestDevice)
        assertFalse(result.recentDevices.first { it.deviceId == "dev_signed_in_003" }.isGuestDevice)
    }

    @Test
    fun adminCustomerAnalyticsSection_displaysInstallAndNotificationReachCards() {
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
        composeTestRule.onNodeWithTag("analytics_notification_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("analytics_notif_active").assertIsDisplayed()
        composeTestRule.onNodeWithTag("analytics_notif_delivered").assertIsDisplayed()
        composeTestRule.onNodeWithText("Alerts Active", substring = true).assertIsDisplayed()
    }
}
