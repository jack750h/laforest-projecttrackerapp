package com.laforest.projecttracker.dao

import androidx.room.Dao
import androidx.room.Query
import com.laforest.projecttracker.entity.Dash
import com.laforest.projecttracker.entity.Stage

@Dao
interface StageDao {
    @Query("INSERT INTO Stage(StageID, DashID, StageName, Description, StartDate, CompletionDate, StatusID, Category) VALUES (:stageId, :dashId, :stageName, :description, :startDate, :completionDate, :statusID, :category)")
    suspend fun insertStage(stageId: Int, dashId: Int, stageName: String, description: String, startDate: String, completionDate: String, statusID: Int, category: Int)

    @Query("UPDATE Stage SET DashID = :dashId, StageName = :stageName, Description = :description, StartDate = :startDate, CompletionDate = :completionDate, StatusID = :statusID, Category = :category  WHERE StageID = :stageId")
    suspend fun updateStage(stageId: Int, dashId: Int, stageName: String, description: String, startDate: String, completionDate: String, statusID: Int, category: Int)

    @Query("SELECT EXISTS(SELECT 1 FROM Stage WHERE StageID = :stageId)")
    suspend fun stageExists(stageId: Int): Boolean

    @Query("SELECT * FROM Stage")
    suspend fun getAllStage(): List<Stage>

    @Query("SELECT * FROM Stage WHERE StageID = :dashID")
    suspend fun getAllStageByDashId(dashID: Int): List<Stage>
}