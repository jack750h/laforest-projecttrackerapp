package com.laforest.projecttracker.api_classes

import android.accounts.NetworkErrorException
import android.content.Context
import androidx.room.Room
import com.google.gson.JsonParseException
import com.laforest.projecttracker.adapters.NewDeviceRequest
import com.laforest.projecttracker.adapters.UpdateDeviceRequest
import com.laforest.projecttracker.dao.DashDao
import com.laforest.projecttracker.dao.DeviceDao
import com.laforest.projecttracker.dao.JobDao
import com.laforest.projecttracker.dao.ScanDao
import com.laforest.projecttracker.dao.StageDao
import com.laforest.projecttracker.database.AppDatabase
import com.laforest.projecttracker.entity.Devices
import com.laforest.projecttracker.entity.Job
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject



class APIClient(private val db: AppDatabase) {

    private val apiService = RetrofitClient.apiService
//    private lateinit var dashDao: DashDao
//    private lateinit var jobDao: JobDao
//    private lateinit var stageDao: StageDao
//    private lateinit var scansDao: ScanDao
//    private lateinit var deviceDao: DeviceDao
//    private lateinit var dbInstance: AppDatabase

    init {
        println("APIClient initialized")

    }

    suspend fun initDatabase(context: Context) {
//        dbInstance = AppDatabase.getDatabase(context)
//        withContext(Dispatchers.IO) {
//            val appDatabase = Room.databaseBuilder(
//                context,
//                AppDatabase::class.java,
//                "app_database"
//            ).fallbackToDestructiveMigration().build()
//
//            dashDao = appDatabase.dashDao()
//            jobDao = appDatabase.jobDao()
//            stageDao = appDatabase.stageDao()
//            scansDao = appDatabase.scansDao()
//            deviceDao = appDatabase.deviceDao()
//        }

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
                    db.deviceDao().updateDevice(device.DeviceSerialNo,device.IP)
                } else {
                    db.deviceDao().insertDevice(device.DeviceSerialNo, device.Name, device.IP)
                }
            }

            return@withContext devices
        }
    }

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

    suspend fun requestUpdateDevice(id: Int, serial: String, ip: String): Devices {
        return withContext(Dispatchers.IO) {
            val response = apiService.updateDevice(UpdateDeviceRequest(id, serial, ip))
            val rawJson = response.errorBody()?.string() ?: response.body()?.toString()

            if (!response.isSuccessful) {
                throw handleAPIError(rawJson.toString())
            }

            // Parse JSON response
            val device = response.body() ?: throw Exception("Empty response from server")
            db.deviceDao().updateDevice(device.DeviceSerialNo,device.IP)
            return@withContext device
        }
    }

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


    fun handleSyncError(e: Exception): String {
        val errorMessage = when (e) {
            is JsonParseException -> "Invalid data format from server"
            is NetworkErrorException -> "Network connection error"
            else -> "Failed to sync jobs: ${e.localizedMessage}"
        }
        return errorMessage
    }
}
