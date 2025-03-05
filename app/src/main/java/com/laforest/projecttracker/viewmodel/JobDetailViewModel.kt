package com.laforest.projecttracker.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.laforest.projecttracker.api_classes.APIClient
import com.laforest.projecttracker.database.AppDatabase
import com.laforest.projecttracker.entity.Dash
import com.laforest.projecttracker.entity.Job
import com.laforest.projecttracker.entity.JobQueue

import com.laforest.projecttracker.entity.Stage
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch

class JobDetailViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getDatabase(application)
    private val scansDao = db.scansDao()
    private val jobsDao = db.jobDao()
    private val app = application
    private var client = APIClient(db)

    private var job: Job? = null
    private var dash: Dash? = null
    private var stage: Stage? = null

    var cardNo: Int = 0
    var deviceID: Int = 0
    var jobNo: Int = 0
    var dashNo: Int = 0
    var stageNo: Int = 0
    var employeeNo: Int = 0
    var stationName: String = ""

    fun getAllJobQueue(callback: (List<JobQueue>) -> Unit) {
        viewModelScope.launch {
            val jobQueues = jobsDao.getAllJobsOrderedByJobOrder()
            callback(jobQueues)
        }
    }

}