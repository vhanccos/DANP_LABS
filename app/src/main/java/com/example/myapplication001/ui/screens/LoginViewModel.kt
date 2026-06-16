package com.example.myapplication001.ui.screens

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.myapplication001.data.repository.UserRepository
import kotlinx.coroutines.launch

class LoginViewModel(private val userRepository: UserRepository) : ViewModel() {
    var email by mutableStateOf("")
        private set

    var password by mutableStateOf("")
        private set

    var isPasswordVisible by mutableStateOf(false)
        private set

    var isLoading by mutableStateOf(false)
        private set

    val isFormValid: Boolean
        get() = email.isNotBlank() && password.isNotBlank()

    fun updateEmail(value: String) {
        email = value
    }

    fun updatePassword(value: String) {
        password = value
    }

    fun togglePasswordVisibility() {
        isPasswordVisible = !isPasswordVisible
    }

    fun login(onSuccess: () -> Unit, onError: (String) -> Unit) {
        if (!isFormValid) return
        isLoading = true
        viewModelScope.launch {
            val loggedInUser = userRepository.login(email.trim(), password)
            isLoading = false
            if (loggedInUser != null) {
                onSuccess()
            } else {
                onError("Correo o contraseña incorrectos")
            }
        }
    }

    companion object {
        fun provideFactory(userRepository: UserRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return LoginViewModel(userRepository) as T
                }
            }
    }
}
