package com.example.myapplication001.ui.screens

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication001.data.repository.SessionManager
import com.example.myapplication001.data.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val sessionManager: SessionManager
) : ViewModel() {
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
                sessionManager.loginUser(loggedInUser.email, loggedInUser.fullName)
                onSuccess()
            } else {
                onError("Correo o contraseña incorrectos")
            }
        }
    }
}
