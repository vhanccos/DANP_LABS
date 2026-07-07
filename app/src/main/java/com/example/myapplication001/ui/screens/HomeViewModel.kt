package com.example.myapplication001.ui.screens

import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication001.data.model.Product
import com.example.myapplication001.data.repository.CartRepository
import com.example.myapplication001.data.repository.ProductRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val searchQuery: String = "",
    val selectedCategory: String = "Todos",
    val products: List<Product> = emptyList(),
    val cartCount: Int = 0,
    val isSyncing: Boolean = false,
    val syncError: String? = null
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val productRepository: ProductRepository,
    private val cartRepository: CartRepository
) : ViewModel() {

    var uiState by mutableStateOf(HomeUiState())
        private set

    private var allProductsList: List<Product> = emptyList()

    init {
        observeProducts()
        refreshCartCount()
        syncFromRemote()
    }

    private fun observeProducts() {
        viewModelScope.launch {
            productRepository.getProducts().collectLatest { products ->
                Log.d(TAG, "observeProducts: ${products.size} productos desde Room")
                allProductsList = products
                applyFilter()
            }
        }
    }

    private fun applyFilter() {
        val query = uiState.searchQuery
        val category = uiState.selectedCategory
        val filtered = allProductsList.filter { product ->
            val matchesSearch = product.name.contains(query, ignoreCase = true) ||
                    product.description.contains(query, ignoreCase = true)
            val matchesCategory = category == "Todos" || product.category == category
            matchesSearch && matchesCategory
        }
        uiState = uiState.copy(products = filtered)
    }

    fun updateSearchQuery(query: String) {
        uiState = uiState.copy(searchQuery = query)
        applyFilter()
    }

    fun selectCategory(category: String) {
        uiState = uiState.copy(selectedCategory = category)
        applyFilter()
    }

    fun addProductToCart(product: Product) {
        cartRepository.addProduct(product)
        refreshCartCount()
    }

    fun refreshCartCount() {
        uiState = uiState.copy(cartCount = cartRepository.getQuantityCount())
    }

    fun syncFromRemote() {
        Log.d(TAG, "syncFromRemote: inicio de sincronización manual/automática")
        uiState = uiState.copy(isSyncing = true, syncError = null)
        viewModelScope.launch {
            val success = productRepository.syncProducts()
            uiState = if (success) {
                Log.d(TAG, "syncFromRemote: sincronización exitosa — UI actualizada")
                uiState.copy(isSyncing = false)
            } else {
                Log.w(TAG, "syncFromRemote: sincronización falló — banner de error visible")
                uiState.copy(isSyncing = false, syncError = "Fallo al sincronizar productos")
            }
        }
    }

    companion object {
        private const val TAG = "HomeVM"
    }
}
