package com.example.myapplication001.data.repository

import androidx.compose.runtime.mutableStateListOf
import com.example.myapplication001.data.model.CartItem
import com.example.myapplication001.data.model.Product

import javax.inject.Inject

class InMemoryCartRepository @Inject constructor() : CartRepository {
    private val items = mutableStateListOf<CartItem>()

    override fun getItems(): List<CartItem> = items

    override fun addProduct(product: Product) {
        val existingIndex = items.indexOfFirst { it.product.id == product.id }
        if (existingIndex != -1) {
            val existingItem = items[existingIndex]
            items[existingIndex] = existingItem.copy(quantity = existingItem.quantity + 1)
        } else {
            items.add(CartItem(product = product, quantity = 1))
        }
    }

    override fun removeProduct(product: Product) {
        items.removeAll { it.product.id == product.id }
    }

    override fun increaseQuantity(cartItem: CartItem) {
        val index = items.indexOfFirst { it.product.id == cartItem.product.id }
        if (index != -1) {
            items[index] = cartItem.copy(quantity = cartItem.quantity + 1)
        }
    }

    override fun decreaseQuantity(cartItem: CartItem) {
        val index = items.indexOfFirst { it.product.id == cartItem.product.id }
        if (index != -1) {
            if (cartItem.quantity > 1) {
                items[index] = cartItem.copy(quantity = cartItem.quantity - 1)
            } else {
                items.removeAt(index)
            }
        }
    }

    override fun clear() {
        items.clear()
    }

    override fun getTotal(): Double = items.sumOf { it.product.price * it.quantity }

    override fun getQuantityCount(): Int = items.sumOf { it.quantity }
}
