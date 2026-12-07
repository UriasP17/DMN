package com.example.sem14_practica17

sealed interface UiState {

    data object Loading : UiState

    data class Success(
        val data: List<String>
    ) : UiState

    data class Error(
        val message: String
    ) : UiState
}
