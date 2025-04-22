package com.laforest.projecttracker.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.gson.annotations.SerializedName

@Entity(tableName = "Stage")
data class Stage(
    @SerializedName("StageID")
    @ColumnInfo("StageID")
    @PrimaryKey(autoGenerate = false)
    val stageId: Int,

    @SerializedName("DashID")
    @ColumnInfo("DashID")
    val dashId: Int,

    @SerializedName("StageName")
    @ColumnInfo("StageName")
    val stageName: String,

    @SerializedName("Description")
    @ColumnInfo("Description")
    val description: String,

    @SerializedName("StartDate")
    @ColumnInfo("StartDate")
    val startDate: String,

    @SerializedName("CompletionDate")
    @ColumnInfo("CompletionDate")
    val completionDate: String,

    @SerializedName("StatusID")
    @ColumnInfo("StatusID")
    val status: Int,

    @SerializedName("Category")
    @ColumnInfo("Category")
    val category: Int,

    @SerializedName("Deleted")
    @ColumnInfo("Deleted")
    val deleted: Boolean,

)

data class StageWithFilter(
    val StageID: Int,
    val StageName: String,
    val Description: String
)