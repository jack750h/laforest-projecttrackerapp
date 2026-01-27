package com.laforest.projecttracker.api_classes

import com.google.gson.GsonBuilder
import com.laforest.projecttracker.BuildConfig
import com.laforest.projecttracker.Constants.BASE_URL
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    private val baseurl = BuildConfig.BASE_URL
    private val retrofit = Retrofit.Builder()
        .baseUrl(baseurl)
        .addConverterFactory(GsonConverterFactory.create(
            GsonBuilder()
            .setLenient()
            .create()))
        .build()

    val apiService: ApiService = retrofit.create(ApiService::class.java)

}