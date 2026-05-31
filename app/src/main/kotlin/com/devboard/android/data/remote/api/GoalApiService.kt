package com.devboard.android.data.remote.api

import com.devboard.android.data.remote.dto.*
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*

class GoalApiService(private val client: HttpClient) {

    suspend fun getGoals(): List<GoalDto> {
        val response = client.get("goals")
        if (!response.status.isSuccess()) {
            val error = try { response.body<ErrorResponse>() } catch (e: Exception) { ErrorResponse("Failed to fetch goals: ${response.status.description}") }
            throw Exception(error.error)
        }
        return response.body()
    }

    suspend fun getGoal(id: Int): GoalDto {
        val response = client.get("goals/$id")
        if (!response.status.isSuccess()) {
            val error = try { response.body<ErrorResponse>() } catch (e: Exception) { ErrorResponse("Failed to fetch goal: ${response.status.description}") }
            throw Exception(error.error)
        }
        return response.body()
    }

    suspend fun createGoal(req: CreateGoalRequest): GoalDto {
        val response = client.post("goals") {
            contentType(ContentType.Application.Json)
            setBody(req)
        }
        if (!response.status.isSuccess()) {
            val error = try { response.body<ErrorResponse>() } catch (e: Exception) { ErrorResponse("Failed to create goal: ${response.status.description}") }
            throw Exception(error.error)
        }
        return response.body()
    }

    suspend fun updateGoal(id: Int, req: UpdateGoalRequest): GoalDto {
        val response = client.put("goals/$id") {
            contentType(ContentType.Application.Json)
            setBody(req)
        }
        if (!response.status.isSuccess()) {
            val error = try { response.body<ErrorResponse>() } catch (e: Exception) { ErrorResponse("Failed to update goal: ${response.status.description}") }
            throw Exception(error.error)
        }
        return response.body()
    }

    suspend fun deleteGoal(id: Int): MessageResponse {
        val response = client.delete("goals/$id")
        if (!response.status.isSuccess()) {
            val error = try { response.body<ErrorResponse>() } catch (e: Exception) { ErrorResponse("Failed to delete goal: ${response.status.description}") }
            throw Exception(error.error)
        }
        return response.body()
    }
}
