package com.example.myapplication001.ui.screens

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication001.data.repository.CartRepository
import com.example.myapplication001.data.repository.OrderRepository
import com.example.myapplication001.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CheckoutViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val cartRepository: CartRepository,
    private val orderRepository: OrderRepository
) : ViewModel() {

    var fullName by mutableStateOf("")
        private set

    var address by mutableStateOf("")
        private set

    var city by mutableStateOf("")
        private set

    var phone by mutableStateOf("")
        private set

    var paymentMethod by mutableStateOf("card") // "card" or "cash"
        private set

    var isLoading by mutableStateOf(false)
        private set

    var showSuccessDialog by mutableStateOf(false)
        private set

    val total: Double
        get() = cartRepository.getTotal()

    val cartCount: Int
        get() = cartRepository.getQuantityCount()

    val isFormValid: Boolean
        get() = fullName.isNotBlank() && address.isNotBlank() && city.isNotBlank() && phone.isNotBlank()

    init {
        loadUserProfile()
    }

    fun loadUserProfile() {
        viewModelScope.launch {
            val user = userRepository.getCurrentUser()
            if (user != null) {
                fullName = user.fullName
                address = user.address
                city = user.city
                phone = user.phone
            }
        }
    }

    fun updateFullName(value: String) {
        fullName = value
    }

    fun updateAddress(value: String) {
        address = value
    }

    fun updateCity(value: String) {
        city = value
    }

    fun updatePhone(value: String) {
        phone = value
    }

    fun updatePaymentMethod(value: String) {
        paymentMethod = value
    }

    fun confirmPurchase() {
        if (!isFormValid || total <= 0.0) return
        isLoading = true
        viewModelScope.launch {
            val user = userRepository.getCurrentUser()
            val email = user?.email ?: "invitado@correo.com"
            val success = orderRepository.placeOrder(
                email = email,
                total = total,
                address = address,
                paymentMethod = paymentMethod,
                items = cartRepository.getItems()
            )
            isLoading = false
            if (success) {
                showSuccessDialog = true
            }
        }
    }

    fun clearCartAndClose(onComplete: () -> Unit) {
        showSuccessDialog = false
        cartRepository.clear()
        onComplete()
    }
}
