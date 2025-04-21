package com.laforest.projecttracker.entity

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Relation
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

data class JobWithDashesAndStages(
    @Embedded val job: Job,
    @Relation(
        parentColumn = "JobID",
        entityColumn = "JobID",
        entity = Dash::class
    )
    val dashesWithStages: List<DashWithStages>
)

data class JobWithDashes(
    @Embedded val job: Job,

    @Relation(
        parentColumn = "JobID",
        entityColumn = "JobID",
        entity = Dash::class
    )
    val dashes: List<DashWithStages>
)

data class JobDashResult(
    val JobID: Int,
    val JobName: String,
    val ClientName: String,
    val DashID: Int,
    val DashName: String,
    val DashDescription: String,
    val DashStatus: Int,
    val StageID: Int,
    val StageName: String,
    val StageDescription: String,
)
