package com.example.myapplication001.data.remote

import com.example.myapplication001.data.model.User
import com.google.gson.annotations.SerializedName

data class SupabaseUserMetadataDto(
    @SerializedName("full_name") val fullName: String?,
    @SerializedName("address") val address: String?,
    @SerializedName("city") val city: String?,
    @SerializedName("phone") val phone: String?
)

data class SupabaseAuthRequest(
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String,
    @SerializedName("data") val data: SupabaseUserMetadataDto? = null
)

data class SupabaseUserDto(
    @SerializedName("id") val id: String,
    @SerializedName("email") val email: String,
    @SerializedName("user_metadata") val userMetadata: SupabaseUserMetadataDto?
) {
    fun toDomain(): User {
        return User(
            email = email,
            fullName = userMetadata?.fullName ?: "",
            address = userMetadata?.address ?: "",
            city = userMetadata?.city ?: "",
            phone = userMetadata?.phone ?: ""
        )
    }
}

data class SupabaseAuthResponse(
    @SerializedName("access_token") val accessToken: String?,
    @SerializedName("user") val user: SupabaseUserDto?
)
