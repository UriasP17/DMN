package com.example.sem14_practica17

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PracticaViewModel : ViewModel() {

    private val _uiState =
        MutableStateFlow<UiState>(UiState.Loading)

    val uiState: StateFlow<UiState> =
        _uiState.asStateFlow()

    private var tareaActual: Job? = null

    init {
        cargarDatos()
    }

    fun cargarDatos(simularError: Boolean = false) {

        tareaActual?.cancel()

        tareaActual = viewModelScope.launch {

            _uiState.value = UiState.Loading

            try {
                // Simula una consulta que tarda 2 segundos.
                delay(2000)

                if (simularError) {
                    throw IllegalStateException(
                        "No fue posible obtener la información."
                    )
                }

                val materias = listOf(
                    "Desarrollo Móvil Nativo",
                    "Bases de Datos",
                    "Ingeniería de Software",
                    "Programación Backend",
                    "Sistemas de Recomendación"
                )

                _uiState.value = UiState.Success(materias)

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {
                _uiState.value = UiState.Error(
                    e.message ?: "Ocurrió un error inesperado"
                )
            }
        }
    }

    fun reintentar() {
        cargarDatos()
    }
}
