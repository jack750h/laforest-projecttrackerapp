package com.laforest.projecttracker.entity

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
enum class JobStatus: Parcelable {
    Pending,
    Active,
    OnHold,
    Completed
}
@Parcelize
enum class ScanStatus: Parcelable {
    IN,
    OUT,
    COMPLETE
}

@Parcelize
enum class ScanStatusNew: Parcelable {
    IN,
    OUT,
    COMPLETE
}