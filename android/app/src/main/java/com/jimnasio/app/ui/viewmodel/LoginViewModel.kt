package com.jimnasio.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jimnasio.app.domain.model.DatosRegistro
import com.jimnasio.app.domain.repository.AuthRepository
import kotlinx.coroutines.launch

open class LoginViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private var _modoRegistro = false
    val modoRegistro: Boolean
        get() = _modoRegistro

    private var _cargando = false
    val cargando: Boolean
        get() = _cargando

    private var _autenticado = false
    val autenticado: Boolean
        get() = _autenticado

    private var _error: String? = null
    val error: String?
        get() = _error

    fun setModoRegistro(registro: Boolean) {
        _modoRegistro = registro
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _cargando = true
            _error = null
            try {
                authRepository.iniciarSesion(email, password)
                _autenticado = true
            } catch (e: Exception) {
                _error = e.message ?: "Error desconocido"
            } finally {
                _cargando = false
            }
        }
    }

    fun registrar(datos: DatosRegistro) {
        viewModelScope.launch {
            _cargando = true
            _error = null
            try {
                authRepository.registrar(datos)
                _autenticado = true
            } catch (e: Exception) {
                _error = e.message ?: "Error desconocido"
            } finally {
                _cargando = false
            }
        }
    }

    fun cerrarSesion() {
        viewModelScope.launch {
            authRepository.cerrarSesion()
            _autenticado = false
        }
    }

    fun limpiarError() {
        _error = null
    }
}
