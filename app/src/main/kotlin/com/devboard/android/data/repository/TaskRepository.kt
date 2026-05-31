package com.devboard.android.data.repository

import com.devboard.android.data.local.dao.TaskDao
import com.devboard.android.data.remote.api.TaskApiService
import com.devboard.android.data.remote.dto.CreateTaskRequest
import com.devboard.android.data.remote.dto.UpdateTaskRequest
import com.devboard.android.domain.model.Result
import com.devboard.android.domain.model.Task
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class TaskRepository(
    private val api: TaskApiService,
    private val dao: TaskDao
) {
    fun getTasks(): Flow<List<Task>> = dao.getAllTasks().map { list -> list.map { it.toDomain() } }

    fun getTasksByStatus(status: String): Flow<List<Task>> =
        dao.getTasksByStatus(status).map { list -> list.map { it.toDomain() } }

    suspend fun syncTasks(): Result<Unit> {
        return try {
            val remote = api.getTasks()
            dao.clearAll()
            dao.upsertTasks(remote.map { it.toEntity() })
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e.message ?: "Sync failed")
        }
    }

    suspend fun createTask(
        title: String,
        description: String?,
        status: String,
        priority: String,
        tags: String?,
        dueDate: String?
    ): Result<Task> {
        return try {
            val task = api.createTask(CreateTaskRequest(title, description, status, priority, tags, dueDate))
            dao.upsertTask(task.toEntity())
            Result.Success(task.toDomain())
        } catch (e: Exception) {
            Result.Error(e.message ?: "Failed to create task")
        }
    }

    suspend fun updateTask(id: Int, req: UpdateTaskRequest): Result<Task> {
        return try {
            val task = api.updateTask(id, req)
            dao.upsertTask(task.toEntity())
            Result.Success(task.toDomain())
        } catch (e: Exception) {
            Result.Error(e.message ?: "Failed to update task")
        }
    }

    suspend fun deleteTask(id: Int): Result<Unit> {
        return try {
            api.deleteTask(id)
            dao.deleteTask(id)
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e.message ?: "Failed to delete task")
        }
    }
}
