package com.example.myapplication001.data.repository

import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SessionManager @Inject constructor() {
    var currentUserEmail: String? = null
        private set

    var currentUserName: String? = null
        private set

    fun loginUser(email: String, name: String) {
        currentUserEmail = email
        currentUserName = name
    }

    fun logoutUser() {
        currentUserEmail = null
        currentUserName = null
    }

    fun getCurrentUser(): String {
        return currentUserName ?: "Invitado"
    }

    fun isUserLoggedIn(): Boolean {
        return currentUserEmail != null
    }
}
