package com.laforest.projecttracker.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.laforest.projecttracker.database.AppDatabase
import com.laforest.projecttracker.entity.Dash
import com.laforest.projecttracker.entity.DashAndStageDetails
import com.laforest.projecttracker.entity.DashWithListOfStages
import kotlinx.coroutines.launch

class DashViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getDatabase(application)
    private val dashDao = db.dashDao()
    private val dropdownDao = db.jobDropDownDao()
    var dashes: List<Dash> = emptyList()
    var dashWithDetails: List<DashAndStageDetails> = emptyList()


    fun getAllDash(callback: (List<Dash>) -> Unit) {
        viewModelScope.launch {
            val dash = dashDao.getAllDash()
            dashes = dash
            callback(dash)
        }
    }

    fun getDashByJob(jobID: Int, device: Int, callback: (List<DashAndStageDetails>) -> Unit) {
        viewModelScope.launch {
//            val dash = dashDao.getAllDashByJob(jobID)
//            dashes = dash
//            callback(dash)

            val dash = dropdownDao.getDashAndStageDetails(jobID,device)
            dashWithDetails = dash
            callback(dashWithDetails)

        }
    }

}
