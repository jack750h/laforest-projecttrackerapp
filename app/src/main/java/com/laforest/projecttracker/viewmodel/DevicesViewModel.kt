package com.laforest.projecttracker.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.laforest.projecttracker.database.AppDatabase
import com.laforest.projecttracker.entity.Devices
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class DevicesViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getDatabase(application)
    private val deviceDao = db.deviceDao()

    fun getDeviceBySerial(device: String, callback: (Devices?) -> Unit) {
        viewModelScope.launch {
            val stationDevice = withContext(Dispatchers.IO) {
                deviceDao.getDevice(device)
            }
            callback(stationDevice)
        }
    }

    suspend fun deviceExistBySerial(serial: String): Boolean {
        return withContext(Dispatchers.IO) {
            deviceDao.deviceSerialExist(serial)
        }
    }

    suspend fun getSimilarDeviceNames(name: String, id: Int): List<Devices> {
        return withContext(Dispatchers.IO) {
            deviceDao.getSimilarDeviceNames(name, id)
        }
    }

    suspend fun getAllOtherDevices(id: Int): List<Devices> {
        return withContext(Dispatchers.IO) {
            deviceDao.getAllOtherDevices(id)
        }
    }



}
