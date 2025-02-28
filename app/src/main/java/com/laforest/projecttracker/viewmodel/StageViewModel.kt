package com.laforest.projecttracker.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.laforest.projecttracker.database.AppDatabase
import com.laforest.projecttracker.entity.Dash
import com.laforest.projecttracker.entity.Stage
import kotlinx.coroutines.launch

class StageViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getDatabase(application)
    private val stageDao = db.stageDao()
    var stages: List<Stage> = emptyList()

    fun getAllStage(callback: (List<Stage>) -> Unit) {
        viewModelScope.launch {
            val stageList = stageDao.getAllStage()
            stages = stageList
            callback(stageList)
        }
    }

    fun getStageByDash(stageID: Int, callback: (List<Stage>) -> Unit) {
        viewModelScope.launch {
            val stageList = stageDao.getAllStageByDashId(stageID)
            stages = stageList
            callback(stageList)
        }
    }

}
