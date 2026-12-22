package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.repository.PreferencesManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class PreferencesManagerRecoveryTest {

    @Test
    fun mismatchedLegacyPreferenceTypesFallBackSafelyWithoutCrashing() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = context.getSharedPreferences("malik_mobile_ic_prefs", Context.MODE_PRIVATE)
        prefs.edit()
            .clear()
            .putString("app_dark_mode", "not_a_boolean")
            .putLong("app_language", 42L)
            .putString("last_seen_changelog_version_code", "v2")
            .putString("app_text_scale_factor", "bad_float")
            .putBoolean("last_notification_delivered_at", true)
            .putInt("personal_customer_trade_volume_pkr_v1", 99)
            .putString("custom_rates_json_v3", "{corrupt_json")
            .putString("learned_online_ic_chips_v1", "not_an_array")
            .commit()

        assertFalse(PreferencesManager.isDarkMode(context))
        assertEquals("en", PreferencesManager.getAppLanguage(context))
        assertEquals(-1, PreferencesManager.getLastSeenChangelogVersionCode(context))
        assertEquals(1.0f, PreferencesManager.getTextScaleFactor(context), 0.001f)
        assertEquals(0L, PreferencesManager.getLastNotificationAt(context))
        assertEquals(0.0, PreferencesManager.getPersonalTradeVolumePkr(context), 0.001)
        assertNull(PreferencesManager.loadCustomRates(context))
        assertTrue(PreferencesManager.loadLearnedIcChips(context).isEmpty())
    }

    @Test
    fun clearRecoverableCachesClearsCorruptPayloadsWhileKeepingCustomerProfile() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        PreferencesManager.setRegisteredCustomerName(context, "Ali Dealer")
        PreferencesManager.setRegisteredCustomerPhone(context, "03001234567")
        val prefs = context.getSharedPreferences("malik_mobile_ic_prefs", Context.MODE_PRIVATE)
        prefs.edit()
            .putString("custom_rates_json_v3", "[broken]")
            .putString("learned_online_ic_chips_v1", "[broken]")
            .commit()

        PreferencesManager.clearRecoverableCaches(context)

        assertNull(PreferencesManager.loadCustomRates(context))
        assertTrue(PreferencesManager.loadLearnedIcChips(context).isEmpty())
        assertEquals("Ali Dealer", PreferencesManager.getRegisteredCustomerName(context))
        assertEquals("03001234567", PreferencesManager.getRegisteredCustomerPhone(context))
    }

    @Test
    fun auditHardeningGuardsWorkCorrectly() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefs = context.getSharedPreferences("malik_mobile_ic_prefs", Context.MODE_PRIVATE)

        // 1. Out-of-bounds and non-numeric city multipliers are ignored
        prefs.edit()
            .putString("custom_city_multipliers_json", """{"LAHORE":1.05,"BAD_HIGH":99.0,"BAD_LOW":0.01,"BAD_STR":"nan"}""")
            .commit()
        val mults = PreferencesManager.loadCityMultipliers(context)
        assertEquals(mapOf("LAHORE" to 1.05), mults)

        // 2. Device ID is created synchronously and stays consistent across calls
        prefs.edit().remove("device_installation_uuid").commit()
        val id1 = PreferencesManager.getOrCreateDeviceId(context)
        val id2 = PreferencesManager.getOrCreateDeviceId(context)
        assertTrue(id1.startsWith("dev_") && id1.length >= 16)
        assertEquals(id1, id2)

        // 3. Last notified offer timestamp persists and clamps negatives
        PreferencesManager.setLastNotifiedOfferSentAt(context, -50L)
        assertEquals(0L, PreferencesManager.getLastNotifiedOfferSentAt(context))
        PreferencesManager.setLastNotifiedOfferSentAt(context, 123456789L)
        assertEquals(123456789L, PreferencesManager.getLastNotifiedOfferSentAt(context))

        // 4. deleteLotProof refuses to delete files outside filesDir/lot_proofs
        val upgradePrefs = context.getSharedPreferences("malik_mandi_upgrades_prefs", Context.MODE_PRIVATE)
        val outsideFile = java.io.File(context.filesDir, "do_not_delete.txt").apply { writeText("keep") }
        val arr = org.json.JSONArray().put(
            org.json.JSONObject()
                .put("id", "evil_proof")
                .put("invoiceId", "INV-1")
                .put("localPath", outsideFile.absolutePath)
                .put("caption", "test")
                .put("timestamp", 1000L)
        )
        upgradePrefs.edit().putString("lot_proof_attachments_json", arr.toString()).commit()
        com.example.data.repository.MandiUpgradesStore.deleteLotProof(context, "evil_proof")
        assertTrue("Outside file must not be deleted", outsideFile.exists())
        outsideFile.delete()
    }
}
