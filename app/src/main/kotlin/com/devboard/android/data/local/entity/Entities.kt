package com.devboard.android.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey val id: Int,
    val userId: Int,
    val title: String,
    val description: String?,
    val status: String,
    val priority: String,
    val tags: String?,
    val dueDate: String?,
    val createdAt: String,
    val updatedAt: String,
    val isSynced: Boolean = true
)

@Entity(tableName = "snippets")
data class SnippetEntity(
    @PrimaryKey val id: Int,
    val userId: Int,
    val title: String,
    val description: String?,
    val code: String,
    val language: String,
    val tags: String?,
    val isFavorite: Boolean,
    val createdAt: String,
    val updatedAt: String,
    val isSynced: Boolean = true
)

@Entity(tableName = "goals")
data class GoalEntity(
    @PrimaryKey val id: Int,
    val userId: Int,
    val title: String,
    val description: String?,
    val targetValue: Int,
    val currentValue: Int,
    val unit: String,
    val deadline: String?,
    val isCompleted: Boolean,
    val createdAt: String,
    val updatedAt: String,
    val isSynced: Boolean = true
)
