package com.example.myapplication001.data.repository

import android.util.Log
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
            Log.d(TAG, "login: intentando iniciar sesión con email=$email")
            val response = supabaseApi.logIn(SupabaseAuthRequest(email, password))
            val domainUser = response.user?.toDomain()
            if (domainUser != null) {
                currentUser = domainUser
                sessionManager.loginUser(domainUser.email, domainUser.fullName)
                Log.d(TAG, "login: éxito para usuario '${domainUser.fullName}' (${domainUser.email})")
            } else {
                Log.w(TAG, "login: respuesta exitosa pero sin usuario - credenciales inválidas para $email")
            }
            domainUser
        } catch (e: Exception) {
            Log.e(TAG, "login: error para $email — ${e.message}", e)
            null
        }
    }

    override suspend fun register(user: User, password: String): Boolean = withContext(Dispatchers.IO) {
        try {
            Log.d(TAG, "register: registrando usuario '${user.fullName}' <${user.email}>")
            val metadata = SupabaseUserMetadataDto(
                fullName = user.fullName,
                address = user.address,
                city = user.city,
                phone = user.phone
            )
            supabaseApi.signUp(SupabaseAuthRequest(user.email, password, metadata))
            Log.d(TAG, "register: éxito para ${user.email}")
            true
        } catch (e: Exception) {
            Log.e(TAG, "register: error para ${user.email} — ${e.message}", e)
            false
        }
    }

    override suspend fun getCurrentUser(): User? = currentUser

    override suspend fun logout() = withContext(Dispatchers.IO) {
        val email = currentUser?.email ?: "desconocido"
        currentUser = null
        sessionManager.logoutUser()
        Log.d(TAG, "logout: sesión cerrada para $email")
        Unit
    }

    companion object {
        private const val TAG = "SupabaseAuth"
    }
}
