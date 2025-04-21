package com.laforest.projecttracker.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

//@Entity(tableName = "Job")
//data class JobDropDown(
//    @PrimaryKey val JobID: Int,
//    val JobName: String,
//    val ClientName: String
//)
//
//@Entity(tableName = "Dash")
//data class DashDropDOwn(
//    @PrimaryKey val DashID: Int,
//    val JobID: Int,
//    val DashName: String
//)
//
//@Entity(tableName = "Stage")
//data class StageDropdown(
//    @PrimaryKey val StageID: Int,
//    val DashID: Int,
//    val StageName: String,
//    val Category: Int
//)

data class JobWithDetails(
    val JobID: Int,
    val JobName: String,
    val ClientName: String,
    val DashIDs: String,
    val DashNames: String,
    val StageIDs: String,
    val StageNames: String,
    val Category: Int
)

data class DashAndStageDetails(
    val DashID: Int,
    val DashName: String,
    val DashDescription: String,
    val DashStatus: Int,
    val StageID: Int,
    val StageName: String,
    val Category: Int,
    val StageDescription: String
)

data class StageDetails(
    val StageID: Int,
    val StageName: String,
    val Category: Int,
    val StageDescription: String
)
