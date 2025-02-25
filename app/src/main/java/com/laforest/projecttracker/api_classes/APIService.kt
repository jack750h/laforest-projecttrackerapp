package com.laforest.projecttracker.api_classes

import android.accounts.NetworkErrorException
import com.google.gson.JsonParseException
import com.laforest.projecttracker.adapters.NewDeviceRequest
import com.laforest.projecttracker.adapters.UpdateDeviceRequest
import com.laforest.projecttracker.entity.Dash
import com.laforest.projecttracker.entity.Devices
import com.laforest.projecttracker.entity.Job
import com.laforest.projecttracker.entity.Stage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT

interface ApiService {
    @GET("api/getAllJobs")
    suspend fun getJobs(): Response<List<Job>>

    @GET("api/getDashes")
    suspend fun getDashes(): Response<List<Dash>>

    @GET("api/getStages")
    suspend fun getStages(): Response<List<Stage>>

    @GET("api/getAllDevices")
    suspend fun getDevices(): Response<List<Devices>>

    @POST("api/createNewDevice")
    suspend fun createNewDevice(@Body device: NewDeviceRequest): Response<Devices>

    @PUT("api/updateNewDevice")
    suspend fun updateDevice(@Body device: UpdateDeviceRequest): Response<Devices>
}