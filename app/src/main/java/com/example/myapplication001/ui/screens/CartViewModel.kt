package com.example.myapplication001.ui.screens

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.myapplication001.data.model.CartItem
import com.example.myapplication001.data.model.Product
import com.example.myapplication001.data.repository.CartRepository

class CartViewModel(private val cartRepository: CartRepository) : ViewModel() {

    var promoCode by mutableStateOf("")
        private set

    var promoApplied by mutableStateOf(false)
        private set

    val cartItems: List<CartItem>
        get() = cartRepository.getItems()

    val subtotal: Double
        get() = cartRepository.getTotal()

    val shipping: Double
        get() = if (subtotal > 200 || subtotal == 0.0) 0.0 else 15.0

    val discount: Double
        get() = if (promoApplied) subtotal * 0.1 else 0.0

    val total: Double
        get() = subtotal + shipping - discount

    val cartCount: Int
        get() = cartRepository.getQuantityCount()

    fun updatePromoCode(value: String) {
        promoCode = value
    }

    fun applyPromo() {
        if (promoCode.trim().equals("DESCUENTO10", ignoreCase = true)) {
            promoApplied = true
        }
    }

    fun increaseQuantity(item: CartItem) {
        cartRepository.increaseQuantity(item)
    }

    fun decreaseQuantity(item: CartItem) {
        cartRepository.decreaseQuantity(item)
    }

    fun removeProduct(product: Product) {
        cartRepository.removeProduct(product)
    }

    companion object {
        fun provideFactory(cartRepository: CartRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return CartViewModel(cartRepository) as T
                }
            }
    }
}
