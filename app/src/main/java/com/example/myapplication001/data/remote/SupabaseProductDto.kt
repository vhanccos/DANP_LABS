package com.example.myapplication001.data.remote

import com.example.myapplication001.data.model.Product
import com.google.gson.annotations.SerializedName

data class SupabaseProductDto(
    @SerializedName("id") val id: Long,
    @SerializedName("title") val title: String,
    @SerializedName("price") val price: Double,
    @SerializedName("description") val description: String,
    @SerializedName("image") val image: String,
    @SerializedName("category") val category: String,
    @SerializedName("rating") val rating: Double,
    @SerializedName("reviews_count") val reviewsCount: Int
) {
    fun toDomain(): Product {
        return Product(
            id = id.toString(),
            name = title,
            price = price,
            description = description,
            category = category,
            imageUrl = image,
            rating = rating,
            reviewsCount = reviewsCount
        )
    }
}
