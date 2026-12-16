package com.jimnasio.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jimnasio.app.domain.model.PantallaUsuarioData
import com.jimnasio.app.domain.model.UsuarioPublico
import com.jimnasio.app.domain.repository.PerfilRepository
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

class PerfilViewModel(
    private val perfilRepository: PerfilRepository
) : ViewModel() {

    private var _uiState = PerfilUiState()
    val uiState: StateFlow<PerfilUiState> = _uiState.stateIn(viewModelScope)

    private var _error = ""
    val error: StateFlow<String> = flow { emit(_error) }.stateIn(viewModelScope)

    fun cargarPerfil(sesion: UsuarioPublico?) {
        viewModelScope.launch {
            _uiState = _uiState.copy(cargando = true, error = null)
            try {
                val datos = perfilRepository.cargarPerfil(sesion)
                _uiState = _uiState.copy(cargando = false, datos = datos)
            } catch (e: Exception) {
                _uiState = _uiState.copy(cargando = false, error = e.message)
                _error = e.message ?: "Error desconocido"
            }
        }
    }

    fun limpiarError() {
        _error = ""
        _uiState = _uiState.copy(error = null)
    }
}

data class PerfilUiState(
    val cargando: Boolean = false,
    val datos: PantallaUsuarioData? = null,
    val error: String? = null
)
