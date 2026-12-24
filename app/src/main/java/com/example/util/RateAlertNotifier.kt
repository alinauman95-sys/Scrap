package com.example.util

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.data.repository.PreferencesManager

/**
 * Handles live Mandi Rate Drop / Jump notifications & Admin broadcast alerts.
 */
object RateAlertNotifier {

    const val CHANNEL_ID = "mandi_rate_alerts"
    private const val CHANNEL_NAME = "Mandi Rate Alerts"
    private const val NOTIFICATION_ID_RATES = 4001
    private const val NOTIFICATION_ID_BROADCAST = 4002

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
            if (manager.getNotificationChannel(CHANNEL_ID) == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "Live updates when mobile IC, board, or precious metal scrap rates change."
                }
                manager.createNotificationChannel(channel)
            }
        }
    }

    fun areOsNotificationsEnabled(context: Context): Boolean {
        return try {
            NotificationManagerCompat.from(context).areNotificationsEnabled()
        } catch (_: Exception) {
            true
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        val runtimeGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
        return runtimeGranted && areOsNotificationsEnabled(context)
    }

    fun areAlertsActiveForDevice(context: Context): Boolean {
        return hasNotificationPermission(context) && PreferencesManager.isPriceAlertsEnabled(context)
    }

    fun notifyRateMovements(
        context: Context,
        changedItems: List<Pair<String, Double>>,
        isUrdu: Boolean = PreferencesManager.getAppLanguage(context) == "ur"
    ) {
        if (changedItems.isEmpty() || !PreferencesManager.isPriceAlertsEnabled(context)) return
        if (!hasNotificationPermission(context)) return

        val topSummary = changedItems.take(3).joinToString(", ") { (name, delta) ->
            val sign = if (delta >= 0) "+" else "-"
            "$name ($sign${kotlin.math.abs(delta).toInt()})"
        }
        val title = if (isUrdu) {
            "منڈی ریٹ الرٹ (${changedItems.size} تبدیلیاں)"
        } else {
            "Mandi Rate Alert (${changedItems.size} Updates)"
        }
        val body = if (isUrdu) {
            "نئے ریٹس: $topSummary"
        } else {
            "Updated: $topSummary"
        }
        showNotification(context, NOTIFICATION_ID_RATES, title, body)
    }

    fun notifyAdminBroadcast(
        context: Context,
        announcement: String,
        isUrdu: Boolean = PreferencesManager.getAppLanguage(context) == "ur"
    ) {
        if (announcement.isBlank() || !PreferencesManager.isPriceAlertsEnabled(context)) return
        if (!hasNotificationPermission(context)) return

        val title = if (isUrdu) "ملک موبائل آئی سی منڈی اعلان" else "Malik Mobile IC Mandi Update"
        showNotification(context, NOTIFICATION_ID_BROADCAST, title, announcement)
    }

    fun sendTestAlert(context: Context, isUrdu: Boolean) {
        ensureChannel(context)
        if (!hasNotificationPermission(context)) return
        val title = if (isUrdu) "ریٹ الرٹس فعال ہیں" else "Mandi Rate Alerts Active"
        val body = if (isUrdu) {
            "اب جب بھی ایڈمن نئے ریٹس یا گولڈ/آئی سی ریٹس اپڈیٹ کرے گا آپ کو اطلاع ملے گی۔"
        } else {
            "You will now receive instant alerts whenever eMCP, UFS, Gold, or Copper rates shift."
        }
        showNotification(context, NOTIFICATION_ID_RATES, title, body)
    }

    fun notifyTargetRateAlerts(
        context: Context,
        triggeredNames: List<String>,
        isUrdu: Boolean = PreferencesManager.getAppLanguage(context) == "ur"
    ) {
        if (triggeredNames.isEmpty() || !PreferencesManager.isPriceAlertsEnabled(context)) return
        if (!hasNotificationPermission(context)) return
        val summary = triggeredNames.take(3).joinToString(", ")
        val title = if (isUrdu) {
            "🎯 ٹارگٹ ریٹ پورا ہو گیا! (${triggeredNames.size})"
        } else {
            "🎯 Target Mandi Rate Hit! (${triggeredNames.size})"
        }
        val body = if (isUrdu) {
            "مطلوبہ ریٹ آ گیا: $summary — فوری سودا بک کریں۔"
        } else {
            "Target reached for: $summary — Tap to lock deal on WhatsApp."
        }
        showNotification(context, 4003, title, body)
    }

    fun notifyAppUpdateAvailable(
        context: Context,
        versionName: String,
        message: String,
        isUrdu: Boolean = PreferencesManager.getAppLanguage(context) == "ur"
    ) {
        if (!PreferencesManager.isPriceAlertsEnabled(context)) return
        if (!hasNotificationPermission(context)) return
        val cleanVer = versionName.trim().ifBlank { "New" }
        val title = if (isUrdu) {
            "نئی ایپ اپڈیٹ v$cleanVer دستیاب ہے"
        } else {
            "App Update v$cleanVer Available"
        }
        val body = message.trim().ifBlank {
            if (isUrdu) {
                "نئے منڈی ریٹس اور بہتر سپیڈ کے لیے ملک موبائل آئی سی ایپ اپڈیٹ کریں۔"
            } else {
                "Tap to get the latest Malik Mobile IC rates & decoder update."
            }
        }
        showNotification(context, 4004, title, body)
    }

    fun notifyTargetedOffer(
        context: Context,
        offerTitle: String,
        offerMessage: String,
        isUrdu: Boolean = PreferencesManager.getAppLanguage(context) == "ur"
    ) {
        if (offerMessage.isBlank() || !PreferencesManager.isPriceAlertsEnabled(context)) return
        if (!hasNotificationPermission(context)) return
        val title = offerTitle.trim().ifBlank {
            if (isUrdu) "⭐ ملک موبائل آئی سی خاص آفر" else "⭐ Special Offer — Malik Mobile IC"
        }
        showNotification(context, 4005, title, offerMessage.trim())
    }

    private fun showNotification(
        context: Context,
        notificationId: Int,
        title: String,
        body: String
    ) {
        if (!hasNotificationPermission(context)) return
        try {
            ensureChannel(context)
            val intent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                notificationId,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val notification = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle(title)
                .setContentText(body)
                .setStyle(NotificationCompat.BigTextStyle().bigText(body))
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent)
                .build()

            NotificationManagerCompat.from(context).notify(notificationId, notification)
            val now = System.currentTimeMillis()
            PreferencesManager.setLastNotificationAt(context.applicationContext, now)
            com.example.data.repository.CustomerAnalyticsManager.syncNotificationDeliveryTimestamp(
                context.applicationContext,
                now
            )
        } catch (_: SecurityException) {
            // Permission revoked gracefully ignored
        } catch (_: Exception) {
            // Ignore notification errors in non-Android unit test environments
        }
    }
}
