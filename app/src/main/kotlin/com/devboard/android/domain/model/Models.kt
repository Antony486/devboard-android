package com.devboard.android.domain.model

data class Task(
    val id: Int,
    val userId: Int,
    val title: String,
    val description: String?,
    val status: TaskStatus,
    val priority: TaskPriority,
    val tags: List<String>,
    val dueDate: String?,
    val createdAt: String,
    val updatedAt: String
)

enum class TaskStatus(val value: String, val label: String) {
    TODO("TODO", "To Do"),
    IN_PROGRESS("IN_PROGRESS", "In Progress"),
    DONE("DONE", "Done");

    companion object {
        fun from(value: String) = entries.find { it.value == value } ?: TODO
    }
}

enum class TaskPriority(val value: String, val label: String) {
    LOW("LOW", "Low"),
    MEDIUM("MEDIUM", "Medium"),
    HIGH("HIGH", "High");

    companion object {
        fun from(value: String) = entries.find { it.value == value } ?: MEDIUM
    }
}

data class Snippet(
    val id: Int,
    val userId: Int,
    val title: String,
    val description: String?,
    val code: String,
    val language: String,
    val tags: List<String>,
    val isFavorite: Boolean,
    val createdAt: String,
    val updatedAt: String
)

data class Goal(
    val id: Int,
    val userId: Int,
    val title: String,
    val description: String?,
    val targetValue: Int,
    val currentValue: Int,
    val unit: String,
    val deadline: String?,
    val isCompleted: Boolean,
    val createdAt: String,
    val updatedAt: String
) {
    val progressPercent: Float get() =
        if (targetValue == 0) 0f else (currentValue.toFloat() / targetValue).coerceIn(0f, 1f)
}

data class User(
    val id: Int,
    val username: String,
    val email: String,
    val token: String
)

sealed class Result<out T> {
    data class Success<T>(val data: T) : Result<T>()
    data class Error(val message: String) : Result<Nothing>()
    object Loading : Result<Nothing>()
}
