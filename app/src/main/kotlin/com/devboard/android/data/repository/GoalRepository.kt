package com.devboard.android.data.repository

import com.devboard.android.data.local.dao.GoalDao
import com.devboard.android.data.remote.api.GoalApiService
import com.devboard.android.data.remote.dto.CreateGoalRequest
import com.devboard.android.data.remote.dto.UpdateGoalRequest
import com.devboard.android.domain.model.Goal
import com.devboard.android.domain.model.Result
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class GoalRepository(
    private val api: GoalApiService,
    private val dao: GoalDao
) {
    fun getGoals(): Flow<List<Goal>> =
        dao.getAllGoals().map { list -> list.map { it.toDomain() } }

    suspend fun syncGoals(): Result<Unit> {
        return try {
            val remote = api.getGoals()
            dao.clearAll()
            dao.upsertGoals(remote.map { it.toEntity() })
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e.message ?: "Sync failed")
        }
    }

    suspend fun createGoal(req: CreateGoalRequest): Result<Goal> {
        return try {
            val goal = api.createGoal(req)
            dao.upsertGoal(goal.toEntity())
            Result.Success(goal.toDomain())
        } catch (e: Exception) {
            Result.Error(e.message ?: "Failed to create goal")
        }
    }

    suspend fun updateGoal(id: Int, req: UpdateGoalRequest): Result<Goal> {
        return try {
            val goal = api.updateGoal(id, req)
            dao.upsertGoal(goal.toEntity())
            Result.Success(goal.toDomain())
        } catch (e: Exception) {
            Result.Error(e.message ?: "Failed to update goal")
        }
    }

    suspend fun deleteGoal(id: Int): Result<Unit> {
        return try {
            api.deleteGoal(id)
            dao.deleteGoal(id)
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e.message ?: "Failed to delete goal")
        }
    }
}
