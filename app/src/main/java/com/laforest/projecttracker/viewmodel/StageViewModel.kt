package com.laforest.projecttracker.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.laforest.projecttracker.database.AppDatabase
import com.laforest.projecttracker.entity.DashAndStageDetails
import com.laforest.projecttracker.entity.Stage
import com.laforest.projecttracker.entity.StageDetails
import kotlinx.coroutines.launch

class StageViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getDatabase(application)
    private val stageDao = db.stageDao()
    private val dropdownDao = db.jobDropDownDao()
    var stages: List<Stage> = emptyList()
    var stageWithDetails: List<StageDetails> = emptyList()

    fun getAllStage(callback: (List<Stage>) -> Unit) {
        viewModelScope.launch {
            val stageList = stageDao.getAllStage()
            stages = stageList
            callback(stageList)
        }
    }

    fun getStageByDash(dashId: Int, deviceId: Int, callback: (List<StageDetails>) -> Unit) {
        viewModelScope.launch {
//            val stageList = stageDao.getAllStageByDashId(stageID)
//            stages = stageList
//            callback(stageList)

            val stageList = dropdownDao.getStagesByDashAndCategory(dashId, deviceId)
            stageWithDetails = stageList
            callback(stageList)
        }
    }

}
