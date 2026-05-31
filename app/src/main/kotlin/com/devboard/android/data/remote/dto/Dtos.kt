package com.devboard.android.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String
)

@Serializable
data class LoginRequest(
    val email: String,
    val password: String
)

@Serializable
data class AuthResponse(
    val token: String,
    val userId: Int,
    val username: String,
    val email: String
)

@Serializable
data class TaskDto(
    val id: Int,
    val userId: Int,
    val title: String,
    val description: String? = null,
    val status: String,
    val priority: String,
    val tags: String? = null,
    val dueDate: String? = null,
    val createdAt: String,
    val updatedAt: String
)

@Serializable
data class CreateTaskRequest(
    val title: String,
    val description: String? = null,
    val status: String = "TODO",
    val priority: String = "MEDIUM",
    val tags: String? = null,
    val dueDate: String? = null
)

@Serializable
data class UpdateTaskRequest(
    val title: String? = null,
    val description: String? = null,
    val status: String? = null,
    val priority: String? = null,
    val tags: String? = null,
    val dueDate: String? = null
)

@Serializable
data class SnippetDto(
    val id: Int,
    val userId: Int,
    val title: String,
    val description: String? = null,
    val code: String,
    val language: String,
    val tags: String? = null,
    val isFavorite: Boolean,
    val createdAt: String,
    val updatedAt: String
)

@Serializable
data class CreateSnippetRequest(
    val title: String,
    val description: String? = null,
    val code: String,
    val language: String,
    val tags: String? = null,
    val isFavorite: Boolean = false
)

@Serializable
data class UpdateSnippetRequest(
    val title: String? = null,
    val description: String? = null,
    val code: String? = null,
    val language: String? = null,
    val tags: String? = null,
    val isFavorite: Boolean? = null
)

@Serializable
data class GoalDto(
    val id: Int,
    val userId: Int,
    val title: String,
    val description: String? = null,
    val targetValue: Int,
    val currentValue: Int,
    val unit: String,
    val deadline: String? = null,
    val isCompleted: Boolean,
    val createdAt: String,
    val updatedAt: String
)

@Serializable
data class CreateGoalRequest(
    val title: String,
    val description: String? = null,
    val targetValue: Int,
    val unit: String = "tasks",
    val deadline: String? = null
)

@Serializable
data class UpdateGoalRequest(
    val title: String? = null,
    val description: String? = null,
    val targetValue: Int? = null,
    val currentValue: Int? = null,
    val unit: String? = null,
    val deadline: String? = null,
    val isCompleted: Boolean? = null
)

@Serializable
data class MessageResponse(val message: String)

@Serializable
data class ErrorResponse(val error: String)
