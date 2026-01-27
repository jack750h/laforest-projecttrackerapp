package com.laforest.projecttracker.api_classes

import android.accounts.NetworkErrorException
import com.google.gson.JsonParseException
import com.laforest.projecttracker.ProjectTracker
import com.laforest.projecttracker.R
import com.laforest.projecttracker.adapters.NewDeviceRequest
import com.laforest.projecttracker.adapters.ScanRequest
import com.laforest.projecttracker.adapters.UpdateDeviceRequest
import com.laforest.projecttracker.common.AppConnectivity
import com.laforest.projecttracker.common.Utils
import com.laforest.projecttracker.database.AppDatabase
import com.laforest.projecttracker.entity.Dash
import com.laforest.projecttracker.entity.Devices
import com.laforest.projecttracker.entity.Employee
import com.laforest.projecttracker.entity.Job
import com.laforest.projecttracker.entity.JobQueue
import com.laforest.projecttracker.entity.Stage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import kotlin.coroutines.cancellation.CancellationException


class APIClient(private val db: AppDatabase) {

    private val apiService = RetrofitClient.apiService

    init {
        println("APIClient initialized")

    }

    //fetch jobs
    suspend fun fetchJobsFromAPI(): List<Job> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.getJobs()
                val rawJson = response.errorBody()?.string() ?: response.body()?.toString()

                println("fetch jobs response: $rawJson")

                if (!response.isSuccessful) {
                    throw handleAPIError(rawJson.toString())
                }

                // Parse JSON response
                val jobs = response.body() ?: throw Exception("Empty response from server")

                jobs.forEach { job ->
                    try {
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
                    } catch (e: Exception) {
                        println("Error processing job ${job.JobID}: ${e.message}")
                        // Handle job-specific error, e.g., log or notify user
                    }
                }

                return@withContext jobs
            } catch (e: Exception) {
                println("Error fetching jobs from API: ${e.message}")
                // Handle the error from API call, e.g., log or rethrow exception
                Utils.showToast(ProjectTracker.instance.applicationContext.getString(R.string.something_went_wrong))
                throw e
            }
        }
    }


    //fetch all devices
    //Edited: Sept 22, 2025
    // Commented to handle to only update or insert the new record or device
    // that is not the same name or existing device.
//    suspend fun fetchDevicesFromAPI(): List<Devices> {
//        return withContext(Dispatchers.IO) {
//            val response = apiService.getDevices()
//            val rawJson = response.errorBody()?.string() ?: response.body()?.toString()
//
//            println("fetchDevicesFromAPI response: $rawJson")
//
//            if (!response.isSuccessful) {
//                throw handleAPIError(rawJson.toString())
//            }
//
//            // Parse JSON response
//            val devices = response.body() ?: throw Exception("Empty response from server")
//
//            devices.forEach { device ->
//                if (db.deviceDao().deviceExist(device.id)) {
//                    db.deviceDao().updateDevice(device.id, device.DeviceSerialNo,device.IP)
//                } else {
//                    db.deviceDao().insertDevice(device.DeviceSerialNo, device.Name, device.IP)
//                }
//            }
//
//            return@withContext devices
//        }
//    }

    suspend fun fetchDevicesFromAPI(): List<Devices> {
        return withContext(Dispatchers.IO) {
            val response = apiService.getDevices()
            val rawJson = response.errorBody()?.string() ?: response.body()?.toString()

            println("fetchDevicesFromAPI response: $rawJson")

            if (!response.isSuccessful) {
                throw handleAPIError(rawJson.toString())
            }

            val devices = response.body() ?: throw Exception("Empty response from server")

            val existingDevices = db.deviceDao().getAllDevices()

            devices.forEach { device ->
                val inputName = device.Name.trim().lowercase()

                // 1️⃣ Quick LIKE check
                val similarDevices = db.deviceDao().getSimilarDeviceNames(
                    inputName
                )

                // 2️⃣ Fuzzy Levenshtein check
                val closest = existingDevices.minByOrNull { d ->
                    Utils.levenshtein(inputName, d.Name.trim().lowercase())
                }

                val isTooSimilar = when {
                    similarDevices.isNotEmpty() -> true
                    closest != null -> {
                        val distance = Utils.levenshtein(inputName, closest.Name.trim().lowercase())
                        distance <= 2 // adjust threshold as needed
                    }
                    else -> false
                }

                // Only insert if the device is not too similar
                if (!isTooSimilar) {
                    db.deviceDao().insertDevice(
                        device.DeviceSerialNo,
                        device.Name,
                        device.IP
                    )
                }
            }

            return@withContext devices
        }
    }

    //create new Device
    suspend fun requestCreateNewDevice(name: String, serial: String, ip: String): Devices? {
        return withContext(Dispatchers.IO) {
            try {
                val request = NewDeviceRequest(name, serial, ip)
                println("Device data: $request")

                val response = apiService.createNewDevice(request)
                val rawJson = response.errorBody()?.string() ?: response.body()?.toString()

                if (!response.isSuccessful) {
                    throw handleAPIError(rawJson ?: "Unknown error")
                }

                // Ensure body is not null
                val device = response.body() ?: throw Exception("Empty response from server")

                // Insert into database
                db.deviceDao().insertDevice(device.DeviceSerialNo, device.Name, device.IP)

                return@withContext device
            } catch (e: CancellationException) {
                println("Coroutine was cancelled: ${e.localizedMessage}")
                throw e // Always rethrow CancellationException
            } catch (e: Exception) {
                println("Error creating new device: ${e.localizedMessage}")
                Utils.showToast(ProjectTracker.instance.applicationContext.getString(R.string.something_went_wrong))
                return@withContext null // Return null instead of throwing, to prevent crashing
            }
        }
    }


    //update existing device
    suspend fun requestUpdateDevice(id: Int, serial: String, ip: String): Devices? {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.updateDevice(UpdateDeviceRequest(id, serial, ip))
                val rawJson = response.errorBody()?.string() ?: response.body()?.toString()

                if (!response.isSuccessful) {
                    throw handleAPIError(rawJson.toString())
                }

                val device = response.body() ?: throw Exception("Empty response from server")
                db.deviceDao().updateDevice(device.id, device.DeviceSerialNo, device.IP)
                device
            } catch (e: Exception) {
                println("DeviceUpdate Error updating device: ${e.message}")
                Utils.showToast(ProjectTracker.instance.applicationContext.getString(R.string.something_went_wrong))
                null
            }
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
                        dash.dashId, dash.jobId, dash.dashName, dash.description,dash.completionDate, dash.status, dash.deleted)
                } else {
                    db.dashDao().insertDash(
                        dash.dashId, dash.jobId, dash.dashName,dash.description, dash.completionDate, dash.status, dash.deleted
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
                        stage.category,
                        stage.deleted)
                } else {
                    db.stageDao().insertStage(
                        stage.stageId,
                        stage.dashId,
                        stage.stageName,
                        stage.description,
                        stage.startDate,
                        stage.completionDate,
                        stage.status,
                        stage.category,
                        stage.deleted
                    )
                }
            }
            return@withContext stages
        }
    }

    //fetch employees
//    suspend fun fetchEmployeesFromAPI(): List<Employee> {
//        return withContext(Dispatchers.IO) {
//            val response = apiService.getAllEmployees()
//            val rawJson = response.errorBody()?.string() ?: response.body()?.toString()
//
//            println("fetch employee response: $rawJson")
//
//            if (!response.isSuccessful) {
//                throw handleAPIError(rawJson.toString())
//            }
//
//            // Parse JSON response
//            val employees = response.body() ?: throw Exception("Empty response from server")
//
//            employees.forEach { employee ->
//                if (db.employeeDao().employeeExists(employee.employeeID)) {
//                    db.employeeDao().updateEmployee(
//                        employee.employeeID, employee.firstName, employee.lastName, employee.fullName,
//                        employee.cardNumber, employee.enabled
//                    )
//                } else {
//                    db.employeeDao().insertEmployee(
//                        employee.employeeID, employee.firstName, employee.lastName, employee.fullName,
//                        employee.cardNumber, employee.enabled
//                    )
//                }
//            }
//
//            return@withContext employees
//        }
//    }

    suspend fun fetchEmployeesFromAPI(): List<Employee> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.getAllEmployees()
                val rawJson = response.errorBody()?.string() ?: response.body()?.toString()

                println("fetch employee response: $rawJson")

                if (!response.isSuccessful) {
                    throw handleAPIError(rawJson ?: "Unknown API error")
                }

                val employees = response.body() ?: throw Exception("Empty response from server")

                employees.forEach { employee ->
                    try {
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
                    } catch (e: Exception) {
                        println("Database operation failed for employee ID: ${employee.employeeID}, Error: ${e.message}")
                        Utils.showToast(ProjectTracker.instance.applicationContext.getString(R.string.something_went_wrong))
                    }
                }

                return@withContext employees
            } catch (e: Exception) {
                println("Error fetching employees: ${e.message}")
                emptyList()
            }
        }
    }



    //request to add new scan
    suspend fun requestCreateScan(request: ScanRequest): Boolean {
        return withContext(Dispatchers.IO) {
            val response = apiService.syncNewScan(request)
            val rawJson = response.errorBody()?.string() ?: response.body()?.toString()
            println("requestCreateScan  request: $request response: $rawJson")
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
