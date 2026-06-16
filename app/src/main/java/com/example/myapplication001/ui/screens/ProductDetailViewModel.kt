package com.example.myapplication001.ui.screens

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.myapplication001.data.model.Product
import com.example.myapplication001.data.repository.CartRepository

class ProductDetailViewModel(private val cartRepository: CartRepository) : ViewModel() {

    var quantity by mutableIntStateOf(1)
        private set

    fun increaseQuantity() {
        quantity++
    }

    fun decreaseQuantity() {
        if (quantity > 1) {
            quantity--
        }
    }

    fun addToCart(product: Product, onComplete: () -> Unit) {
        repeat(quantity) {
            cartRepository.addProduct(product)
        }
        onComplete()
    }

    companion object {
        fun provideFactory(cartRepository: CartRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return ProductDetailViewModel(cartRepository) as T
                }
            }
    }
}
