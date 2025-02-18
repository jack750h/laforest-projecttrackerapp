package com.laforest.projecttracker.dao

import androidx.room.Dao
import androidx.room.Query

@Dao
interface StageDao {
    @Query("INSERT INTO Stage(StageID, DashID, StageName, Description, StartDate, CompletionDate) VALUES (:stageId, :dashId, :stageName, :description, :startDate, :completionDate)")
    suspend fun insertStage(stageId: Int, dashId: Int, stageName: String, description: String, startDate: String, completionDate: String)

    @Query("UPDATE Stage SET DashID = :dashId, StageName = :stageName, Description = :description, StartDate = :startDate, CompletionDate = :completionDate WHERE StageID = :stageId")
    suspend fun updateStage(stageId: Int, dashId: Int, stageName: String, description: String, startDate: String, completionDate: String)

    @Query("SELECT EXISTS(SELECT 1 FROM Stage WHERE StageID = :stageId)")
    suspend fun stageExists(stageId: Int): Boolean
}