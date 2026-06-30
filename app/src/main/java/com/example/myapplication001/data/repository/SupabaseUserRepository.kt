package com.example.myapplication001.data.repository

import com.example.myapplication001.data.model.User
import com.example.myapplication001.data.remote.SupabaseApi
import com.example.myapplication001.data.remote.SupabaseAuthRequest
import com.example.myapplication001.data.remote.SupabaseUserMetadataDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SupabaseUserRepository @Inject constructor(
    private val supabaseApi: SupabaseApi,
    private val sessionManager: SessionManager
) : UserRepository {

    private var currentUser: User? = null

    override suspend fun login(email: String, password: String): User? = withContext(Dispatchers.IO) {
        try {
            val response = supabaseApi.logIn(SupabaseAuthRequest(email, password))
            val domainUser = response.user?.toDomain()
            if (domainUser != null) {
                currentUser = domainUser
                sessionManager.loginUser(domainUser.email, domainUser.fullName)
            }
            domainUser
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    override suspend fun register(user: User, password: String): Boolean = withContext(Dispatchers.IO) {
        try {
            val metadata = SupabaseUserMetadataDto(
                fullName = user.fullName,
                address = user.address,
                city = user.city,
                phone = user.phone
            )
            supabaseApi.signUp(SupabaseAuthRequest(user.email, password, metadata))
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    override suspend fun getCurrentUser(): User? = currentUser

    override suspend fun logout() = withContext(Dispatchers.IO) {
        currentUser = null
        sessionManager.logoutUser()
    }
}
