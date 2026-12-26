package com.troyadev.foodguard.data.remote

import com.troyadev.foodguard.data.model.*
import retrofit2.http.*
import retrofit2.Response
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

interface FoodApiService {
    @POST("api/auth/register") suspend fun register(@Body body: Credentials): AuthResponse
    @POST("api/auth/login") suspend fun login(@Body body: Credentials): AuthResponse
    @GET("api/dashboard") suspend fun dashboard(@Header("Authorization") bearer: String): Dashboard
    @GET("api/foods") suspend fun foods(@Header("Authorization") bearer: String, @Query("q") q: String?,
        @Query("category") category: String?, @Query("storageLocation") storageLocation: String?, @Query("expiryStatus") expiryStatus: String?): List<FoodView>
    @POST("api/foods") suspend fun create(@Header("Authorization") bearer: String, @Body body: FoodInput): FoodView
    @GET("api/foods/{id}") suspend fun detail(@Header("Authorization") bearer: String, @Path("id") id: Long): FoodView
    @PUT("api/foods/{id}") suspend fun update(@Header("Authorization") bearer: String, @Path("id") id: Long, @Body body: FoodInput): FoodView
    @DELETE("api/foods/{id}") suspend fun delete(@Header("Authorization") bearer: String, @Path("id") id: Long): Response<Void>
    @PATCH("api/foods/{id}/status") suspend fun complete(@Header("Authorization") bearer: String, @Path("id") id: Long, @Body body: StatusInput): FoodView
    @GET("api/history") suspend fun history(@Header("Authorization") bearer: String, @Query("month") month: String?, @Query("status") status: String?): List<FoodView>
    @GET("api/statistics") suspend fun statistics(@Header("Authorization") bearer: String, @Query("month") month: String?): Statistics
}

object FoodApiClient {
    fun create(baseUrl: String = RetrofitClient.DEFAULT_BASE_URL): FoodApiService = Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(OkHttpClient.Builder().connectTimeout(5, TimeUnit.SECONDS).readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS).retryOnConnectionFailure(false).followRedirects(false).followSslRedirects(false).build())
        .addConverterFactory(GsonConverterFactory.create())
        .build().create(FoodApiService::class.java)
}
