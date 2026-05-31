package com.devboard.android.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.devboard.android.data.repository.GoalRepository
import com.devboard.android.data.repository.SnippetRepository
import com.devboard.android.data.repository.TaskRepository
import com.devboard.android.domain.model.Goal
import com.devboard.android.domain.model.Snippet
import com.devboard.android.domain.model.Task
import com.devboard.android.domain.model.TaskStatus
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class DashboardUiState(
    val totalTasks: Int = 0,
    val doneTasks: Int = 0,
    val inProgressTasks: Int = 0,
    val totalSnippets: Int = 0,
    val totalGoals: Int = 0,
    val completedGoals: Int = 0,
    val recentTasks: List<Task> = emptyList(),
    val recentSnippets: List<Snippet> = emptyList(),
    val activeGoals: List<Goal> = emptyList(),
    val isLoading: Boolean = false
)

class DashboardViewModel(
    private val taskRepo: TaskRepository,
    private val snippetRepo: SnippetRepository,
    private val goalRepo: GoalRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState(isLoading = true))
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        observeAll()
    }

    private fun observeAll() {
        viewModelScope.launch {
            combine(
                taskRepo.getTasks(),
                snippetRepo.getSnippets(),
                goalRepo.getGoals()
            ) { tasks, snippets, goals ->
                DashboardUiState(
                    totalTasks = tasks.size,
                    doneTasks = tasks.count { it.status == TaskStatus.DONE },
                    inProgressTasks = tasks.count { it.status == TaskStatus.IN_PROGRESS },
                    totalSnippets = snippets.size,
                    totalGoals = goals.size,
                    completedGoals = goals.count { it.isCompleted },
                    recentTasks = tasks.take(5),
                    recentSnippets = snippets.take(5),
                    activeGoals = goals.filter { !it.isCompleted }.take(3),
                    isLoading = false
                )
            }.collect { state ->
                _uiState.value = state
            }
        }
    }
}
