package com.laforest.projecttracker.adapters

data class NewDeviceRequest(
    val Name: String,
    val DeviceSerialNo: String,
    val IP: String
)

data class UpdateDeviceRequest(
    val id: Int,
    val DeviceSerialNo: String,
    val IP: String
)