package com.laforest.projecttracker.dao
import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import com.laforest.projecttracker.entity.DashAndStageDetails
import com.laforest.projecttracker.entity.JobDashResult
import com.laforest.projecttracker.entity.JobWithDashes
import com.laforest.projecttracker.entity.JobWithDetails
import com.laforest.projecttracker.entity.Stage
import com.laforest.projecttracker.entity.StageDetails

@Dao
interface JobSelectDropdownDao {

    @Transaction
    @Query("""
        SELECT 
            j.JobID, 
            j.JobName, 
            j.ClientName,
            GROUP_CONCAT(d.DashID, ', ') AS DashIDs,
            GROUP_CONCAT(d.DashName, ', ') AS DashNames,
            GROUP_CONCAT(s.StageID, ', ') AS StageIDs,
            GROUP_CONCAT(s.StageName, ', ') AS StageNames,
            s.Category
        FROM Job j
        INNER JOIN Dash d ON j.JobID = d.JobID
        INNER JOIN Stage s ON d.DashID = s.DashID
        WHERE s.Category = :deviceId AND j.Deleted = 0
        GROUP BY 
            j.JobID, 
            j.JobName, 
            j.ClientName,
            s.Category
    """)
    suspend fun getJobDetails(deviceId: Int): List<JobWithDetails>

    @Query("""
        SELECT 
            d.DashID, 
            d.DashName, 
            d.Description AS DashDescription,
            d.StatusID AS DashStatus,
            s.StageID, 
            s.StageName,
            s.Category,
            s.Description AS StageDescription
        FROM Dash d
        INNER JOIN Stage s ON d.DashID = s.DashID
        WHERE d.JobID = :jobID 
          AND s.Category = :category AND d.Deleted = 0
    """)
    suspend fun getDashAndStageDetails(jobID: Int, category: Int): List<DashAndStageDetails>

    @Query("""
        SELECT 
            s.StageID, 
            s.StageName, 
            s.Category,
            s.Description AS StageDescription
        FROM Stage s
        WHERE s.DashID = :dashID 
          AND s.Category = :category AND s.Deleted = 0
    """)
    suspend fun getStagesByDashAndCategory(
        dashID: Int,
        category: Int
    ): List<StageDetails>
}


@Dao
interface JobDashDao {
    @Query("""
        SELECT DISTINCT 
            j.JobID AS JobID, 
            j.JobName AS JobName, 
            j.ClientName AS ClientName,
            d.DashID AS DashID, 
            d.DashName AS DashName, 
            d.Description AS DashDescription,
            d.StatusID AS DashStatus,
            s.StageID as StageID,
            s.StageName as StageName,
            s.Description as StageDescription
        FROM Job j
        INNER JOIN Dash d ON j.JobID = d.JobID
        INNER JOIN Stage s ON d.DashID = s.DashID
        WHERE s.Category = :deviceID
    """)
    suspend fun getJobDashResults(deviceID: Int): List<JobDashResult>

    @Transaction
    @Query("SELECT * FROM Job")
    suspend fun getJobsWithDashes(): List<JobWithDashes>

    @Query("SELECT * FROM Stage WHERE DashID = :dashId AND Category = :category")
    suspend fun getStagesForDashByCategory(dashId: Int, category: Int): List<Stage>
}
