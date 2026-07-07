package com.example.myapplication001.data.repository

import com.example.myapplication001.data.model.Product
import kotlinx.coroutines.flow.Flow

interface ProductRepository {
    fun getProducts(): Flow<List<Product>>
    suspend fun getProductById(id: String): Product?
    suspend fun syncProducts(): Boolean
}
