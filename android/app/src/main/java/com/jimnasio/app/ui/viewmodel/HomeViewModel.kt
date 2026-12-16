package com.jimnasio.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jimnasio.app.domain.model.ClaseGym
import com.jimnasio.app.domain.repository.ClasesRepository
import kotlinx.coroutines.launch

open class HomeViewModel(
    private val clasesRepository: ClasesRepository
) : ViewModel() {

    private var _cargando = false
    val cargando: Boolean
        get() = _cargando

    private var _clases: List<ClaseGym> = emptyList()
    val clases: List<ClaseGym>
        get() = _clases

    private var _categoriaSeleccionada = "todas"
    val categoriaSeleccionada: String
        get() = _categoriaSeleccionada

    private var _error: String? = null
    val error: String?
        get() = _error

    fun setCategoria(categoria: String) {
        _categoriaSeleccionada = categoria
        cargarClases()
    }

    private fun cargarClases() {
        viewModelScope.launch {
            _cargando = true
            _error = null
            try {
                _clases = clasesRepository.listarClases(categoriaSeleccionada)
            } catch (e: Exception) {
                _error = e.message
            } finally {
                _cargando = false
            }
        }
    }

    init {
        cargarClases()
    }
}
