package com.laforest.projecttracker.dao

import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import com.laforest.projecttracker.entity.Job
import com.laforest.projecttracker.entity.JobDashResult
import com.laforest.projecttracker.entity.JobQueue
import com.laforest.projecttracker.entity.JobWithDashes
import com.laforest.projecttracker.entity.JobWithDashesAndStages
import com.laforest.projecttracker.entity.Stage

@Dao
interface JobDao {
    @Query("INSERT INTO Job(JobID, JobName, ClientName, CompletionDate, CreationDate, StatusID, HoldDate, HoldReason, OrderSort,Deleted) " +
            "VALUES (:jobId, :jobName, :clientName, :completionDate, :creationDate, :statusId, :holdDate, :holdReason, :orderSort, :deleted)")
    suspend fun insertJob(jobId: Int, jobName: String,
                          clientName: String, completionDate: String,
                          creationDate: String, statusId: Int,
                          holdDate: String, holdReason: String,
                          orderSort: Int, deleted: Boolean)

    @Query("UPDATE Job SET JobName = :jobName, ClientName = :clientName, CompletionDate = :completionDate, " +
            "StatusID = :statusId, HoldDate = :holdDate, HoldReason = :holdReason, " +
            "OrderSort = :orderSort, Deleted = :deleted WHERE JobID = :jobId")
    suspend fun updateJob(jobId: Int, jobName: String, clientName: String, completionDate: String,
                          statusId: Int, holdDate: String, holdReason: String, orderSort: Int, deleted: Boolean)

    @Query("SELECT EXISTS(SELECT 1 FROM Job WHERE JobID = :jobId)")
    suspend fun jobExists(jobId: Int): Boolean

    @Query("SELECT * FROM Job ORDER BY JobID DESC")
    suspend fun selectJobs(): List<Job>

    @Query("SELECT * FROM Job")
    suspend fun getAllJobs(): List<Job>

    @Query("INSERT INTO JobQueue(JobID, JobName, JobOrder, DashID, DashName, DashOrder, StageID, StageName, Category) " +
            "VALUES (:jobId, :jobName, :jobOrder, :dashID, :dashName, :dashOrder, :stageID, :stageName, :category)")
    suspend fun inserJobsQueue(jobId: Int, jobName: String,
                               jobOrder: Int, dashID: Int,
                               dashName: String, dashOrder: Int,
                               stageID: Int, stageName: String,
                               category: Int)

    @Query("UPDATE JobQueue SET JobName = :jobName, JobOrder = :jobOrder, DashName = :dashName, StageName = :stageName  " +
            "WHERE JobID = :jobId AND DashID = :dashId AND StageID = :stageId")
    suspend fun updateJobQueue(jobId: Int, jobName: String, jobOrder: Int, dashName: String, stageName: String,
                               dashId: Int, stageId: Int)

    @Query("SELECT EXISTS(SELECT 1 FROM JobQueue WHERE JobID = :jobId AND DashID = :dashId AND StageID = :stageId)")
    suspend fun jobQueExists(jobId: Int, dashId: Int, stageId: Int): Boolean

    @Query("SELECT * FROM JobQueue ORDER BY JobOrder")
    suspend fun getAllJobsOrderedByJobOrder(): List<JobQueue>

    @Transaction
    @Query("SELECT * FROM Job WHERE JobID IN (SELECT Dash.JobID FROM Dash INNER JOIN Stage ON Dash.DashID = Stage.DashID WHERE Stage.Category = :category)")
    suspend fun getJobsByStage(category: Int): List<JobWithDashesAndStages>

    @Query("SELECT DISTINCT Job.* FROM Job INNER JOIN Dash ON Job.JobID = Dash.JobID INNER JOIN Stage ON Dash.DashID = Stage.DashID WHERE Stage.Category = :category AND Job.Deleted = 0")
    suspend fun getJobsByStageCategory(category: Int): List<Job>

    @Query("""
        SELECT 
            *
        FROM Job j
        JOIN Dash d ON j.JobID = d.JobID
        JOIN Stage s ON d.DashID = s.DashID
        WHERE s.Category = :category
        GROUP BY j.JobID
    """)
    suspend fun getJobsWithDash(category: Int): List<Job>
}