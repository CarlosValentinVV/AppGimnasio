package com.jimnasio.app.data.repository

import com.jimnasio.app.data.remote.SupabaseClient
import com.jimnasio.app.data.remote.api.SupabaseApi
import com.jimnasio.app.data.remote.dto.ClaseDto
import com.jimnasio.app.data.remote.dto.EntrenadorDto
import com.jimnasio.app.domain.model.ClaseGym
import com.jimnasio.app.domain.repository.ClasesRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ClasesRepositoryImpl : ClasesRepository {

    private val api: SupabaseApi = SupabaseClient.api

    override suspend fun listarClases(categoria: String?): List<ClaseGym> {
        return withContext(Dispatchers.IO) {
            // RLS ya limita `activa`; el filtro de categoría es opcional y
            // usa la sintaxis de PostgREST (`categoria=eq.fuerza`).
            val filtroCategoria = when (categoria) {
                null, "todas" -> null
                else -> "eq.$categoria"
            }
            val response = api.getClases("eq.true", filtroCategoria, "orden.asc")

            if (!response.isSuccessful || response.body() == null) {
                emptyList()
            } else {
                val clasesDto = response.body()!!
                val entrenadoresResponse = api.getEntrenadores("eq.true")
                val entrenadoresMap: Map<String, EntrenadorDto> = if (
                    entrenadoresResponse.isSuccessful && entrenadoresResponse.body() != null
                ) {
                    entrenadoresResponse.body()!!.associateBy { it.id }
                } else {
                    emptyMap()
                }

                clasesDto.map { dto ->
                    val entrenadorId = dto.entrenador_id
                    val entrenador = if (entrenadorId != null) entrenadoresMap[entrenadorId]?.nombre ?: "" else ""
                    ClaseGym(
                        id = dto.id,
                        nombre = dto.nombre,
                        categoria = dto.categoria,
                        duracion = "${dto.duracion_min} min",
                        intensidad = dto.intensidad,
                        entrenador = entrenador,
                        descripcion = dto.descripcion ?: "",
                        etiqueta = dto.etiqueta ?: "",
                        horario = "",
                        plazas = 0
                    )
                }
            }
        }
    }
}
