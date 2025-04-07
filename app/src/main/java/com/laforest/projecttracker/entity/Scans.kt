package com.laforest.projecttracker.entity

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName

@Entity(tableName = "Scans")
data class Scans(

    @SerializedName("ID")
    @ColumnInfo("ID")
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    @SerializedName("EmplNo")
    @ColumnInfo("EmplNo")
    val EmplNo: Int,

    @SerializedName("CardNo")
    @ColumnInfo("CardNo")
    val CardNo: Int,

    @SerializedName("JobNo")
    @ColumnInfo("JobNo")
    val JobNo: Int,

    @SerializedName("DashNo")
    @ColumnInfo("DashNo")
    val DashNo: Int,

    @SerializedName("StageNo")
    @ColumnInfo("StageNo")
    val StageNo: Int,

    @SerializedName("Status")
    @ColumnInfo("Status")
    var Status: String,

    @SerializedName("RecDateTime")
    @ColumnInfo("RecDateTime")
    val RecDateTime: String,

    @SerializedName("DeviceID")
    @ColumnInfo("DeviceID")
    val DeviceID: Int,

    @SerializedName("SyncStatus")
    @ColumnInfo("SyncStatus")
    val SyncStatus: Int,

    @SerializedName("InCharge")
    @ColumnInfo("InCharge")
    val InCharge: Int,

)

data class ScanWithEmployee(
    @Embedded val scan: Scans,
    @Embedded val employee: Employee,
    val JobName: String,
    val DashName: String,
    val StageName: String
)