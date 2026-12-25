package com.troyadev.foodguard.data.repository

import com.troyadev.foodguard.data.model.HealthResponse
import com.troyadev.foodguard.data.remote.HealthApiService
import com.troyadev.foodguard.data.remote.RetrofitClient
import kotlinx.coroutines.CancellationException

interface HealthRepository {
    suspend fun getHealthStatus(): Result<HealthResponse>
    fun getBaseUrl(): String
}

class HealthRepositoryImpl(
    private val apiServiceSupplier: () -> HealthApiService = { RetrofitClient.getHealthApiService() }
) : HealthRepository {
    override suspend fun getHealthStatus(): Result<HealthResponse> = try {
        val response = apiServiceSupplier().checkHealth()
        require(response.status == "UP" && response.application == "foodguard") {
            "Unexpected FoodGuard health response"
        }
        Result.success(response)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    override fun getBaseUrl(): String = RetrofitClient.getBaseUrl()
}
