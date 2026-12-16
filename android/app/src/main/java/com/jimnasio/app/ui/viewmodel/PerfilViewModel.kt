package com.jimnasio.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jimnasio.app.domain.model.PantallaUsuarioData
import com.jimnasio.app.domain.model.UsuarioPublico
import com.jimnasio.app.domain.repository.PerfilRepository
import kotlinx.coroutines.launch

open class PerfilViewModel(
    private val perfilRepository: PerfilRepository
) : ViewModel() {

    private var _cargando = false
    val cargando: Boolean
        get() = _cargando

    private var _datos: PantallaUsuarioData? = null
    val datos: PantallaUsuarioData?
        get() = _datos

    private var _error: String? = null
    val error: String?
        get() = _error

    fun cargarPerfil(sesion: UsuarioPublico?) {
        viewModelScope.launch {
            _cargando = true
            _error = null
            try {
                _datos = perfilRepository.cargarPerfil(sesion)
            } catch (e: Exception) {
                _error = e.message ?: "Error desconocido"
            } finally {
                _cargando = false
            }
        }
    }

    fun limpiarError() {
        _error = null
    }
}
