package com.laforest.projecttracker.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.laforest.projecttracker.ProjectTracker
import com.laforest.projecttracker.adapters.ScanDetails
import com.laforest.projecttracker.adapters.ScanRequest
import com.laforest.projecttracker.api_classes.APIClient
import com.laforest.projecttracker.common.AppConnectivity
import com.laforest.projecttracker.common.DataSync
import com.laforest.projecttracker.common.Utils
import com.laforest.projecttracker.common.Utils.localDateTimeToString
import com.laforest.projecttracker.database.AppDatabase
import com.laforest.projecttracker.entity.Employee

import com.laforest.projecttracker.entity.Scans
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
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
                SyncStatus = scan.SyncStatus,
                InCharge = scan.InCharge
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

    fun saveScan(cardNo: Int,
                 employeeNo: Int,
                 jobNo: Int,
                 dashNo: Int,
                 stageNo: Int,
                 status: String,
                 deviceID: Int,
                 inCharge: Int = 0,
                 callback: (Scans?) -> Unit){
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
            0, inCharge)
        insertScan(request) { res ->
            callback(res)
            println("Scan response $res")
        }

    }

    suspend fun scanExist(status: String): Boolean {
        return withContext(Dispatchers.IO) {
            scansDao.scanExistForUser(cardNo, jobNo, dashNo, stageNo, status)
        }
    }

    suspend fun isScanExistForEmployee(cardNo: Int, status: String): Boolean {
        return withContext(Dispatchers.IO) {
            scansDao.scanExistForUser(cardNo, jobNo, dashNo, stageNo, status)
        }
    }

    suspend fun isEmployeeInCharge(cardNo: Int): Boolean {
        return scansDao.userIsInCharge(cardNo, jobNo, dashNo, stageNo)
    }

    suspend fun hasMoreUserToThisJob(status: String): Boolean {
        return scansDao.hasTodayScans(jobNo, dashNo, stageNo, status)
    }

   fun updateScanIncharge(cardNo: Int,
                           jobNo: Int,
                           dashNo: Int,
                           stageNo: Int,
                           status: String,
                           inCharge: Int) {
       viewModelScope.launch {
           scansDao.updateScanInCharge(cardNo, jobNo, dashNo, stageNo, status, inCharge)
       }
    }

    private suspend fun getUnSyncScans(): List<Scans> {
        return withContext(Dispatchers.IO) {
            scansDao.getUnSyncScans(syncStatus = 0)
        }
    }

    private suspend fun getAllUserLoggedIn():List<Int> {
        return withContext(Dispatchers.IO) {
            scansDao.getListOfUsersWhoSignIn(jobNo, dashNo, stageNo, 0)
        }
    }

    suspend fun hasMoreUserLoggedIn(): Boolean {
        //return getAllUserLoggedIn().any { it == cardNo }
//        return getAllUserLoggedIn()
//            .size > 1

        return getAllUserLoggedIn().isNotEmpty()
    }

    suspend fun updateScansStatus(jobID: Int, dashId: Int, stageId: Int, status: String): Boolean {
        val updatedCount = scansDao.batchUpdateScans(jobID, dashId, stageId,status)
        return updatedCount > 0
    }

    fun clearScansTable() {
        viewModelScope.launch {
            scansDao.deleteOldRecords(1)
        }
    }

    fun deleteScanRecordOfUser(card: Int, job: Int, dash: Int, stage: Int) {
        viewModelScope.launch {
            scansDao.deleteScanRecords(1, card, job, dash, stage)
        }
    }

    suspend fun batchInsertScans(jobID: Int, dashId: Int, stageId: Int, status: String): Boolean {
        val scansToInsert = scansDao.getScansToUpdate(jobID, dashId, stageId)
        if (scansToInsert.isEmpty()) return false
        val date = Date()
        val newScans = scansToInsert.map { scan ->
            scan.copy(id = 0, Status = status, RecDateTime = localDateTimeToString(date), InCharge = 0, SyncStatus = 0)
        }
        val insertedIds = scansDao.batchInsertScans(newScans)
        return insertedIds.any { it != -1L }
    }

    suspend fun syncScans() {
        DataSync.syncScans()
    }

    fun getScanDetailsOfUser(cardNo: String, status: String, callback: (ScanDetails?) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            val mScans = scansDao.getScanDetailsByCardNumber(cardNo, status)
            withContext(Dispatchers.Main) {
                callback(mScans)
            }
        }
    }
}