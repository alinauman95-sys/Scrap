package com.example

import android.app.Application
import android.content.Context
import com.example.util.StartupCrashGuard

class MalikScrapApplication : Application() {

    override fun attachBaseContext(base: Context) {
        super.attachBaseContext(base)
        // Install before ContentProviders (FirebaseInitProvider, WorkManager, ML Kit, etc.) execute onCreate().
        StartupCrashGuard.install(this)
    }

    override fun onCreate() {
        super.onCreate()
        StartupCrashGuard.install(this)
    }
}
