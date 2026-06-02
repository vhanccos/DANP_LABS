package com.example.myapplication001.data.repository

import com.example.myapplication001.data.model.Product

interface ProductRepository {
    fun getProducts(): List<Product>
    fun getProductById(id: String): Product?
}
