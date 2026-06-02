package com.example.myapplication001.data.repository

import com.example.myapplication001.data.model.User

interface UserRepository {
    fun login(email: String, password: String): User?
    fun register(user: User, password: String): Boolean
    fun getCurrentUser(): User?
    fun logout()
}
