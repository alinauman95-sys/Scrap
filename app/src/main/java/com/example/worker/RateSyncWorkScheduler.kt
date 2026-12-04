package com.example.worker

import android.content.Context
import android.os.Build
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.data.repository.PreferencesManager
import java.util.concurrent.TimeUnit

/**
 * Schedules battery-friendly periodic background Firestore rate checks via WorkManager
 * so customers receive rate movements, admin broadcasts, and target alerts even when the app is closed.
 */
object RateSyncWorkScheduler {

    const val UNIQUE_PERIODIC_WORK_NAME = "malik_ic_background_rate_sync"
    const val UNIQUE_IMMEDIATE_WORK_NAME = "malik_ic_immediate_rate_sync"
    private const val REPEAT_INTERVAL_HOURS = 6L
    private const val FLEX_INTERVAL_MINUTES = 45L

    private fun isRobolectric(): Boolean =
        Build.FINGERPRINT.equals("robolectric", ignoreCase = true)

    fun schedulePeriodicRateCheck(context: Context, forceInTest: Boolean = false) {
        if (!PreferencesManager.isPriceAlertsEnabled(context)) {
            cancelPeriodicRateCheck(context, forceInTest)
            return
        }
        if (isRobolectric() && !forceInTest) return

        runCatching {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .setRequiresBatteryNotLow(true)
                .build()

            val request = PeriodicWorkRequestBuilder<BackgroundRateCheckWorker>(
                REPEAT_INTERVAL_HOURS,
                TimeUnit.HOURS,
                FLEX_INTERVAL_MINUTES,
                TimeUnit.MINUTES
            )
                .setConstraints(constraints)
                .build()

            WorkManager.getInstance(context.applicationContext).enqueueUniquePeriodicWork(
                UNIQUE_PERIODIC_WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }
    }

    fun cancelPeriodicRateCheck(context: Context, forceInTest: Boolean = false) {
        if (isRobolectric() && !forceInTest) return
        runCatching {
            WorkManager.getInstance(context.applicationContext)
                .cancelUniqueWork(UNIQUE_PERIODIC_WORK_NAME)
        }
    }

    fun triggerImmediateCheck(context: Context, forceInTest: Boolean = false) {
        if (isRobolectric() && !forceInTest) return
        runCatching {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()

            val request = OneTimeWorkRequestBuilder<BackgroundRateCheckWorker>()
                .setConstraints(constraints)
                .build()

            WorkManager.getInstance(context.applicationContext).enqueueUniqueWork(
                UNIQUE_IMMEDIATE_WORK_NAME,
                ExistingWorkPolicy.REPLACE,
                request
            )
        }
    }
}
