package com.example.myapplication001.model

data class Product(
    val id: String,
    val name: String,
    val price: Double,
    val description: String,
    val category: String,
    val imageUrl: String,
    val rating: Double,
    val reviewsCount: Int
)

data class CartItem(
    val product: Product,
    val quantity: Int
)
