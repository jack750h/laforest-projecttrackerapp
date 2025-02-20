package com.laforest.projecttracker.api_classes

import com.google.gson.GsonBuilder
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    private const val BASE_URL = "http://10.1.5.113:52134/" //"http://10.1.5.11/LaForestAPI/"

    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .addConverterFactory(GsonConverterFactory.create(
            GsonBuilder()
            .setLenient()
            .create()))
        .build()

    val apiService: ApiService = retrofit.create(ApiService::class.java)


}