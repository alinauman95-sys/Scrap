package com.example.util

import android.content.Context
import android.os.Build
import android.util.Log
import com.example.BuildConfig

/**
 * Records fatal uncaught exceptions synchronously before delegating to the OS crash handler,
 * so the next launch can surface a clean recovery dialog with error details and cache reset.
 */
object StartupCrashGuard {

    private const val TAG = "StartupCrashGuard"
    private const val PREFS_NAME = "malik_startup_crash_guard"
    private const val KEY_LAST_CRASH_REPORT = "last_crash_report"
    private const val KEY_LAST_CRASH_AT = "last_crash_at_ms"

    @Volatile
    private var isInstalled = false

    fun install(context: Context) {
        if (Build.FINGERPRINT.equals("robolectric", ignoreCase = true)) return
        if (isInstalled) return
        synchronized(this) {
            if (isInstalled) return
            val baseContext = context.applicationContext ?: context
            val previousHandler = Thread.getDefaultUncaughtExceptionHandler()
            Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
                runCatching {
                    val report = formatReport(thread, throwable)
                    Log.e(TAG, "Captured uncaught crash on ${thread.name}", throwable)
                    val targetContext = baseContext.applicationContext ?: baseContext
                    targetContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                        .edit()
                        .putString(KEY_LAST_CRASH_REPORT, report)
                        .putLong(KEY_LAST_CRASH_AT, System.currentTimeMillis())
                        .commit()
                }
                previousHandler?.uncaughtException(thread, throwable)
            }
            isInstalled = true
        }
    }

    fun getPendingCrashReport(context: Context): String? {
        return runCatching {
            val appContext = context.applicationContext ?: context
            val raw = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getString(KEY_LAST_CRASH_REPORT, null)
            raw?.takeIf { it.isNotBlank() }
        }.getOrNull()
    }

    fun clearCrashReport(context: Context) {
        runCatching {
            val appContext = context.applicationContext ?: context
            appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .remove(KEY_LAST_CRASH_REPORT)
                .remove(KEY_LAST_CRASH_AT)
                .commit()
        }
    }

    internal fun recordTestCrashReport(context: Context, report: String) {
        val appContext = context.applicationContext ?: context
        appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_LAST_CRASH_REPORT, report)
            .putLong(KEY_LAST_CRASH_AT, System.currentTimeMillis())
            .commit()
    }

    private fun formatReport(thread: Thread, throwable: Throwable): String {
        val sb = StringBuilder()
        sb.append("Malik Mobile IC v").append(BuildConfig.VERSION_NAME)
            .append(" (").append(BuildConfig.VERSION_CODE).append(")\n")
        sb.append("Android ").append(Build.VERSION.RELEASE)
            .append(" (SDK ").append(Build.VERSION.SDK_INT).append(") | ")
            .append(Build.MANUFACTURER).append(" ").append(Build.MODEL).append('\n')
        sb.append("Thread: ").append(thread.name).append('\n')
        sb.append(throwable::class.java.name).append(": ")
            .append(throwable.message ?: "No message").append('\n')
        throwable.stackTrace.take(12).forEach { frame ->
            sb.append("  at ").append(frame.className).append('.').append(frame.methodName)
                .append('(').append(frame.fileName ?: "?").append(':').append(frame.lineNumber).append(")\n")
        }
        val cause = throwable.cause
        if (cause != null && cause !== throwable) {
            sb.append("Caused by: ").append(cause::class.java.name).append(": ")
                .append(cause.message ?: "No message").append('\n')
            cause.stackTrace.take(8).forEach { frame ->
                sb.append("  at ").append(frame.className).append('.').append(frame.methodName)
                    .append('(').append(frame.fileName ?: "?").append(':').append(frame.lineNumber).append(")\n")
            }
        }
        return sb.toString().take(2500)
    }
}
