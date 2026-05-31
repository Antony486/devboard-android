package com.devboard.android.data.repository

import com.devboard.android.data.remote.api.AuthApiService
import com.devboard.android.domain.model.Result
import com.devboard.android.domain.model.User
import com.devboard.android.util.TokenManager

class AuthRepository(
    private val api: AuthApiService,
    private val tokenManager: TokenManager
) {
    suspend fun login(email: String, password: String): Result<User> {
        return try {
            val response = api.login(email, password)
            tokenManager.saveSession(response.token, response.userId, response.username, response.email)
            Result.Success(User(response.userId, response.username, response.email, response.token))
        } catch (e: Exception) {
            Result.Error(e.message ?: "Login failed")
        }
    }

    suspend fun register(username: String, email: String, password: String): Result<User> {
        return try {
            val response = api.register(username, email, password)
            tokenManager.saveSession(response.token, response.userId, response.username, response.email)
            Result.Success(User(response.userId, response.username, response.email, response.token))
        } catch (e: Exception) {
            Result.Error(e.message ?: "Registration failed")
        }
    }

    suspend fun logout() {
        tokenManager.clearSession()
    }

    suspend fun isLoggedIn() = tokenManager.isLoggedIn()
}
