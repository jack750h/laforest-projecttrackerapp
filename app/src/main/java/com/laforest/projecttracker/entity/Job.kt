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
    val CompletionDate: String,

    @SerializedName("CreationDate")
    @ColumnInfo("CreationDate")
    val CreationDate: String,

    @SerializedName("StatusID")
    @ColumnInfo("StatusID")
    val StatusID: Int,

    @SerializedName("HoldDate")
    @ColumnInfo("HoldDate")
    val HoldDate: String,

    @SerializedName("HoldReason")
    @ColumnInfo("HoldReason")
    val HoldReason: String,

    @SerializedName("OrderSort")
    @ColumnInfo("OrderSort")
    val OrderSort: Int,

    @SerializedName("Deleted")
    @ColumnInfo("Deleted")
    val Deleted: Boolean,
)
