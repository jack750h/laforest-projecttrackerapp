package com.laforest.projecttracker.adapters
import android.os.Parcelable
import kotlinx.parcelize.Parcelize

data class ScanRequest (val EmplNo: Int,
                        val CardNo: Int,
                        val JobNo: Int,
                        val DashNo: Int,
                        val StageNo: Int,
                        val Status: String,
                        val RecDateTime: String,
                        val DeviceID: Int,
                        val SyncStatus: Int,
                        val InCharge: Int) //for internal app usage

data class ScanResponse(
    val success: Boolean,
    val message: String,
    val data: Boolean
)

@Parcelize
data class ScanDetails(
    val JobNo: Int,
    val DashNo: Int,
    val StageNo: Int,
    val EmplNo: Int
) : Parcelable
