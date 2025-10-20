package com.example.ready.ui.screens.tasklist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ready.data.model.Task
import com.example.ready.data.model.TaskPriority
import com.example.ready.data.repository.TaskRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TaskListViewModel @Inject constructor(
    private val taskRepository: TaskRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<TaskListUiState>(TaskListUiState.Loading)
    val uiState: StateFlow<TaskListUiState> = _uiState

    private var searchJob: Job? = null
    private var currentQuery: String = ""

    init {
        loadTasks()
    }

    private fun loadTasks() {
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            taskRepository.getAllTasks()
                .map { tasks ->
                    tasks.filter { task ->
                        currentQuery.isEmpty() || 
                        task.title.contains(currentQuery, ignoreCase = true) ||
                        task.description?.contains(currentQuery, ignoreCase = true) == true
                    }
                }
                .collect { tasks ->
                    _uiState.value = TaskListUiState.Success(tasks)
                }
        }
    }

    fun searchTasks(query: String) {
        currentQuery = query
        loadTasks()
    }

    fun onTaskChecked(task: Task, isChecked: Boolean) {
        viewModelScope.launch {
            taskRepository.updateTask(
                task.copy(
                    isCompleted = isChecked,
                    updatedAt = java.time.LocalDateTime.now()
                )
            )
        }
    }

    fun deleteTask(task: Task) {
        viewModelScope.launch {
            taskRepository.deleteTask(task)
        }
    }

    fun deleteCompletedTasks() {
        viewModelScope.launch {
            taskRepository.deleteCompletedTasks()
        }
    }
}

sealed class TaskListUiState {
    object Loading : TaskListUiState()
    data class Success(val tasks: List<Task>) : TaskListUiState()
    data class Error(val message: String) : TaskListUiState()
}
