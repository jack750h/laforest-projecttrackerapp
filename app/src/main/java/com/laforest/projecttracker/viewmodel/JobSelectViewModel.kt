package com.laforest.projecttracker.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.laforest.projecttracker.api_classes.APIClient
import com.laforest.projecttracker.database.AppDatabase


class JobSelectViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getDatabase(application)
    private val scansDao = db.scansDao()
    private val jobsDao = db.jobDao()
    private val app = application
    private var client = APIClient(db)


    var cardNo: Int = 0
    var deviceID: Int = 0
    var jobNo: Int = 0
    var dashNo: Int = 0
    var stageNo: Int = 0
    var employeeNo: Int = 0
    var stationName: String = ""
    var device_id = 0
    var status = ""
    var userJobNo: Int = 0
    var userDashNo: Int = 0
    var userStageNo: Int = 0

}