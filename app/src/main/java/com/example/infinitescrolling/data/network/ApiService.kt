package com.example.infinitescrolling.data.network

import com.example.infinitescrolling.data.model.ApiResponse
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Retrofit service interface for the randomuser.me API.
 */
interface ApiService {

    @GET("api")
    suspend fun getUsers(
        @Query("page") page: Int,
        @Query("results") results: Int = 20
    ): ApiResponse
}
