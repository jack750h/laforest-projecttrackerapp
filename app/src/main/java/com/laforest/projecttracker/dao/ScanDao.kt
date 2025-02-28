package com.laforest.projecttracker.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.laforest.projecttracker.entity.Scans

@Dao
interface ScanDao {
    @Query("INSERT INTO Scans(EmplNo, CardNo, JobNo, DashNo, StageNo, Status, RecDateTime, DeviceID, SyncStatus) " +
            "VALUES (:emplNo, :cardNo, :jobNo, :dashNo, :stageNo, :status, :recDateTime, :deviceID, :syncStatus)")
    suspend fun insertScans(emplNo :Int, cardNo :Int, jobNo :Int, dashNo :Int, stageNo :Int, status :String, recDateTime :String,
                            deviceID: Int, syncStatus: Int)

    @Query("UPDATE Scans SET syncStatus = :syncStatus WHERE id = :scanId")
    suspend fun updateScan(scanId: Long, syncStatus: Int)

    @Insert
    suspend fun addNewScan(scan: Scans): Long

    @Query("SELECT * FROM Scans WHERE id = :scanId LIMIT 1")
    suspend fun getScanById(scanId: Long): Scans?
}