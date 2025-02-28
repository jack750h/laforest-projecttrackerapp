package com.laforest.projecttracker.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.laforest.projecttracker.ProjectTracker
import com.laforest.projecttracker.adapters.ScanRequest
import com.laforest.projecttracker.api_classes.APIClient
import com.laforest.projecttracker.common.AppConnectivity
import com.laforest.projecttracker.common.Utils
import com.laforest.projecttracker.common.Utils.localDateTimeToString
import com.laforest.projecttracker.database.AppDatabase

import com.laforest.projecttracker.entity.Scans
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.util.Date

class ScansViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getDatabase(application)
    private val scansDao = db.scansDao()
    private val app = application
    private var client = APIClient(db)

    var cardNo: Int = 0
    var deviceID: Int = 0
    var jobNo: Int = 0
    var dashNo: Int = 0
    var stageNo: Int = 0
    var employeeNo: Int = 0
    var stationName: String = ""
    var jobName: String = ""
    var dashName: String = ""
    var stageName: String = ""

    private fun insertScan(scan: ScanRequest, callback: (Scans?) -> Unit) {
        viewModelScope.launch {
            val scanData = Scans(
                EmplNo = scan.EmplNo,
                CardNo = scan.CardNo,
                JobNo = scan.JobNo,
                DashNo = scan.DashNo,
                StageNo = scan.StageNo,
                Status = scan.Status,
                RecDateTime = scan.RecDateTime,
                DeviceID = scan.DeviceID,
                SyncStatus = scan.SyncStatus
            )
            val insertedId = scansDao.addNewScan(scanData)
            val insertedScan = scansDao.getScanById(insertedId) // Fetch the inserted scan

            //sync to backend if there is connectivity
            if (AppConnectivity.isOnline(app.applicationContext)) {
               val success = client.requestCreateScan(scan)
                if (success) {
                    scansDao.updateScan(insertedId, 1)
                }
            }

            callback(insertedScan)
        }
    }

    fun saveScan(status: String) {
        val date = Date()
        println(localDateTimeToString(date))
        val request = ScanRequest(
            employeeNo,
            cardNo,
            jobNo,
            dashNo,
            stageNo, status,
            localDateTimeToString(date),
            deviceID,
            0)
        insertScan(request) { res ->
            println("Scan response $res")
        }
    }
}