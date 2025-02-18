package com.laforest.projecttracker.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName

@Entity(tableName = "Job")
data class Job(
    @SerializedName("JobID")
    @ColumnInfo("JobID")
    @PrimaryKey(autoGenerate = false)
    val JobID: Int,

    @SerializedName("JobName")
    @ColumnInfo("JobName")
    val JobName: String,

    @SerializedName("ClientName")
    @ColumnInfo("ClientName")
    val ClientName: String,

    @SerializedName("CompletionDate")
    @ColumnInfo("CompletionDate")
    val CompletionDate: String
)
