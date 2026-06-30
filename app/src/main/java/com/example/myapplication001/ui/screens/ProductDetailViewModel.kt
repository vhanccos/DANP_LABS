package com.example.myapplication001.ui.screens

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication001.data.model.Product
import com.example.myapplication001.data.repository.CartRepository
import com.example.myapplication001.data.repository.ProductRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProductDetailViewModel @Inject constructor(
    private val cartRepository: CartRepository,
    private val productRepository: ProductRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val productId: String = savedStateHandle.get<String>("productId") ?: ""

    var product by mutableStateOf<Product?>(null)
        private set

    var quantity by mutableIntStateOf(1)
        private set

    init {
        viewModelScope.launch {
            product = productRepository.getProductById(productId)
        }
    }

    fun increaseQuantity() {
        quantity++
    }

    fun decreaseQuantity() {
        if (quantity > 1) {
            quantity--
        }
    }

    fun addToCart(onComplete: () -> Unit) {
        val currentProduct = product ?: return
        repeat(quantity) {
            cartRepository.addProduct(currentProduct)
        }
        onComplete()
    }
}
