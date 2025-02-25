package com.laforest.projecttracker

import android.app.Application
import com.laforest.projecttracker.database.AppDatabase

class ProjectTracker: Application() {
    companion object {
        lateinit var database: AppDatabase
            private set
    }

    override fun onCreate() {
        super.onCreate()
        database = AppDatabase.getDatabase(this)
    }
}