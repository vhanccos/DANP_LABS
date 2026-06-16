package com.example.myapplication001.ui.screens

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.myapplication001.data.model.Product
import com.example.myapplication001.data.repository.CartRepository
import com.example.myapplication001.data.repository.ProductRepository

data class HomeUiState(
    val searchQuery: String = "",
    val selectedCategory: String = "Todos",
    val products: List<Product> = emptyList(),
    val cartCount: Int = 0
)

class HomeViewModel(
    private val productRepository: ProductRepository,
    private val cartRepository: CartRepository
) : ViewModel() {

    var uiState by mutableStateOf(HomeUiState())
        private set

    init {
        refreshProducts()
        refreshCartCount()
    }

    fun updateSearchQuery(query: String) {
        uiState = uiState.copy(searchQuery = query)
        refreshProducts()
    }

    fun selectCategory(category: String) {
        uiState = uiState.copy(selectedCategory = category)
        refreshProducts()
    }

    fun addProductToCart(product: Product) {
        cartRepository.addProduct(product)
        refreshCartCount()
    }

    fun refreshCartCount() {
        uiState = uiState.copy(cartCount = cartRepository.getQuantityCount())
    }

    private fun refreshProducts() {
        val query = uiState.searchQuery
        val category = uiState.selectedCategory

        val filtered = productRepository.getProducts().filter { product ->
            val matchesSearch = product.name.contains(query, ignoreCase = true) ||
                    product.description.contains(query, ignoreCase = true)
            val matchesCategory = category == "Todos" || product.category == category
            matchesSearch && matchesCategory
        }

        uiState = uiState.copy(products = filtered)
    }

    companion object {
        fun provideFactory(
            productRepository: ProductRepository,
            cartRepository: CartRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return HomeViewModel(productRepository, cartRepository) as T
            }
        }
    }
}
