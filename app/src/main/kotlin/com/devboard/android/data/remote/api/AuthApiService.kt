package com.devboard.android.data.remote.api

import com.devboard.android.data.remote.dto.AuthResponse
import com.devboard.android.data.remote.dto.ErrorResponse
import com.devboard.android.data.remote.dto.LoginRequest
import com.devboard.android.data.remote.dto.RegisterRequest
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*

class AuthApiService(private val client: HttpClient) {

    suspend fun register(username: String, email: String, password: String): AuthResponse {
        val response = client.post("auth/register") {
            contentType(ContentType.Application.Json)
            setBody(RegisterRequest(username, email, password))
        }
        if (!response.status.isSuccess()) {
            val error = try { response.body<ErrorResponse>() } catch (e: Exception) { ErrorResponse("Registration failed: ${response.status.description}") }
            throw Exception(error.error)
        }
        return response.body()
    }

    suspend fun login(email: String, password: String): AuthResponse {
        val response = client.post("auth/login") {
            contentType(ContentType.Application.Json)
            setBody(LoginRequest(email, password))
        }
        if (!response.status.isSuccess()) {
            val error = try { response.body<ErrorResponse>() } catch (e: Exception) { ErrorResponse("Login failed: ${response.status.description}") }
            throw Exception(error.error)
        }
        return response.body()
    }
}
