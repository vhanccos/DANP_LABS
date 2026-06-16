package com.example.myapplication001.ui.screens

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.myapplication001.data.model.User
import com.example.myapplication001.data.repository.CartRepository
import com.example.myapplication001.data.repository.UserRepository

class ProfileViewModel(
    private val userRepository: UserRepository,
    private val cartRepository: CartRepository
) : ViewModel() {

    var user by mutableStateOf<User?>(null)
        private set

    var cartCount by mutableStateOf(0)
        private set

    init {
        loadProfile()
    }

    fun loadProfile() {
        user = userRepository.getCurrentUser()
        cartCount = cartRepository.getQuantityCount()
    }

    fun logout(onComplete: () -> Unit) {
        userRepository.logout()
        onComplete()
    }

    companion object {
        fun provideFactory(
            userRepository: UserRepository,
            cartRepository: CartRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return ProfileViewModel(userRepository, cartRepository) as T
            }
        }
    }
}
