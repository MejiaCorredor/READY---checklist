package com.example.ready.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ready.data.model.Task
import com.example.ready.data.repository.TaskRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val taskRepository: TaskRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadTaskStats()
    }

    private fun loadTaskStats() {
        viewModelScope.launch {
            try {
                taskRepository.getAllTasks()
                    .map { tasks ->
                        val pending = tasks.count { !it.isCompleted }
                        val completed = tasks.count { it.isCompleted }
                        TaskStats(
                            pending = pending,
                            completed = completed,
                            total = tasks.size
                        )
                    }
                    .collect { stats ->
                        _uiState.value = HomeUiState.Success(stats)
                    }
            } catch (e: Exception) {
                _uiState.value = HomeUiState.Error(e.message ?: "Error al cargar estadísticas")
            }
        }
    }

    fun refresh() {
        _uiState.value = HomeUiState.Loading
        loadTaskStats()
    }
}
