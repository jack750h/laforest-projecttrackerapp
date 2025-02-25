package com.laforest.projecttracker.dao

import androidx.room.Dao
import androidx.room.Query
import com.laforest.projecttracker.entity.Job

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
}