package com.example.myapplication001.data.repository

import com.example.myapplication001.data.model.User

interface UserRepository {
    suspend fun login(email: String, password: String): User?
    suspend fun register(user: User, password: String): Boolean
    suspend fun getCurrentUser(): User?
    suspend fun logout()
}
