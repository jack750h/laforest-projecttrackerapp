package com.laforest.projecttracker.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.laforest.projecttracker.database.AppDatabase
import com.laforest.projecttracker.entity.Job
import com.laforest.projecttracker.entity.JobQueue
import kotlinx.coroutines.launch

class JobsViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getDatabase(application)
    private val jobsDao = db.jobDao()
    var jobs: List<Job> = emptyList()

    fun getJobs(callback: (List<Job>) -> Unit) {
        viewModelScope.launch {
            val jobList = jobsDao.getAllJobs()
            jobs = jobList
            callback(jobList)
        }
    }

    fun getJobsQueue(callback: (List<JobQueue>) -> Unit) {

    }
}
