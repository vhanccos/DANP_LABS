package com.example.myapplication001.data.remote

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface SupabaseApi {

    @GET("rest/v1/products")
    suspend fun getProducts(): List<SupabaseProductDto>

    @POST("auth/v1/signup")
    suspend fun signUp(
        @Body body: SupabaseAuthRequest
    ): SupabaseAuthResponse

    @POST("auth/v1/token?grant_type=password")
    suspend fun logIn(
        @Body body: SupabaseAuthRequest
    ): SupabaseAuthResponse

    @POST("rest/v1/orders")
    suspend fun createOrder(
        @Body body: SupabaseOrderDto
    )
}
