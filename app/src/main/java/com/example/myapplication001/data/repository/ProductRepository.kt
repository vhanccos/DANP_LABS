package com.example.myapplication001.data.repository

import com.example.myapplication001.data.model.Product

interface ProductRepository {
    suspend fun getProducts(): List<Product>
    suspend fun getProductById(id: String): Product?
}
