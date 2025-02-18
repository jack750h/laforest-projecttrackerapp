package com.laforest.projecttracker.dao

import androidx.room.Dao
import androidx.room.Query

@Dao
interface DashDao {
    @Query("INSERT INTO Dash(DashID, JobID, DashName, Description, CompletionDate) VALUES (:dashId, :jobId, :dashName, :description, :completionDate)")
    suspend fun insertDash(dashId: Int, jobId: Int, dashName: String, description: String, completionDate: String)

    @Query("UPDATE Dash SET JobID = :jobId, DashName = :dashName, Description = :description, CompletionDate = :completionDate WHERE DashID = :dashId")
    suspend fun updateDash(dashId: Int, jobId: Int, dashName: String, description: String, completionDate: String)

    @Query("SELECT EXISTS(SELECT 1 FROM Dash WHERE DashID = :dashId)")
    suspend fun dashExists(dashId: Int): Boolean
}