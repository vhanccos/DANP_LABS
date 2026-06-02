package com.example.myapplication001.data.repository

import com.example.myapplication001.data.model.CartItem
import com.example.myapplication001.data.model.Product

interface CartRepository {
    fun getItems(): List<CartItem>
    fun addProduct(product: Product)
    fun removeProduct(product: Product)
    fun increaseQuantity(cartItem: CartItem)
    fun decreaseQuantity(cartItem: CartItem)
    fun clear()
    fun getTotal(): Double
    fun getQuantityCount(): Int
}
