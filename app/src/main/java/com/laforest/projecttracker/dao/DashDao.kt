package com.laforest.projecttracker.dao

import androidx.room.Dao
import androidx.room.Query
import com.laforest.projecttracker.entity.Dash

@Dao
interface DashDao {
    @Query("INSERT INTO Dash(DashID, JobID, DashName, Description, CompletionDate, StatusID) VALUES (:dashId, :jobId, :dashName, :description, :completionDate, :statusID)")
    suspend fun insertDash(dashId: Int, jobId: Int, dashName: String, description: String, completionDate: String, statusID: Int)

    @Query("UPDATE Dash SET JobID = :jobId, DashName = :dashName, Description = :description, CompletionDate = :completionDate, StatusID = :statusID WHERE DashID = :dashId")
    suspend fun updateDash(dashId: Int, jobId: Int, dashName: String, description: String, completionDate: String, statusID: Int)

    @Query("SELECT EXISTS(SELECT 1 FROM Dash WHERE DashID = :dashId)")
    suspend fun dashExists(dashId: Int): Boolean

    @Query("SELECT * FROM Dash")
    suspend fun getAllDash(): List<Dash>

    @Query("SELECT * FROM Dash WHERE JobID = :jobID")
    suspend fun getAllDashByJob(jobID: Int): List<Dash>
}