package com.example.myapplication001.ui.screens

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.myapplication001.data.model.User
import com.example.myapplication001.data.repository.UserRepository
import kotlinx.coroutines.launch

class RegisterViewModel(private val userRepository: UserRepository) : ViewModel() {
    var fullName by mutableStateOf("")
        private set

    var email by mutableStateOf("")
        private set

    var password by mutableStateOf("")
        private set

    var phone by mutableStateOf("")
        private set

    var address by mutableStateOf("")
        private set

    var city by mutableStateOf("")
        private set

    var isLoading by mutableStateOf(false)
        private set

    val isFormValid: Boolean
        get() = fullName.isNotBlank() && email.isNotBlank() &&
                password.isNotBlank() && phone.isNotBlank() &&
                address.isNotBlank() && city.isNotBlank()

    fun updateFullName(value: String) {
        fullName = value
    }

    fun updateEmail(value: String) {
        email = value
    }

    fun updatePassword(value: String) {
        password = value
    }

    fun updatePhone(value: String) {
        phone = value
    }

    fun updateAddress(value: String) {
        address = value
    }

    fun updateCity(value: String) {
        city = value
    }

    fun register(onSuccess: () -> Unit, onError: (String) -> Unit) {
        if (!isFormValid) return
        isLoading = true
        viewModelScope.launch {
            val newUser = User(
                email = email.trim(),
                fullName = fullName.trim(),
                address = address.trim(),
                city = city.trim(),
                phone = phone.trim()
            )
            val registered = userRepository.register(newUser, password)
            isLoading = false
            if (registered) {
                onSuccess()
            } else {
                onError("El correo ya se encuentra registrado")
            }
        }
    }

    companion object {
        fun provideFactory(userRepository: UserRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return RegisterViewModel(userRepository) as T
                }
            }
    }
}
