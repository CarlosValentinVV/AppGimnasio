package com.jimnasio.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jimnasio.app.domain.model.ClaseGym
import com.jimnasio.app.domain.repository.ClasesRepository
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class HomeViewModel(
    private val clasesRepository: ClasesRepository
) : ViewModel() {

    private var _uiState = HomeUiState()
    val uiState: StateFlow<HomeUiState> = _uiState.stateIn(viewModelScope)

    val categoriaSeleccionada: String
    get() = _uiState.value.categoriaSeleccionada

    fun setCategoria(categoria: String) {
        _uiState = _uiState.copy(categoriaSeleccionada = categoria)
        cargarClases()
    }

    private fun cargarClases() {
        viewModelScope.launch {
            _uiState = _uiState.copy(cargando = true)
            try {
                val clases = clasesRepository.listarClases(categoriaSeleccionada)
                _uiState = _uiState.copy(cargando = false, clases = clases)
            } catch (e: Exception) {
                _uiState = _uiState.copy(cargando = false, error = e.message)
            }
        }
    }

    init {
        cargarClases()
    }
}

data class HomeUiState(
    val cargando: Boolean = false,
    val clases: List<ClaseGym> = emptyList(),
    val categoriaSeleccionada: String = "todas",
    val error: String? = null
)
