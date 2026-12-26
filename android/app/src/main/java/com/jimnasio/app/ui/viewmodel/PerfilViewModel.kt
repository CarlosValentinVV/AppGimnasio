package com.jimnasio.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jimnasio.app.domain.model.PantallaUsuarioData
import com.jimnasio.app.domain.repository.AuthRepository
import com.jimnasio.app.domain.repository.PerfilRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Estado del perfil expuesto como [StateFlow] para que Compose lo observe.
 * El perfil se carga al crear el ViewModel con la sesión activa de Supabase.
 */
open class PerfilViewModel(
    private val perfilRepository: PerfilRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _cargando = MutableStateFlow(false)
    val cargando: StateFlow<Boolean> = _cargando.asStateFlow()

    private val _datos = MutableStateFlow<PantallaUsuarioData?>(null)
    val datos: StateFlow<PantallaUsuarioData?> = _datos.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    init {
        cargarPerfil()
    }

    fun cargarPerfil() {
        viewModelScope.launch {
            _cargando.value = true
            _error.value = null
            try {
                val sesion = authRepository.usuarioActual()
                _datos.value = perfilRepository.cargarPerfil(sesion)
            } catch (e: Exception) {
                _error.value = e.message ?: "No se ha podido cargar el perfil."
            } finally {
                _cargando.value = false
            }
        }
    }

    fun limpiarError() {
        _error.value = null
    }
}
