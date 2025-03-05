package com.laforest.projecttracker.listeners

import com.laforest.projecttracker.entity.Devices
import com.laforest.projecttracker.entity.Employee

interface AppListeners {
    fun updateUI() {}
    fun onPinSuccess() {}
    suspend fun onRegistrationSuccess(device: Devices) {}
    suspend fun signInCallBack(msg: String,
                               status: String,
                               user1: Int?,
                               emplNo1: Int?,
                               user2: Int?,
                               emplNo2: Int?) {}
}