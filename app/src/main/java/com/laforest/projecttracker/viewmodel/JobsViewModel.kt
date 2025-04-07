package com.laforest.projecttracker.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.laforest.projecttracker.database.AppDatabase
import com.laforest.projecttracker.entity.Job
import com.laforest.projecttracker.entity.JobQueue
import com.laforest.projecttracker.entity.JobWithDashesAndStages
import kotlinx.coroutines.launch

class JobsViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getDatabase(application)
    private val jobsDao = db.jobDao()
    var jobs: List<Job> = emptyList()

    fun getJobs(device:Int, callback: (List<Job>) -> Unit) {
        viewModelScope.launch {
//            val jobList = jobsDao.getJobsByStageCategory(device)
//            jobs = jobList
//            callback(jobList)

            val jobList = jobsDao.getJobsWithDash(device)
            jobs = jobList
            callback(jobList)
        }
    }

    fun getJobsQueue(callback: (List<JobQueue>) -> Unit) {

    }
}
