package com.example.myapplication001.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.myapplication001.data.model.Product

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey val id: String,
    val name: String,
    val price: Double,
    val description: String,
    val category: String,
    val imageUrl: String,
    val rating: Double,
    val reviewsCount: Int
) {
    fun toDomain(): Product {
        return Product(
            id = id,
            name = name,
            price = price,
            description = description,
            category = category,
            imageUrl = imageUrl,
            rating = rating,
            reviewsCount = reviewsCount
        )
    }

    companion object {
        fun fromDomain(product: Product): ProductEntity {
            return ProductEntity(
                id = product.id,
                name = product.name,
                price = product.price,
                description = product.description,
                category = product.category,
                imageUrl = product.imageUrl,
                rating = product.rating,
                reviewsCount = product.reviewsCount
            )
        }
    }
}
