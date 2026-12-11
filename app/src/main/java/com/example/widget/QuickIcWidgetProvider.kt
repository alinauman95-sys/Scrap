package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.data.repository.PreferencesManager
import com.example.data.repository.ScrapRepository
import com.example.ui.QuickIcSearchActivity
import com.example.util.QuickAccessContract

/**
 * Interactive Home Screen Widget that lets users search any IC code directly
 * via the translucent Quick IC Popup without launching the full app, paste from
 * clipboard, open Camera Scan, or see live Mandi rates & their last decoded chip.
 */
class QuickIcWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == ACTION_REFRESH_WIDGET) {
            refreshAllWidgets(context)
        }
    }

    companion object {
        const val ACTION_REFRESH_WIDGET = "com.example.widget.ACTION_REFRESH_WIDGET"

        fun refreshAllWidgets(context: Context) {
            runCatching {
                val appCtx = context.applicationContext
                val manager = AppWidgetManager.getInstance(appCtx)
                val component = ComponentName(appCtx, QuickIcWidgetProvider::class.java)
                val ids = manager.getAppWidgetIds(component)
                if (ids.isNotEmpty()) {
                    for (id in ids) {
                        updateAppWidget(appCtx, manager, id)
                    }
                }
            }
        }

        fun pinQuickWidget(context: Context): Boolean {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false
            return runCatching {
                val appWidgetManager = context.getSystemService(AppWidgetManager::class.java)
                    ?: return false
                if (!appWidgetManager.isRequestPinAppWidgetSupported) {
                    return false
                }
                val provider = ComponentName(context, QuickIcWidgetProvider::class.java)
                val successIntent = Intent(context, QuickIcWidgetProvider::class.java).apply {
                    action = ACTION_REFRESH_WIDGET
                }
                val successCallback = PendingIntent.getBroadcast(
                    context,
                    7010,
                    successIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                appWidgetManager.requestPinAppWidget(provider, null, successCallback)
            }.getOrDefault(false)
        }

        private fun updateAppWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val appCtx = context.applicationContext
            runCatching { ScrapRepository.initLocal(appCtx) }

            val views = RemoteViews(appCtx.packageName, R.layout.widget_quick_ic_search)

            // 1. Open Quick IC Search Popup directly over Home Screen
            val searchIntent = Intent(appCtx, QuickIcSearchActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val searchPi = PendingIntent.getActivity(
                appCtx,
                7101,
                searchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_search_bar, searchPi)
            views.setOnClickPendingIntent(R.id.widget_search_hint, searchPi)

            // 2. Auto-paste & Search button
            val pasteIntent = Intent(appCtx, QuickIcSearchActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra(QuickAccessContract.EXTRA_AUTO_PASTE, true)
            }
            val pastePi = PendingIntent.getActivity(
                appCtx,
                7102,
                pasteIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_btn_paste, pastePi)

            // 3. Preset popular IC chips
            val kmqeIntent = Intent(appCtx, QuickIcSearchActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra(QuickAccessContract.EXTRA_PRESET_IC, "KMQE10013M")
            }
            views.setOnClickPendingIntent(
                R.id.widget_chip_kmqe,
                PendingIntent.getActivity(
                    appCtx,
                    7103,
                    kmqeIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
            )

            val km8vIntent = Intent(appCtx, QuickIcSearchActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra(QuickAccessContract.EXTRA_PRESET_IC, "KM8V8001JM")
            }
            views.setOnClickPendingIntent(
                R.id.widget_chip_km8v,
                PendingIntent.getActivity(
                    appCtx,
                    7104,
                    km8vIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
            )

            // 4. Camera IC Scanner shortcut
            val scanIntent = Intent(appCtx, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra(QuickAccessContract.EXTRA_OPEN_TAB, "IC_CHECKER")
                putExtra(QuickAccessContract.EXTRA_OPEN_SCANNER, true)
            }
            views.setOnClickPendingIntent(
                R.id.widget_chip_scan,
                PendingIntent.getActivity(
                    appCtx,
                    7105,
                    scanIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
            )

            // 5. Open Full App button
            val openAppIntent = Intent(appCtx, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra(QuickAccessContract.EXTRA_OPEN_TAB, "RATES")
            }
            views.setOnClickPendingIntent(
                R.id.widget_btn_open_app,
                PendingIntent.getActivity(
                    appCtx,
                    7106,
                    openAppIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
            )

            // 6. Refresh widget broadcast
            val refreshIntent = Intent(appCtx, QuickIcWidgetProvider::class.java).apply {
                action = ACTION_REFRESH_WIDGET
            }
            views.setOnClickPendingIntent(
                R.id.widget_btn_refresh,
                PendingIntent.getBroadcast(
                    appCtx,
                    7107,
                    refreshIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
            )

            // 7. Populate Last Decoded IC & Live Mandi Rates
            val lastResult = PreferencesManager.loadLastWidgetIcResult(appCtx)
            if (lastResult != null) {
                views.setTextViewText(R.id.widget_last_ic_code, "IC: ${lastResult.code}")
                views.setTextViewText(
                    R.id.widget_last_ic_rate,
                    QuickAccessContract.formatPkrRateShort(lastResult.pricePkr)
                )
                views.setTextViewText(
                    R.id.widget_last_ic_summary,
                    lastResult.summary.ifBlank { "Tap to search again or scan new IC" }
                )

                // Clicking the result card pops Quick IC Search pre-loaded with this IC
                val reopenIntent = Intent(appCtx, QuickIcSearchActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                    putExtra(QuickAccessContract.EXTRA_PRESET_IC, lastResult.code)
                }
                views.setOnClickPendingIntent(
                    R.id.widget_result_card,
                    PendingIntent.getActivity(
                        appCtx,
                        7108,
                        reopenIntent,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )
                )
            } else {
                val emcp128 = ScrapRepository.rates.value.firstOrNull {
                    it.id.contains("128", ignoreCase = true) ||
                        it.name.contains("128GB", ignoreCase = true)
                }
                val ufsItem = ScrapRepository.rates.value.firstOrNull {
                    it.name.contains("UFS", ignoreCase = true)
                }
                views.setTextViewText(R.id.widget_last_ic_code, "Direct IC Search")
                views.setTextViewText(
                    R.id.widget_last_ic_rate,
                    emcp128?.let { QuickAccessContract.formatPkrRateShort(it.pricePkr) } ?: "Live Rates"
                )
                val liveLine = buildString {
                    if (emcp128 != null) {
                        append("128G: ${QuickAccessContract.formatPkrRateShort(emcp128.pricePkr)}")
                    }
                    if (ufsItem != null) {
                        if (isNotEmpty()) append(" • ")
                        append("UFS: ${QuickAccessContract.formatPkrRateShort(ufsItem.pricePkr)}")
                    }
                    if (isEmpty()) {
                        append("Tap above to search any IC without opening app")
                    }
                }
                views.setTextViewText(R.id.widget_last_ic_summary, liveLine)
                views.setOnClickPendingIntent(R.id.widget_result_card, searchPi)
            }

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }
    }
}
