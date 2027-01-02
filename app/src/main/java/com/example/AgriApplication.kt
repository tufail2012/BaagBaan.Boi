package com.example

import android.app.Application
import android.util.Log
import com.example.util.SafeFirebase
import dev.chrisbanes.haze.HazeLogger

class AgriApplication : Application() {
    companion object {
        lateinit var instance: AgriApplication
            private set
        val appContext: android.content.Context
            get() = instance.applicationContext
    }

    override fun onCreate() {
        com.example.util.CrashReporter.install(this)
        super.onCreate()
        if (BuildConfig.DEBUG) {
            HazeLogger.enabled = true
        }
        instance = this
        Log.d("AgriApplication", "Starting SafeFirebase.init(this)...")
        SafeFirebase.init(this)
        com.example.util.CrashReporter.reinstallAfterSdkInit(applicationContext)
        val firebaseApp = SafeFirebase.ensureFirebaseApp(this)
        com.example.util.CrashReporter.reinstallAfterSdkInit(applicationContext)
        Log.d("AgriApplication", "SafeFirebase.init(this) completed. FirebaseApp instance: $firebaseApp")

        com.example.util.CrashReporter.checkHistoricalExitReasons(this)
        com.example.notifications.NotificationHelper.createNotificationChannels(this)
    }
}
