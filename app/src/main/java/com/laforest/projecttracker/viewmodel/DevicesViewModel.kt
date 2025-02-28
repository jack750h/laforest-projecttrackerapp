package com.laforest.projecttracker.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.laforest.projecttracker.database.AppDatabase
import com.laforest.projecttracker.entity.Devices
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch

class DevicesViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getDatabase(application)
    private val deviceDao = db.deviceDao()

    fun getDeviceBySerial(device: String, callback: (Devices?) -> Unit) {
        viewModelScope.launch {
            val stationDevice = deviceDao.getDevice(device).firstOrNull()
            callback(stationDevice)
        }
    }
}
