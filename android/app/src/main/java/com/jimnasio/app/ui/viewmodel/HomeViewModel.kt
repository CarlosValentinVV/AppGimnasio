package com.jimnasio.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jimnasio.app.domain.model.ClaseGym
import com.jimnasio.app.domain.repository.AuthRepository
import com.jimnasio.app.domain.repository.ClasesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Estado de la home. Se expone como [StateFlow] para que Compose se recomponga
 * cuando llegan las clases de Supabase; con propiedades normales la lista se
 * quedaba vacía aunque la petición terminara bien.
 */
open class HomeViewModel(
    private val clasesRepository: ClasesRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _cargando = MutableStateFlow(false)
    val cargando: StateFlow<Boolean> = _cargando.asStateFlow()

    private val _clases = MutableStateFlow<List<ClaseGym>>(emptyList())
    val clases: StateFlow<List<ClaseGym>> = _clases.asStateFlow()

    private val _categoriaSeleccionada = MutableStateFlow("todas")
    val categoriaSeleccionada: StateFlow<String> = _categoriaSeleccionada.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    init {
        // Antes nadie pedía las clases al abrir la pantalla.
        cargarClases()
    }

    fun setCategoria(categoria: String) {
        _categoriaSeleccionada.value = categoria
        cargarClases()
    }

    fun cargarClases() {
        viewModelScope.launch {
            _cargando.value = true
            _error.value = null
            try {
                _clases.value = clasesRepository.listarClases(_categoriaSeleccionada.value)
            } catch (e: Exception) {
                _error.value = e.message ?: "No se han podido cargar las clases."
            } finally {
                _cargando.value = false
            }
        }
    }

    fun cerrarSesion(alTerminar: () -> Unit) {
        viewModelScope.launch {
            authRepository.cerrarSesion()
            alTerminar()
        }
    }
}
