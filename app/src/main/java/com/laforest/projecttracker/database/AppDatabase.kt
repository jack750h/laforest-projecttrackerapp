package com.laforest.projecttracker.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.laforest.projecttracker.dao.DashDao
import com.laforest.projecttracker.dao.DeviceDao
import com.laforest.projecttracker.dao.EmployeeDao
import com.laforest.projecttracker.dao.JobDao
import com.laforest.projecttracker.dao.JobDashDao
import com.laforest.projecttracker.dao.JobSelectDropdownDao
import com.laforest.projecttracker.dao.ScanDao
import com.laforest.projecttracker.dao.StageDao
import com.laforest.projecttracker.database.DatabaseMigrationHelper.MIGRATION_1_2
import com.laforest.projecttracker.entity.Dash
import com.laforest.projecttracker.entity.Devices
import com.laforest.projecttracker.entity.Employee
import com.laforest.projecttracker.entity.Job
import com.laforest.projecttracker.entity.JobQueue
import com.laforest.projecttracker.entity.Stage
import com.laforest.projecttracker.entity.Scans

@Database(
    entities = [
        Dash::class,
        Job::class,
        Stage::class,
        Scans::class,
        Devices::class,
        Employee::class,
        JobQueue::class
    ],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun dashDao(): DashDao
    abstract fun jobDao(): JobDao
    abstract fun stageDao(): StageDao
    abstract fun scansDao(): ScanDao
    abstract fun deviceDao(): DeviceDao
    abstract fun employeeDao(): EmployeeDao
    abstract fun jobDashDao(): JobDashDao
    abstract fun jobDropDownDao(): JobSelectDropdownDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "app_database"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}