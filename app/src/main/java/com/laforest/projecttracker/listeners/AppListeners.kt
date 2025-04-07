package com.laforest.projecttracker.listeners

import com.laforest.projecttracker.entity.Devices
import com.laforest.projecttracker.entity.Employee
import com.laforest.projecttracker.entity.ScanStatus

interface AppListeners {
    fun updateUI() {}
    fun onPinSuccess() {}
    fun onScanUser(status: ScanStatus, cardNo: String) {}
    suspend fun onRegistrationSuccess(device: Devices) {}
    suspend fun signInCallBack(msg: String,
                               status: String,
                               user1: Int?,
                               emplNo1: Int?,
                               user2: Int?,
                               emplNo2: Int?) {}
}