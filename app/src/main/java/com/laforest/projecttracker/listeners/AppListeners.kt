package com.laforest.projecttracker.listeners

import com.laforest.projecttracker.entity.Devices

interface AppListeners {
    fun onPinSuccess() {

    }
    suspend fun onRegistrationSuccess(device: Devices) {

    }
}