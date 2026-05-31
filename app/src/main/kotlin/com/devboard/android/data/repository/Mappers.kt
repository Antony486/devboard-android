package com.devboard.android.data.repository

import com.devboard.android.data.local.entity.GoalEntity
import com.devboard.android.data.local.entity.SnippetEntity
import com.devboard.android.data.local.entity.TaskEntity
import com.devboard.android.data.remote.dto.GoalDto
import com.devboard.android.data.remote.dto.SnippetDto
import com.devboard.android.data.remote.dto.TaskDto
import com.devboard.android.domain.model.*

// Task mappers
fun TaskDto.toEntity() = TaskEntity(
    id = id, userId = userId, title = title, description = description,
    status = status, priority = priority, tags = tags, dueDate = dueDate,
    createdAt = createdAt, updatedAt = updatedAt
)

fun TaskEntity.toDomain() = Task(
    id = id, userId = userId, title = title, description = description,
    status = TaskStatus.from(status), priority = TaskPriority.from(priority),
    tags = tags?.split(",")?.map { it.trim() }?.filter { it.isNotBlank() } ?: emptyList(),
    dueDate = dueDate, createdAt = createdAt, updatedAt = updatedAt
)

fun TaskDto.toDomain() = toEntity().toDomain()

// Snippet mappers
fun SnippetDto.toEntity() = SnippetEntity(
    id = id, userId = userId, title = title, description = description,
    code = code, language = language, tags = tags, isFavorite = isFavorite,
    createdAt = createdAt, updatedAt = updatedAt
)

fun SnippetEntity.toDomain() = Snippet(
    id = id, userId = userId, title = title, description = description,
    code = code, language = language,
    tags = tags?.split(",")?.map { it.trim() }?.filter { it.isNotBlank() } ?: emptyList(),
    isFavorite = isFavorite, createdAt = createdAt, updatedAt = updatedAt
)

fun SnippetDto.toDomain() = toEntity().toDomain()

// Goal mappers
fun GoalDto.toEntity() = GoalEntity(
    id = id, userId = userId, title = title, description = description,
    targetValue = targetValue, currentValue = currentValue, unit = unit,
    deadline = deadline, isCompleted = isCompleted,
    createdAt = createdAt, updatedAt = updatedAt
)

fun GoalEntity.toDomain() = Goal(
    id = id, userId = userId, title = title, description = description,
    targetValue = targetValue, currentValue = currentValue, unit = unit,
    deadline = deadline, isCompleted = isCompleted,
    createdAt = createdAt, updatedAt = updatedAt
)

fun GoalDto.toDomain() = toEntity().toDomain()
