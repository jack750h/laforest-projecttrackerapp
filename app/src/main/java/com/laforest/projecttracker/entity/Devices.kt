package com.laforest.projecttracker.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName

@Entity(tableName = "Devices")
data class Devices(
    @SerializedName("id")
    @ColumnInfo("id")
    @PrimaryKey(autoGenerate = false)
    val id: Int,

    @SerializedName("Name")
    @ColumnInfo("Name")
    val Name: String,

    @SerializedName("IP")
    @ColumnInfo("IP")
    val IP: String,

    @SerializedName("DeviceSerialNo")
    @ColumnInfo("DeviceSerialNo")
    val DeviceSerialNo: String,

)