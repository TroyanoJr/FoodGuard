package com.troyadev.foodguard.data.remote

import com.troyadev.foodguard.data.model.HealthResponse
import retrofit2.http.GET

interface HealthApiService {
    @GET("api/health")
    suspend fun checkHealth(): HealthResponse
}
