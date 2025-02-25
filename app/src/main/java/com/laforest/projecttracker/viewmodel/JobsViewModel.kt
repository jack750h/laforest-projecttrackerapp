package com.laforest.projecttracker.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.laforest.projecttracker.database.AppDatabase
import com.laforest.projecttracker.entity.Job
import kotlinx.coroutines.launch

class JobsViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getDatabase(application)
    private val jobsDao = db.jobDao()

    fun getJobs(callback: (List<Job>) -> Unit) {
        viewModelScope.launch {
            val jobs = jobsDao.getAllJobs()
            callback(jobs)
        }
    }
}
