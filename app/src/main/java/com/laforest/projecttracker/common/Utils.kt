package com.laforest.projecttracker.common

import android.content.Context
import android.widget.Toast
import com.laforest.projecttracker.api_classes.RetrofitClient.apiService
import com.laforest.projecttracker.database.AppDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object Utils {
    suspend fun syncData(context: Context, appDatabase: AppDatabase) {
        withContext(Dispatchers.IO) {
            try {
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Downloading data...", Toast.LENGTH_SHORT).show()
                }

                // Sync Jobs
                val jobResponse = apiService.getJobs()
                if (jobResponse.isSuccessful) {
                    val jobList = jobResponse.body()
                    jobList?.forEach { job ->
                        if (appDatabase.jobDao().jobExists(job.JobID)) {
                            appDatabase.jobDao().updateJob(job.JobID, job.JobName, job.ClientName, job.CompletionDate, job.StatusID, job.HoldDate, job.HoldReason, job.OrderSort, job.Deleted)
                        } else {
                            appDatabase.jobDao().insertJob(job.JobID, job.JobName, job.ClientName, job.CompletionDate, job.CreationDate, job.StatusID, job.HoldDate, job.HoldReason, job.OrderSort, job.Deleted)
                        }
                    }
                }

                // Sync Dashes
                val dashResponse = apiService.getDashes()
                if (dashResponse.isSuccessful) {
                    val dashList = dashResponse.body()
                    dashList?.forEach { dash ->
                        if (appDatabase.dashDao().dashExists(dash.dashId)) {
                            appDatabase.dashDao().updateDash(dash.dashId, dash.jobId, dash.dashName, dash.description, dash.completionDate)
                        } else {
                            appDatabase.dashDao().insertDash(dash.dashId, dash.jobId, dash.dashName, dash.description, dash.completionDate)
                        }
                    }
                }

                // Sync Stages
                val stageResponse = apiService.getStages()
                if (stageResponse.isSuccessful) {
                    val stageList = stageResponse.body()
                    stageList?.forEach { stage ->
                        if (appDatabase.stageDao().stageExists(stage.stageId)) {
                            appDatabase.stageDao().updateStage(stage.stageId, stage.dashId, stage.stageName, stage.description, stage.startDate, stage.completionDate)
                        } else {
                            appDatabase.stageDao().insertStage(stage.stageId, stage.dashId, stage.stageName, stage.description, stage.startDate, stage.completionDate)
                        }
                    }
                }

                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Sync completed successfully", Toast.LENGTH_SHORT).show()
                }

            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Sync failed: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}