package com.example.myapplication001.data.remote

import com.google.gson.annotations.SerializedName

data class SupabaseOrderDto(
    @SerializedName("user_email") val userEmail: String,
    @SerializedName("total") val total: Double,
    @SerializedName("address") val address: String,
    @SerializedName("payment_method") val paymentMethod: String,
    @SerializedName("items") val items: String
)
