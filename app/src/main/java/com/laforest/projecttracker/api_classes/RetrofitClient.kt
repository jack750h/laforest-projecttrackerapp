package com.laforest.projecttracker.api_classes

import com.google.gson.GsonBuilder
import com.laforest.projecttracker.common.Constants.BASE_URL
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .addConverterFactory(GsonConverterFactory.create(
            GsonBuilder()
            .setLenient()
            .create()))
        .build()

    val apiService: ApiService = retrofit.create(ApiService::class.java)

}