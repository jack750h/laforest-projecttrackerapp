package com.laforest.projecttracker.entity

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Relation
import com.google.gson.annotations.SerializedName

@Entity(tableName = "Dash")
data class Dash(
    @SerializedName("DashID")
    @ColumnInfo("DashID")
    @PrimaryKey(autoGenerate = false)
    val dashId: Int,

    @SerializedName("JobID")
    @ColumnInfo("JobID")
    val jobId: Int,

    @SerializedName("DashName")
    @ColumnInfo("DashName")
    val dashName: String,

    @SerializedName("Description")
    @ColumnInfo("Description")
    val description: String,

    @SerializedName("CompletionDate")
    @ColumnInfo("CompletionDate")
    val completionDate: String,

    @SerializedName("StatusID")
    @ColumnInfo("StatusID")
    val status: Int,

    @SerializedName("Deleted")
    @ColumnInfo("Deleted")
    val deleted: Boolean,
)

data class DashWithStages(
    @Embedded val dash: Dash,
    @Relation(
        parentColumn = "DashID",
        entityColumn = "DashID"
    )
    val stages: List<Stage>
)

data class DashWithListOfStages(
    @Embedded val dash: Dash,

    @Relation(
        parentColumn = "DashID",
        entityColumn = "DashID",
        entity = Stage::class,
        projection = ["StageID", "StageName", "Description"]
    )
    val stages: List<StageWithFilter>
)
