package com.devboard.android.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.devboard.android.data.remote.dto.UpdateTaskRequest
import com.devboard.android.data.repository.TaskRepository
import com.devboard.android.domain.model.Result
import com.devboard.android.domain.model.Task
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class TaskUiState(
    val tasks: List<Task> = emptyList(),
    val isLoading: Boolean = false,
    val isSyncing: Boolean = false,
    val error: String? = null,
    val successMessage: String? = null
)

class TaskViewModel(private val repo: TaskRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(TaskUiState())
    val uiState: StateFlow<TaskUiState> = _uiState.asStateFlow()

    init {
        observeTasks()
        syncTasks()
    }

    private fun observeTasks() {
        viewModelScope.launch {
            repo.getTasks().collect { tasks ->
                _uiState.value = _uiState.value.copy(tasks = tasks)
            }
        }
    }

    fun syncTasks() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSyncing = true)
            when (val r = repo.syncTasks()) {
                is Result.Error -> _uiState.value = _uiState.value.copy(isSyncing = false, error = r.message)
                else -> _uiState.value = _uiState.value.copy(isSyncing = false)
            }
        }
    }

    fun createTask(title: String, description: String?, status: String, priority: String, tags: String?, dueDate: String?) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            when (val r = repo.createTask(title, description, status, priority, tags, dueDate)) {
                is Result.Success -> _uiState.value = _uiState.value.copy(isLoading = false, successMessage = "Task created!")
                is Result.Error -> _uiState.value = _uiState.value.copy(isLoading = false, error = r.message)
                Result.Loading -> {}
            }
        }
    }

    fun updateTask(id: Int, req: UpdateTaskRequest) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            when (val r = repo.updateTask(id, req)) {
                is Result.Success -> _uiState.value = _uiState.value.copy(isLoading = false, successMessage = "Task updated!")
                is Result.Error -> _uiState.value = _uiState.value.copy(isLoading = false, error = r.message)
                Result.Loading -> {}
            }
        }
    }

    fun deleteTask(id: Int) {
        viewModelScope.launch {
            when (val r = repo.deleteTask(id)) {
                is Result.Success -> _uiState.value = _uiState.value.copy(successMessage = "Task deleted")
                is Result.Error -> _uiState.value = _uiState.value.copy(error = r.message)
                Result.Loading -> {}
            }
        }
    }

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(error = null, successMessage = null)
    }
}
