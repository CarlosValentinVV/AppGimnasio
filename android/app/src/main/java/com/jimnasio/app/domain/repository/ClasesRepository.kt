package com.jimnasio.app.domain.repository

import com.jimnasio.app.domain.model.ClaseGym

/**
 * Contrato del repositorio de clases dirigidas.
 */
interface ClasesRepository {
    /** Obtiene el catálogo de clases, opcionalmente filtrado por categoría. */
    suspend fun listarClases(categoria: String?): List<ClaseGym>
}
