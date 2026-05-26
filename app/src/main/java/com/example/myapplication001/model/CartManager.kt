package com.example.myapplication001.model

import androidx.compose.runtime.mutableStateListOf

object CartManager {
    val items = mutableStateListOf<CartItem>()

    fun addProduct(product: Product) {
        val existingIndex = items.indexOfFirst { it.product.id == product.id }
        if (existingIndex != -1) {
            val existingItem = items[existingIndex]
            items[existingIndex] = existingItem.copy(quantity = existingItem.quantity + 1)
        } else {
            items.add(CartItem(product = product, quantity = 1))
        }
    }

    fun removeProduct(product: Product) {
        items.removeAll { it.product.id == product.id }
    }

    fun increaseQuantity(cartItem: CartItem) {
        val index = items.indexOfFirst { it.product.id == cartItem.product.id }
        if (index != -1) {
            items[index] = cartItem.copy(quantity = cartItem.quantity + 1)
        }
    }

    fun decreaseQuantity(cartItem: CartItem) {
        val index = items.indexOfFirst { it.product.id == cartItem.product.id }
        if (index != -1) {
            if (cartItem.quantity > 1) {
                items[index] = cartItem.copy(quantity = cartItem.quantity - 1)
            } else {
                items.removeAt(index)
            }
        }
    }

    fun clear() {
        items.clear()
    }

    fun getTotal(): Double {
        return items.sumOf { it.product.price * it.quantity }
    }
}
