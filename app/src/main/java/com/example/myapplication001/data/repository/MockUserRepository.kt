package com.example.myapplication001.data.repository

import com.example.myapplication001.data.model.User

import javax.inject.Inject

class MockUserRepository @Inject constructor() : UserRepository {
    private val registeredUsers = mutableMapOf<String, Pair<User, String>>()
    private var currentUser: User? = null

    init {
        val defaultUser = User(
            email = "vlad@correo.com",
            fullName = "Vlad Guerrero",
            address = "Av. Ejercito 123",
            city = "Arequipa",
            phone = "987654321"
        )
        registeredUsers[defaultUser.email] = Pair(defaultUser, "123456")
    }

    override suspend fun login(email: String, password: String): User? {
        val userPair = registeredUsers[email]
        if (userPair != null && userPair.second == password) {
            currentUser = userPair.first
            return currentUser
        }
        return null
    }

    override suspend fun register(user: User, password: String): Boolean {
        if (registeredUsers.containsKey(user.email)) {
            return false
        }
        registeredUsers[user.email] = Pair(user, password)
        return true
    }

    override suspend fun getCurrentUser(): User? = currentUser

    override suspend fun logout() {
        currentUser = null
    }
}
