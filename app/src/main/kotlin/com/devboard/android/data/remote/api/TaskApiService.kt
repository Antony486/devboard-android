package com.devboard.android.data.remote.api

import com.devboard.android.data.remote.dto.*
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*

class TaskApiService(private val client: HttpClient) {

    suspend fun getTasks(status: String? = null): List<TaskDto> {
        val response = client.get("tasks") {
            status?.let { parameter("status", it) }
        }
        if (!response.status.isSuccess()) {
            val error = try { response.body<ErrorResponse>() } catch (e: Exception) { ErrorResponse("Failed to fetch tasks: ${response.status.description}") }
            throw Exception(error.error)
        }
        return response.body()
    }

    suspend fun getTask(id: Int): TaskDto {
        val response = client.get("tasks/$id")
        if (!response.status.isSuccess()) {
            val error = try { response.body<ErrorResponse>() } catch (e: Exception) { ErrorResponse("Failed to fetch task: ${response.status.description}") }
            throw Exception(error.error)
        }
        return response.body()
    }

    suspend fun createTask(req: CreateTaskRequest): TaskDto {
        val response = client.post("tasks") {
            contentType(ContentType.Application.Json)
            setBody(req)
        }
        if (!response.status.isSuccess()) {
            val error = try { response.body<ErrorResponse>() } catch (e: Exception) { ErrorResponse("Failed to create task: ${response.status.description}") }
            throw Exception(error.error)
        }
        return response.body()
    }

    suspend fun updateTask(id: Int, req: UpdateTaskRequest): TaskDto {
        val response = client.put("tasks/$id") {
            contentType(ContentType.Application.Json)
            setBody(req)
        }
        if (!response.status.isSuccess()) {
            val error = try { response.body<ErrorResponse>() } catch (e: Exception) { ErrorResponse("Failed to update task: ${response.status.description}") }
            throw Exception(error.error)
        }
        return response.body()
    }

    suspend fun deleteTask(id: Int): MessageResponse {
        val response = client.delete("tasks/$id")
        if (!response.status.isSuccess()) {
            val error = try { response.body<ErrorResponse>() } catch (e: Exception) { ErrorResponse("Failed to delete task: ${response.status.description}") }
            throw Exception(error.error)
        }
        return response.body()
    }
}
