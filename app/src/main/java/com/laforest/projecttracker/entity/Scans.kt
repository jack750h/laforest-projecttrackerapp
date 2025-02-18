package com.laforest.projecttracker.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName

@Entity(tableName = "Scans")
data class Scans(

    @SerializedName("ID")
    @ColumnInfo("ID")
    @PrimaryKey(autoGenerate = true)
    val id: Int,

    @SerializedName("EmplNo")
    @ColumnInfo("EmplNo")
    val emplNo: Int,

    @SerializedName("CardNo")
    @ColumnInfo("CardNo")
    val cardNo: Int,

    @SerializedName("JobNo")
    @ColumnInfo("JobNo")
    val jobNo: Int,

    @SerializedName("DashNo")
    @ColumnInfo("DashNo")
    val dashNo: Int,

    @SerializedName("StageNo")
    @ColumnInfo("StageNo")
    val stageNumber: Int,

    @SerializedName("Status")
    @ColumnInfo("Status")
    val status: String,

    @SerializedName("RecDateTime")
    @ColumnInfo("RecDateTime")
    val recDateTime: String,

    @SerializedName("State")
    @ColumnInfo("State")
    val state: Int,

)