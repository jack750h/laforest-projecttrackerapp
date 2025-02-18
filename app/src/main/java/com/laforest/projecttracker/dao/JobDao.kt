package com.laforest.projecttracker.dao

import androidx.room.Dao
import androidx.room.Query
import com.laforest.projecttracker.entity.Job

@Dao
interface JobDao {
    @Query("INSERT INTO Job(JobID, JobName, ClientName, CompletionDate) VALUES (:jobId, :jobName, :clientName, :completionDate)")
    suspend fun insertJob(jobId: Int, jobName: String, clientName: String, completionDate: String)

    @Query("UPDATE Job SET JobName = :jobName, ClientName = :clientName, CompletionDate = :completionDate WHERE JobID = :jobId")
    suspend fun updateJob(jobId: Int, jobName: String, clientName: String, completionDate: String)

    @Query("SELECT EXISTS(SELECT 1 FROM Job WHERE JobID = :jobId)")
    suspend fun jobExists(jobId: Int): Boolean

    @Query("SELECT * FROM Job ORDER BY JobID DESC")
    suspend fun selectJobs(): List<Job>
}