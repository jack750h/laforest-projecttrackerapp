package com.laforest.projecttracker.database
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

object DatabaseMigrationHelper {

    val MIGRATION_1_2 = object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            // Drop old tables if they exist
            db.execSQL("DROP TABLE IF EXISTS Dash")
            db.execSQL("DROP TABLE IF EXISTS Stage")

            // Recreate Dash table with Deleted column
            db.execSQL("""
            CREATE TABLE IF NOT EXISTS Dash (
                DashID INTEGER NOT NULL PRIMARY KEY,
                JobID INTEGER NOT NULL,
                DashName TEXT NOT NULL,
                Description TEXT NOT NULL,
                CompletionDate TEXT NOT NULL,
                StatusID INTEGER NOT NULL,
                Deleted INTEGER NOT NULL DEFAULT 0
            )
        """.trimIndent())

            // Recreate Stage table with Deleted column
            db.execSQL("""
            CREATE TABLE IF NOT EXISTS Stage (
                StageID INTEGER NOT NULL PRIMARY KEY,
                DashID INTEGER NOT NULL,
                StageName TEXT NOT NULL,
                Description TEXT NOT NULL,
                StartDate TEXT NOT NULL,
                CompletionDate TEXT NOT NULL,
                StatusID INTEGER NOT NULL,
                Category INTEGER NOT NULL,
                Deleted INTEGER NOT NULL DEFAULT 0
            )
        """.trimIndent())
        }
    }
}
