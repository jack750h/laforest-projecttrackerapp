package com.laforest.projecttracker.api_classes

import android.accounts.NetworkErrorException
import com.google.gson.JsonParseException
import com.laforest.projecttracker.adapters.NewDeviceRequest
import com.laforest.projecttracker.adapters.ScanRequest
import com.laforest.projecttracker.adapters.ScanResponse
import com.laforest.projecttracker.adapters.UpdateDeviceRequest
import com.laforest.projecttracker.entity.Dash
import com.laforest.projecttracker.entity.Devices
import com.laforest.projecttracker.entity.Employee
import com.laforest.projecttracker.entity.Job
import com.laforest.projecttracker.entity.JobQueue
import com.laforest.projecttracker.entity.Stage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Query

interface ApiService {
    @GET("api/getAllJobs")
    suspend fun getJobs(): Response<List<Job>>

    @GET("api/getAllDashes")
    suspend fun getDashes(): Response<List<Dash>>

    @GET("api/getAllStages")
    suspend fun getStages(): Response<List<Stage>>

    @GET("api/getAllEmployees")
    suspend fun getAllEmployees(): Response<List<Employee>>

    @GET("api/getAllDevices")
    suspend fun getDevices(): Response<List<Devices>>

    @POST("api/createNewDevice")
    suspend fun createNewDevice(@Body device: NewDeviceRequest): Response<Devices>

    @PUT("api/updateNewDevice")
    suspend fun updateDevice(@Body device: UpdateDeviceRequest): Response<Devices>

    @POST("api/syncNewScan")
    suspend fun syncNewScan(@Body scan: ScanRequest): Response<ScanResponse>

    @GET("api/getAllJobQueue")
    suspend fun getJobQueue(@Query("deviceID") deviceID: Int): Response<List<JobQueue>>
}