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
import com.example.R
import com.example.data.repository.PreferencesManager
import com.example.ui.QuickIcSearchActivity

/**
 * Play-Policy-compliant persistent "Quick Bubble" notification shortcut.
 * Uses Android Notification Channels (zero SYSTEM_ALERT_WINDOW) so users can search any IC
 * or jump into Malik Mobile IC anytime from the notification shade or lock screen.
 */
object QuickBubbleNotifier {

    const val CHANNEL_QUICK_BUBBLE = "quick_ic_bubble_shortcut"
    private const val NOTIFICATION_ID_QUICK_BUBBLE = 4099

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
            if (manager.getNotificationChannel(CHANNEL_QUICK_BUBBLE) == null) {
                val channel = NotificationChannel(
                    CHANNEL_QUICK_BUBBLE,
                    "Quick IC Search Bubble",
                    NotificationManager.IMPORTANCE_LOW
                ).apply {
                    description = "Optional quick-access shortcut in your notification shade to open Malik Mobile IC or search any IC anytime."
                    setShowBadge(false)
                }
                manager.createNotificationChannel(channel)
            }
        }
    }

    fun showQuickBubble(
        context: Context,
        isUrdu: Boolean = PreferencesManager.getAppLanguage(context) == "ur"
    ): Boolean {
        if (!RateAlertNotifier.hasNotificationPermission(context)) return false
        return runCatching {
            val appCtx = context.applicationContext
            ensureChannel(appCtx)

            val searchIntent = Intent(appCtx, QuickIcSearchActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val searchPi = PendingIntent.getActivity(
                appCtx,
                7201,
                searchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val openAppIntent = Intent(appCtx, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra(QuickAccessContract.EXTRA_OPEN_TAB, "RATES")
            }
            val openAppPi = PendingIntent.getActivity(
                appCtx,
                7202,
                openAppIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val title = if (isUrdu) {
                "ملک موبائل آئی سی • فوری سرچ ببل"
            } else {
                "Malik Mobile IC • Quick Bubble"
            }
            val body = if (isUrdu) {
                "کسی بھی وقت فوری آئی سی نمبر سرچ کریں یا ایپ کھولیں"
            } else {
                "Tap to search any IC anytime or open Malik Mobile IC"
            }

            val notification = NotificationCompat.Builder(appCtx, CHANNEL_QUICK_BUBBLE)
                .setSmallIcon(R.drawable.ic_widget_chip)
                .setContentTitle(title)
                .setContentText(body)
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .setSilent(true)
                .setContentIntent(searchPi)
                .addAction(
                    R.drawable.ic_widget_chip,
                    if (isUrdu) "🔍 آئی سی سرچ" else "🔍 Search IC",
                    searchPi
                )
                .addAction(
                    R.drawable.ic_widget_chip,
                    if (isUrdu) "📱 ایپ کھولیں" else "📱 Open App",
                    openAppPi
                )
                .build()

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(appCtx, Manifest.permission.POST_NOTIFICATIONS) !=
                PackageManager.PERMISSION_GRANTED
            ) {
                return@runCatching false
            }
            try {
                NotificationManagerCompat.from(appCtx).notify(NOTIFICATION_ID_QUICK_BUBBLE, notification)
                true
            } catch (_: SecurityException) {
                false
            }
        }.getOrDefault(false)
    }

    fun dismissQuickBubble(context: Context) {
        runCatching {
            NotificationManagerCompat.from(context.applicationContext).cancel(NOTIFICATION_ID_QUICK_BUBBLE)
        }
    }
}
