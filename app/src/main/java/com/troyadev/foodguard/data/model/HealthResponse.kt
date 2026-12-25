package com.troyadev.foodguard.data.model

import com.google.gson.annotations.SerializedName

data class HealthResponse(
    @SerializedName("status")
    val status: String,
    @SerializedName("application")
    val application: String
)
