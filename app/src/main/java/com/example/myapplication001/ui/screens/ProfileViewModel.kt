package com.example.myapplication001.ui.screens

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication001.data.model.User
import com.example.myapplication001.data.repository.CartRepository
import com.example.myapplication001.data.repository.ProductVisitLogger
import com.example.myapplication001.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val cartRepository: CartRepository,
    private val visitLogger: ProductVisitLogger
) : ViewModel() {

    var user by mutableStateOf<User?>(null)
        private set

    var cartCount by mutableStateOf(0)
        private set

    val mostVisitedProducts: List<Pair<String, Int>>
        get() = visitLogger.getMostVisitedProducts()

    init {
        loadProfile()
    }

    fun loadProfile() {
        viewModelScope.launch {
            user = userRepository.getCurrentUser()
            cartCount = cartRepository.getQuantityCount()
        }
    }

    fun logout(onComplete: () -> Unit) {
        viewModelScope.launch {
            userRepository.logout()
            onComplete()
        }
    }
}
