package com.laforest.projecttracker.entity


import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName

@Entity(tableName = "JobQueue")
data class JobQueue(
    @SerializedName("ID")
    @ColumnInfo("ID")
    @PrimaryKey(autoGenerate = true)
    val ID: Int = 0,

    @SerializedName("JobID")
    @ColumnInfo("JobID")
    val JobID: Int,

    @SerializedName("JobName")
    @ColumnInfo("JobName")
    val JobName: String,

    @SerializedName("JobOrder")
    @ColumnInfo("JobOrder")
    val JobOrder: Int,

    @SerializedName("DashID")
    @ColumnInfo("DashID")
    val DashID: Int,

    @SerializedName("DashName")
    @ColumnInfo("DashName")
    val DashName: String,

    @SerializedName("DashOrder")
    @ColumnInfo("DashOrder")
    val DashOrder: Int,

    @SerializedName("StageID")
    @ColumnInfo("StageID")
    val StageID: Int,

    @SerializedName("StageName")
    @ColumnInfo("StageName")
    val StageName: String,

    @SerializedName("Category")
    @ColumnInfo("Category")
    val Category: Int
)