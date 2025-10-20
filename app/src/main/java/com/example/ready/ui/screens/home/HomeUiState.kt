package com.example.ready.ui.screens.home

data class TaskStats(
    val pending: Int = 0,
    val completed: Int = 0,
    val total: Int = 0
)

sealed class HomeUiState {
    data object Loading : HomeUiState()
    data class Success(val stats: TaskStats) : HomeUiState()
    data class Error(val message: String) : HomeUiState()
}
