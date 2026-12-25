package com.troyadev.foodguard

import com.google.gson.Gson
import com.troyadev.foodguard.data.model.HealthResponse
import com.troyadev.foodguard.viewmodel.HealthUiState
import org.junit.Assert.assertEquals
import org.junit.Test

class HealthModelTest {

    @Test
    fun healthResponse_deserialization_isCorrect() {
        val json = """{"status":"UP","application":"foodguard"}"""
        val gson = Gson()
        val response = gson.fromJson(json, HealthResponse::class.java)

        assertEquals("UP", response.status)
        assertEquals("foodguard", response.application)
    }

    @Test
    fun healthUiState_properties_areCorrect() {
        val response = HealthResponse(status = "UP", application = "foodguard")
        val successState = HealthUiState.Success(healthResponse = response, baseUrl = "http://10.0.2.2:8080/")

        assertEquals("UP", successState.healthResponse.status)
        assertEquals("foodguard", successState.healthResponse.application)
        assertEquals("http://10.0.2.2:8080/", successState.baseUrl)

        val errorState = HealthUiState.Error(baseUrl = "http://10.0.2.2:8080/")
        assertEquals("http://10.0.2.2:8080/", errorState.baseUrl)
    }
}
