package com.jimnasio.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jimnasio.app.domain.model.DatosRegistro
import com.jimnasio.app.domain.repository.AuthRepository
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

class LoginViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private var _uiState = LoginUiState()
    val uiState: StateFlow<LoginUiState> = _uiState.stateIn(viewModelScope)

    private var _error = ""
    val error: StateFlow<String> = flow { emit(_error) }.stateIn(viewModelScope)

    val modoRegistro: Boolean
    get() = _uiState.value.modoRegistro

    fun setModoRegistro(registro: Boolean) {
        _uiState = _uiState.copy(modoRegistro = registro)
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _uiState = _uiState.copy(cargando = true, error = null)
            try {
                authRepository.iniciarSesion(email, password)
                _uiState = _uiState.copy(cargando = false, autenticado = true)
            } catch (e: Exception) {
                _uiState = _uiState.copy(cargando = false, error = e.message)
                _error = e.message ?: "Error desconocido"
            }
        }
    }

    fun registrar(datos: DatosRegistro) {
        viewModelScope.launch {
            _uiState = _uiState.copy(cargando = true, error = null)
            try {
                authRepository.registrar(datos)
                _uiState = _uiState.copy(cargando = false, autenticado = true)
            } catch (e: Exception) {
                _uiState = _uiState.copy(cargando = false, error = e.message)
                _error = e.message ?: "Error desconocido"
            }
        }
    }

    fun cerrarSesion() {
        viewModelScope.launch {
            authRepository.cerrarSesion()
            _uiState = _uiState.copy(autenticado = false)
        }
    }

    fun limpiarError() {
        _error = ""
        _uiState = _uiState.copy(error = null)
    }
}

data class LoginUiState(
    val modoRegistro: Boolean = false,
    val cargando: Boolean = false,
    val autenticado: Boolean = false,
    val error: String? = null
)
