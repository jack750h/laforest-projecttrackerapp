package com.laforest.projecttracker.api_classes

import android.accounts.NetworkErrorException
import com.google.gson.JsonParseException
import com.laforest.projecttracker.ProjectTracker
import com.laforest.projecttracker.adapters.NewDeviceRequest
import com.laforest.projecttracker.adapters.ScanRequest
import com.laforest.projecttracker.adapters.UpdateDeviceRequest
import com.laforest.projecttracker.common.AppConnectivity
import com.laforest.projecttracker.common.Utils.localDateTimeToString
import com.laforest.projecttracker.database.AppDatabase
import com.laforest.projecttracker.entity.Dash
import com.laforest.projecttracker.entity.Devices
import com.laforest.projecttracker.entity.Employee
import com.laforest.projecttracker.entity.Job
import com.laforest.projecttracker.entity.JobQueue
import com.laforest.projecttracker.entity.Scans
import com.laforest.projecttracker.entity.Stage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject


class APIClient(private val db: AppDatabase) {

    private val apiService = RetrofitClient.apiService

    init {
        println("APIClient initialized")

    }

    //fetch jobs
    suspend fun fetchJobsFromAPI(): List<Job> {
        return withContext(Dispatchers.IO) {
            val response = apiService.getJobs()
            val rawJson = response.errorBody()?.string() ?: response.body()?.toString()

            println("fetch jobs response: $rawJson")

            if (!response.isSuccessful) {
                throw handleAPIError(rawJson.toString())
            }

            // Parse JSON response
            val jobs = response.body() ?: throw Exception("Empty response from server")

            jobs.forEach { job ->
                if (db.jobDao().jobExists(job.JobID)) {
                    db.jobDao().updateJob(
                        job.JobID, job.JobName, job.ClientName, job.CompletionDate,
                        job.StatusID, job.HoldDate, job.HoldReason, job.OrderSort, job.Deleted
                    )
                } else {
                    db.jobDao().insertJob(
                        job.JobID, job.JobName, job.ClientName, job.CompletionDate,
                        job.CreationDate, job.StatusID, job.HoldDate, job.HoldReason,
                        job.OrderSort, job.Deleted
                    )
                }
            }

            return@withContext jobs
        }
    }

    //fetch all devices
    suspend fun fetchDevicesFromAPI(): List<Devices> {
        return withContext(Dispatchers.IO) {
            val response = apiService.getDevices()
            val rawJson = response.errorBody()?.string() ?: response.body()?.toString()

            println("fetch jobs response: $rawJson")

            if (!response.isSuccessful) {
                throw handleAPIError(rawJson.toString())
            }

            // Parse JSON response
            val devices = response.body() ?: throw Exception("Empty response from server")

            devices.forEach { device ->
                if (db.deviceDao().deviceExist(device.id)) {
                    db.deviceDao().updateDevice(device.id, device.DeviceSerialNo,device.IP)
                } else {
                    db.deviceDao().insertDevice(device.DeviceSerialNo, device.Name, device.IP)
                }
            }

            return@withContext devices
        }
    }

    //create new Device
    suspend fun requestCreateNewDevice(name: String, serial: String, ip: String): Devices {
        return withContext(Dispatchers.IO) {
            val response = apiService.createNewDevice(NewDeviceRequest(name, serial, ip))
            val rawJson = response.errorBody()?.string() ?: response.body()?.toString()

            if (!response.isSuccessful) {
                throw handleAPIError(rawJson.toString())
            }

            // Parse JSON response
            val device = response.body() ?: throw Exception("Empty response from server")
            db.deviceDao().insertDevice(device.DeviceSerialNo, device.Name, device.IP)
            return@withContext device
        }
    }

    //update existing device
    suspend fun requestUpdateDevice(id: Int, serial: String, ip: String): Devices {
        return withContext(Dispatchers.IO) {
            val response = apiService.updateDevice(UpdateDeviceRequest(id, serial, ip))
            val rawJson = response.errorBody()?.string() ?: response.body()?.toString()

            if (!response.isSuccessful) {
                throw handleAPIError(rawJson.toString())
            }

            // Parse JSON response
            val device = response.body() ?: throw Exception("Empty response from server")
            db.deviceDao().updateDevice(device.id, device.DeviceSerialNo,device.IP)
            return@withContext device
        }
    }

    //fetch Dashes
    suspend fun fetchDashesFromAPI(): List<Dash> {
        return withContext(Dispatchers.IO) {
            val response = apiService.getDashes()
            val rawJson = response.errorBody()?.string() ?: response.body()?.toString()

            println("fetch dashes response: $rawJson")

            if (!response.isSuccessful) {
                throw handleAPIError(rawJson.toString())
            }

            // Parse JSON response
            val dashes = response.body() ?: throw Exception("Empty response from server")

            dashes.forEach { dash ->
                if (db.dashDao().dashExists(dash.dashId)) {
                    db.dashDao().updateDash(
                        dash.dashId, dash.jobId, dash.dashName, dash.description,dash.completionDate, dash.status)
                } else {
                    db.dashDao().insertDash(
                        dash.dashId, dash.jobId, dash.dashName,dash.description, dash.completionDate, dash.status
                    )
                }
            }
            return@withContext dashes
        }
    }

    //fetch stages
    suspend fun fetchStagesFromAPI(): List<Stage> {
        return withContext(Dispatchers.IO) {
            val response = apiService.getStages()
            val rawJson = response.errorBody()?.string() ?: response.body()?.toString()

            println("fetch stages response: $rawJson")

            if (!response.isSuccessful) {
                throw handleAPIError(rawJson.toString())
            }
            // Parse JSON response
            val stages = response.body() ?: throw Exception("Empty response from server")
            stages.forEach { stage ->
                if (db.stageDao().stageExists(stage.stageId)) {
                    db.stageDao().updateStage(
                        stage.stageId,
                        stage.dashId,
                        stage.stageName,
                        stage.description,
                        stage.startDate,
                        stage.completionDate,
                        stage.status,
                        stage.category)
                } else {
                    db.stageDao().insertStage(
                        stage.stageId,
                        stage.dashId,
                        stage.stageName,
                        stage.description,
                        stage.startDate,
                        stage.completionDate,
                        stage.status,
                        stage.category
                    )
                }
            }
            return@withContext stages
        }
    }

    //fetch jobs
    suspend fun fetchEmployeesFromAPI(): List<Employee> {
        return withContext(Dispatchers.IO) {
            val response = apiService.getAllEmployees()
            val rawJson = response.errorBody()?.string() ?: response.body()?.toString()

            println("fetch employee response: $rawJson")

            if (!response.isSuccessful) {
                throw handleAPIError(rawJson.toString())
            }

            // Parse JSON response
            val employees = response.body() ?: throw Exception("Empty response from server")

            employees.forEach { employee ->
                if (db.employeeDao().employeeExists(employee.employeeID)) {
                    db.employeeDao().updateEmployee(
                        employee.employeeID, employee.firstName, employee.lastName, employee.fullName,
                        employee.cardNumber, employee.enabled
                    )
                } else {
                    db.employeeDao().insertEmployee(
                        employee.employeeID, employee.firstName, employee.lastName, employee.fullName,
                        employee.cardNumber, employee.enabled
                    )
                }
            }

            return@withContext employees
        }
    }

    //request to add new scan
    suspend fun requestCreateScan(request: ScanRequest): Boolean {
        return withContext(Dispatchers.IO) {
            val response = apiService.syncNewScan(request)
            val rawJson = response.errorBody()?.string() ?: response.body()?.toString()
            println("requestCreateScan  response: $rawJson")
            if (!response.isSuccessful) {
                throw handleAPIError(rawJson.toString())
            }

            // Parse JSON response properly
            val jsonResponse = response.body() ?: throw Exception("Empty response from server")

            // Check success field in JSON response
            return@withContext jsonResponse.success
        }
    }

    //fetch jobQueue
    suspend fun fetchJobQueFromAPI(deviceId: Int): List<JobQueue> {
        return withContext(Dispatchers.IO) {
            val response = apiService.getJobQueue(deviceId)
            val rawJson = response.errorBody()?.string() ?: response.body()?.toString()

            println("fetch job queues response: $rawJson")

            if (!response.isSuccessful) {
                throw handleAPIError(rawJson.toString())
            }

            // Parse JSON response
            val jobQueues = response.body() ?: throw Exception("Empty response from server")

            jobQueues.forEach { job ->
                if (db.jobDao().jobQueExists(job.JobID, job.DashID, job.StageID)) {
                    db.jobDao().updateJobQueue(
                        job.JobID, job.JobName, job.JobOrder, job.DashName,
                        job.StageName, job.DashID, job.StageID
                    )
                } else {
                    db.jobDao().inserJobsQueue(
                        job.JobID, job.JobName, job.JobOrder, job.DashID,
                        job.DashName, job.DashOrder, job.StageID, job.StageName,
                        job.Category
                    )
                }
            }

            return@withContext jobQueues
        }

    }

    suspend fun syncScanData() {
        //sync to backend if there is connectivity
        if (AppConnectivity.isOnline(ProjectTracker.instance.applicationContext)) {
            val scans = db.scansDao().getUnSyncScans(0)
            if (scans.isNotEmpty()) {
                scans.forEach { scan ->
                    val scanRequest = ScanRequest(
                        scan.EmplNo,
                        scan.CardNo,
                        scan.JobNo,
                        scan.DashNo,
                        scan.StageNo,
                        scan.Status,
                        scan.RecDateTime,
                        scan.DeviceID,
                        scan.SyncStatus,
                        scan.InCharge)
                    val success = requestCreateScan(scanRequest)
                    if (success) {
                        db.scansDao().updateScan(scan.id.toLong(), 1)
                    }
                }
            }
        }

    }

    //Handle API error
    private fun handleAPIError(responseJson: String): Exception {
        val response = JSONObject(responseJson)
        val code = response.optInt("code", -1)
        val message = response.optString("message", "Unknown error")

        return when (code) {
            404 -> Exception("Jobs not found")
            500 -> Exception("Server error")
            else -> Exception("API call failed: $code - $message")
        }
    }

  // handle sync error
    fun handleSyncError(e: Exception): String {
        val errorMessage = when (e) {
            is JsonParseException -> "Invalid data format from server"
            is NetworkErrorException -> "Network connection error"
            else -> "Failed to sync jobs: ${e.localizedMessage}"
        }
        return errorMessage
    }
}
