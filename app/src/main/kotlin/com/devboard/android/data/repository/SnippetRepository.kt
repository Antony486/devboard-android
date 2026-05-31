package com.devboard.android.data.repository

import com.devboard.android.data.local.dao.SnippetDao
import com.devboard.android.data.remote.api.SnippetApiService
import com.devboard.android.data.remote.dto.CreateSnippetRequest
import com.devboard.android.data.remote.dto.UpdateSnippetRequest
import com.devboard.android.domain.model.Result
import com.devboard.android.domain.model.Snippet
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SnippetRepository(
    private val api: SnippetApiService,
    private val dao: SnippetDao
) {
    fun getSnippets(): Flow<List<Snippet>> =
        dao.getAllSnippets().map { list -> list.map { it.toDomain() } }

    fun getFavorites(): Flow<List<Snippet>> =
        dao.getFavoriteSnippets().map { list -> list.map { it.toDomain() } }

    fun getByLanguage(language: String): Flow<List<Snippet>> =
        dao.getSnippetsByLanguage(language).map { list -> list.map { it.toDomain() } }

    suspend fun syncSnippets(): Result<Unit> {
        return try {
            val remote = api.getSnippets()
            dao.clearAll()
            dao.upsertSnippets(remote.map { it.toEntity() })
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e.message ?: "Sync failed")
        }
    }

    suspend fun createSnippet(req: CreateSnippetRequest): Result<Snippet> {
        return try {
            val snippet = api.createSnippet(req)
            dao.upsertSnippet(snippet.toEntity())
            Result.Success(snippet.toDomain())
        } catch (e: Exception) {
            Result.Error(e.message ?: "Failed to create snippet")
        }
    }

    suspend fun updateSnippet(id: Int, req: UpdateSnippetRequest): Result<Snippet> {
        return try {
            val snippet = api.updateSnippet(id, req)
            dao.upsertSnippet(snippet.toEntity())
            Result.Success(snippet.toDomain())
        } catch (e: Exception) {
            Result.Error(e.message ?: "Failed to update snippet")
        }
    }

    suspend fun deleteSnippet(id: Int): Result<Unit> {
        return try {
            api.deleteSnippet(id)
            dao.deleteSnippet(id)
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Error(e.message ?: "Failed to delete snippet")
        }
    }
}
