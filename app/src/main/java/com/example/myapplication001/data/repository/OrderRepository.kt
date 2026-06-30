package com.example.myapplication001.data.repository

import com.example.myapplication001.data.model.CartItem

interface OrderRepository {
    suspend fun placeOrder(
        email: String,
        total: Double,
        address: String,
        paymentMethod: String,
        items: List<CartItem>
    ): Boolean
}
