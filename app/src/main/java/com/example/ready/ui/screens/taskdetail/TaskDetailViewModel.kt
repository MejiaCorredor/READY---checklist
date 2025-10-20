package com.example.ready.ui.screens.taskdetail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ready.data.model.Task
import com.example.ready.data.repository.TaskRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TaskDetailViewModel @Inject constructor(
    private val taskRepository: TaskRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _uiState = MutableStateFlow<TaskDetailUiState>(TaskDetailUiState.Loading)
    val uiState: StateFlow<TaskDetailUiState> = _uiState.asStateFlow()

    private var currentTask: Task? = null

    init {
        val taskId = savedStateHandle.get<Long>("taskId")
        if (taskId != null) {
            loadTask(taskId)
        } else {
            _uiState.value = TaskDetailUiState.Error("ID de tarea no proporcionado")
        }
    }

    fun loadTask(taskId: Long) {
        viewModelScope.launch {
            _uiState.value = TaskDetailUiState.Loading
            try {
                taskRepository.getTaskById(taskId)?.let { task ->
                    currentTask = task
                    _uiState.value = TaskDetailUiState.Success(task)
                } ?: run {
                    _uiState.value = TaskDetailUiState.Error("Tarea no encontrada")
                }
            } catch (e: Exception) {
                _uiState.value = TaskDetailUiState.Error("Error al cargar la tarea: ${e.message}")
            }
        }
    }

    fun updateTask(updatedTask: Task? = null) {
        viewModelScope.launch {
            try {
                val taskToUpdate = updatedTask ?: (uiState.value as? TaskDetailUiState.Success)?.task
                taskToUpdate?.let { task ->
                    taskRepository.updateTask(task)
                    currentTask = task
                    _uiState.value = TaskDetailUiState.Success(task)
                }
            } catch (e: Exception) {
                _uiState.value = TaskDetailUiState.Error("Error al actualizar la tarea: ${e.message}")
            }
        }
    }

    fun completeTask(task: Task) {
        viewModelScope.launch {
            try {
                val completedTask = task.copy(
                    isCompleted = true,
                    updatedAt = java.time.LocalDateTime.now()
                )
                taskRepository.updateTask(completedTask)
                currentTask = completedTask
                _uiState.value = TaskDetailUiState.Success(completedTask)
            } catch (e: Exception) {
                _uiState.value = TaskDetailUiState.Error("Error al marcar como completada: ${e.message}")
            }
        }
    }
}

sealed class TaskDetailUiState {
    object Loading : TaskDetailUiState()
    data class Success(val task: Task) : TaskDetailUiState()
    data class Error(val message: String) : TaskDetailUiState()
}
