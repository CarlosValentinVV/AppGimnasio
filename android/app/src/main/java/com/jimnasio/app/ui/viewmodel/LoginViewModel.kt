package com.jimnasio.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jimnasio.app.domain.model.DatosRegistro
import com.jimnasio.app.domain.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Estado del login/registro. Debe ser [StateFlow] para que Compose se
 * recomponga cuando cambia `cargando` y pueda mostrar el indicador circular.
 */
open class LoginViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _modoRegistro = MutableStateFlow(false)
    val modoRegistro: StateFlow<Boolean> = _modoRegistro.asStateFlow()

    private val _cargando = MutableStateFlow(false)
    val cargando: StateFlow<Boolean> = _cargando.asStateFlow()

    private val _autenticado = MutableStateFlow(false)
    val autenticado: StateFlow<Boolean> = _autenticado.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    fun setModoRegistro(registro: Boolean) {
        _modoRegistro.value = registro
        _error.value = null
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _cargando.value = true
            _error.value = null
            try {
                authRepository.iniciarSesion(email, password)
                _autenticado.value = true
            } catch (e: Exception) {
                _error.value = e.message ?: "Error desconocido"
            } finally {
                _cargando.value = false
            }
        }
    }

    fun registrar(datos: DatosRegistro) {
        viewModelScope.launch {
            _cargando.value = true
            _error.value = null
            try {
                authRepository.registrar(datos)
                _autenticado.value = true
            } catch (e: Exception) {
                _error.value = e.message ?: "Error desconocido"
            } finally {
                _cargando.value = false
            }
        }
    }

    fun cerrarSesion() {
        viewModelScope.launch {
            authRepository.cerrarSesion()
            _autenticado.value = false
        }
    }

    fun limpiarError() {
        _error.value = null
    }
}
