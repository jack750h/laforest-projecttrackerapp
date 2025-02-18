package com.laforest.projecttracker.dao

import androidx.room.Dao
import androidx.room.Query

@Dao
interface ScanDao {
    @Query("INSERT INTO Scans(EmplNo, CardNo, JobNo, DashNo, StageNo, Status, RecDateTime, State) VALUES (:emplNo, :cardNo, :jobNo, :dashNo, :stageNo, :status, :recDateTime, :state)")
    suspend fun insertScans(emplNo :Int, cardNo :Int, jobNo :Int, dashNo :Int, stageNo :Int, status :String, recDateTime :String, state :Int)

}