package com.devboard.android.data.remote.api

import com.devboard.android.data.remote.dto.*
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*

class SnippetApiService(private val client: HttpClient) {

    suspend fun getSnippets(language: String? = null, favoritesOnly: Boolean = false): List<SnippetDto> {
        val response = client.get("snippets") {
            language?.let { parameter("language", it) }
            if (favoritesOnly) parameter("favorites", true)
        }
        if (!response.status.isSuccess()) {
            val error = try { response.body<ErrorResponse>() } catch (e: Exception) { ErrorResponse("Failed to fetch snippets: ${response.status.description}") }
            throw Exception(error.error)
        }
        return response.body()
    }

    suspend fun getSnippet(id: Int): SnippetDto {
        val response = client.get("snippets/$id")
        if (!response.status.isSuccess()) {
            val error = try { response.body<ErrorResponse>() } catch (e: Exception) { ErrorResponse("Failed to fetch snippet: ${response.status.description}") }
            throw Exception(error.error)
        }
        return response.body()
    }

    suspend fun createSnippet(req: CreateSnippetRequest): SnippetDto {
        val response = client.post("snippets") {
            contentType(ContentType.Application.Json)
            setBody(req)
        }
        if (!response.status.isSuccess()) {
            val error = try { response.body<ErrorResponse>() } catch (e: Exception) { ErrorResponse("Failed to create snippet: ${response.status.description}") }
            throw Exception(error.error)
        }
        return response.body()
    }

    suspend fun updateSnippet(id: Int, req: UpdateSnippetRequest): SnippetDto {
        val response = client.put("snippets/$id") {
            contentType(ContentType.Application.Json)
            setBody(req)
        }
        if (!response.status.isSuccess()) {
            val error = try { response.body<ErrorResponse>() } catch (e: Exception) { ErrorResponse("Failed to update snippet: ${response.status.description}") }
            throw Exception(error.error)
        }
        return response.body()
    }

    suspend fun deleteSnippet(id: Int): MessageResponse {
        val response = client.delete("snippets/$id")
        if (!response.status.isSuccess()) {
            val error = try { response.body<ErrorResponse>() } catch (e: Exception) { ErrorResponse("Failed to delete snippet: ${response.status.description}") }
            throw Exception(error.error)
        }
        return response.body()
    }
}
