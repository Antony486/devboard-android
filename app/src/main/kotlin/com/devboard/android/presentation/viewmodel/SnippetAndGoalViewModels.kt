package com.devboard.android.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.devboard.android.data.remote.dto.CreateSnippetRequest
import com.devboard.android.data.remote.dto.CreateGoalRequest
import com.devboard.android.data.remote.dto.UpdateSnippetRequest
import com.devboard.android.data.remote.dto.UpdateGoalRequest
import com.devboard.android.data.repository.GoalRepository
import com.devboard.android.data.repository.SnippetRepository
import com.devboard.android.domain.model.Goal
import com.devboard.android.domain.model.Result
import com.devboard.android.domain.model.Snippet
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

// --- Snippet ViewModel ---

data class SnippetUiState(
    val snippets: List<Snippet> = emptyList(),
    val isLoading: Boolean = false,
    val isSyncing: Boolean = false,
    val error: String? = null,
    val successMessage: String? = null
)

class SnippetViewModel(private val repo: SnippetRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(SnippetUiState())
    val uiState: StateFlow<SnippetUiState> = _uiState.asStateFlow()

    init {
        observeSnippets()
        syncSnippets()
    }

    private fun observeSnippets() {
        viewModelScope.launch {
            repo.getSnippets().collect { snippets ->
                _uiState.value = _uiState.value.copy(snippets = snippets)
            }
        }
    }

    fun syncSnippets() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSyncing = true)
            when (val r = repo.syncSnippets()) {
                is Result.Error -> _uiState.value = _uiState.value.copy(isSyncing = false, error = r.message)
                else -> _uiState.value = _uiState.value.copy(isSyncing = false)
            }
        }
    }

    fun createSnippet(req: CreateSnippetRequest) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            when (val r = repo.createSnippet(req)) {
                is Result.Success -> _uiState.value = _uiState.value.copy(isLoading = false, successMessage = "Snippet saved!")
                is Result.Error -> _uiState.value = _uiState.value.copy(isLoading = false, error = r.message)
                Result.Loading -> {}
            }
        }
    }

    fun updateSnippet(id: Int, req: UpdateSnippetRequest) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            when (val r = repo.updateSnippet(id, req)) {
                is Result.Success -> _uiState.value = _uiState.value.copy(isLoading = false, successMessage = "Snippet updated!")
                is Result.Error -> _uiState.value = _uiState.value.copy(isLoading = false, error = r.message)
                Result.Loading -> {}
            }
        }
    }

    fun toggleFavorite(snippet: Snippet) {
        viewModelScope.launch {
            repo.updateSnippet(snippet.id, UpdateSnippetRequest(isFavorite = !snippet.isFavorite))
        }
    }

    fun deleteSnippet(id: Int) {
        viewModelScope.launch {
            when (val r = repo.deleteSnippet(id)) {
                is Result.Success -> _uiState.value = _uiState.value.copy(successMessage = "Snippet deleted")
                is Result.Error -> _uiState.value = _uiState.value.copy(error = r.message)
                Result.Loading -> {}
            }
        }
    }

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(error = null, successMessage = null)
    }
}

// --- Goal ViewModel ---

data class GoalUiState(
    val goals: List<Goal> = emptyList(),
    val isLoading: Boolean = false,
    val isSyncing: Boolean = false,
    val error: String? = null,
    val successMessage: String? = null
)

class GoalViewModel(private val repo: GoalRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(GoalUiState())
    val uiState: StateFlow<GoalUiState> = _uiState.asStateFlow()

    init {
        observeGoals()
        syncGoals()
    }

    private fun observeGoals() {
        viewModelScope.launch {
            repo.getGoals().collect { goals ->
                _uiState.value = _uiState.value.copy(goals = goals)
            }
        }
    }

    fun syncGoals() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSyncing = true)
            when (val r = repo.syncGoals()) {
                is Result.Error -> _uiState.value = _uiState.value.copy(isSyncing = false, error = r.message)
                else -> _uiState.value = _uiState.value.copy(isSyncing = false)
            }
        }
    }

    fun createGoal(req: CreateGoalRequest) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            when (val r = repo.createGoal(req)) {
                is Result.Success -> _uiState.value = _uiState.value.copy(isLoading = false, successMessage = "Goal created!")
                is Result.Error -> _uiState.value = _uiState.value.copy(isLoading = false, error = r.message)
                Result.Loading -> {}
            }
        }
    }

    fun incrementGoal(goal: Goal) {
        viewModelScope.launch {
            val newValue = (goal.currentValue + 1).coerceAtMost(goal.targetValue)
            repo.updateGoal(goal.id, UpdateGoalRequest(
                currentValue = newValue,
                isCompleted = newValue >= goal.targetValue
            ))
        }
    }

    fun deleteGoal(id: Int) {
        viewModelScope.launch {
            when (val r = repo.deleteGoal(id)) {
                is Result.Success -> _uiState.value = _uiState.value.copy(successMessage = "Goal deleted")
                is Result.Error -> _uiState.value = _uiState.value.copy(error = r.message)
                Result.Loading -> {}
            }
        }
    }

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(error = null, successMessage = null)
    }
}
