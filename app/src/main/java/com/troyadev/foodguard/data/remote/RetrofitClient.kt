package com.troyadev.foodguard.data.remote

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {
    const val DEFAULT_BASE_URL = "http://10.0.2.2:8080/"

    private var baseUrl: String = DEFAULT_BASE_URL
    private var healthApiService: HealthApiService? = null

    fun setBaseUrl(url: String) {
        val formattedUrl = if (url.endsWith("/")) url else "$url/"
        if (baseUrl != formattedUrl || healthApiService == null) {
            baseUrl = formattedUrl
            healthApiService = createHealthApiService(baseUrl)
        }
    }

    fun getBaseUrl(): String = baseUrl

    fun getHealthApiService(): HealthApiService {
        val currentService = healthApiService
        return if (currentService != null) {
            currentService
        } else {
            val newService = createHealthApiService(baseUrl)
            healthApiService = newService
            newService
        }
    }

    private fun createHealthApiService(url: String): HealthApiService {
        val okHttpClient = OkHttpClient.Builder()
            .connectTimeout(5, TimeUnit.SECONDS)
            .readTimeout(5, TimeUnit.SECONDS)
            .build()

        return Retrofit.Builder()
            .baseUrl(url)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(HealthApiService::class.java)
    }
}
