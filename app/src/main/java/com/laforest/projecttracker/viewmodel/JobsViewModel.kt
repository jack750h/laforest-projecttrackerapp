package com.laforest.projecttracker.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.laforest.projecttracker.database.AppDatabase
import com.laforest.projecttracker.entity.DashWithStages
import com.laforest.projecttracker.entity.Job
import com.laforest.projecttracker.entity.JobQueue
import com.laforest.projecttracker.entity.JobWithDashes
import com.laforest.projecttracker.entity.JobWithDashesAndStages
import com.laforest.projecttracker.entity.JobWithDetails
import kotlinx.coroutines.launch

class JobsViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getDatabase(application)
    private val jobsDao = db.jobDao()
    private val jobDashDao = db.jobDashDao()
    private val dropdownDao = db.jobDropDownDao()
    //var jobs: List<Job> = emptyList()
    var jobs: List<JobWithDetails> = emptyList()

    fun getJobs(device:Int, callback: (List<JobWithDetails>) -> Unit) {
        viewModelScope.launch {
//            val jobList = jobsDao.getJobsByStageCategory(device)
//            jobs = jobList
//            callback(jobList)
//            val dataset = getJobsWithDashesAndFilteredStages(device)
//            println("JOBS AND DASH DATA :$dataset")
//
//
//            val jobList = jobsDao.getJobsWithDash(device)
//            jobs = jobList
//            callback(jobList)

            val jobList = dropdownDao.getJobDetails(device)
            jobs = jobList
            callback(jobList)
        }
    }

    fun getJobsQueue(callback: (List<JobQueue>) -> Unit) {

    }

    suspend fun getJobsWithDashesAndFilteredStages(category: Int): List<JobWithDashes> {
        val jobs = jobDashDao.getJobsWithDashes()
        return jobs.map { job ->
            val filteredDashes = job.dashes.map { dash ->
                val stages = jobDashDao.getStagesForDashByCategory(dash.dash.dashId, category)
                DashWithStages(dash.dash, stages)
            }
            JobWithDashes(job.job, filteredDashes)
        }
    }
}
