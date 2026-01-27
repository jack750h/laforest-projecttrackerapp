package com.laforest.projecttracker

import android.app.Application
import android.content.Context
import android.os.Handler
import android.os.Looper
import com.laforest.projecttracker.database.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import android.content.SharedPreferences
import com.google.firebase.FirebaseApp
import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.laforest.projecttracker.common.BarcodeScannerHelper
import com.laforest.projecttracker.common.DataSync
import com.laforest.projecttracker.common.Utils

class ProjectTracker: Application() {

    private val handler = Handler(Looper.getMainLooper())  // Handler for scheduling
    private val coroutineScope = CoroutineScope(Dispatchers.IO)

    companion object {
        lateinit var database: AppDatabase
            private set
        lateinit var instance: ProjectTracker
            private set
    }

    private val apiRunnable = object : Runnable {
        override fun run() {
            coroutineScope.launch {
                syncData()
            }
            handler.postDelayed(this, 10 * 60 * 1000) // Schedule next run in 10 minutes
        }
    }

    override fun onCreate() {
        super.onCreate()
        database = AppDatabase.getDatabase(this)
        BarcodeScannerHelper.initialize(this)
        FirebaseApp.initializeApp(this)
        // Optional: set a custom log
        FirebaseCrashlytics.getInstance().log("Crashlytics initialized")
        Utils.init(this)
        instance = this

        //throw RuntimeException("Test Crash") // Force a crash

        if (isFirstLaunch()) {
            coroutineScope.launch {
                syncData()
            }
        } else {
            handler.post(apiRunnable)
        }

    }

    private fun isFirstLaunch(): Boolean {
        val prefs: SharedPreferences = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
        val isFirstLaunch = prefs.getBoolean("isFirstLaunch", true)

        if (isFirstLaunch) {
            prefs.edit().putBoolean("isFirstLaunch", false).apply()
        }

        return isFirstLaunch
    }

    private suspend fun syncData() {
        withContext(Dispatchers.IO) {
            println("API called")
            DataSync.syncronizeData()
        }
    }
}

