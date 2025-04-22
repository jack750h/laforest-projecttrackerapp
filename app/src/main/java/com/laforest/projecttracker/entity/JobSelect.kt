package com.laforest.projecttracker.entity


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
