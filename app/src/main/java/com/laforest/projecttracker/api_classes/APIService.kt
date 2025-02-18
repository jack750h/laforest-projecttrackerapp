package com.laforest.projecttracker.api_classes

import com.laforest.projecttracker.entity.Dash
import com.laforest.projecttracker.entity.Job
import com.laforest.projecttracker.entity.Stage
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface ApiService {
    @GET("api/getJobs")
    suspend fun getJobs(): Response<List<Job>>

    @GET("api/getDashes")
    suspend fun getDashes(): Response<List<Dash>>

    @GET("api/getStages")
    suspend fun getStages(): Response<List<Stage>>
}