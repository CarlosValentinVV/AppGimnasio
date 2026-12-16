package com.jimnasio.app.data.remote.dto

data class EstadisticaDto(
    val etiqueta: String,
    val valor: String
)

data class CaracteristicaDto(
    val icono: String,
    val titulo: String,
    val descripcion: String
)

data class EntrenadorDto(
    val id: String,
    val nombre: String
)

data class ClaseDto(
    val id: String,
    val nombre: String,
    val categoria: String,
    val duracion_min: Int,
    val intensidad: String,
    val descripcion: String?,
    val etiqueta: String?,
    val entrenador_id: String?
)

data class PlanDto(
    val id: String,
    val nombre: String,
    val subtitulo: String?,
    val precio_mensual: Any?,
    val precio_anual: Any?,
    val precio_anual_mensual: Any?,
    val popular: Boolean
)

data class PlanCaracteristicaDto(
    val plan_id: String,
    val texto: String,
    val incluida: Boolean
)

data class TestimonioDto(
    val nombre: String,
    val rol: String?,
    val avatar: String?,
    val texto: String,
    val logro: String?,
    val rating: Int
)

data class FaqDto(
    val pregunta: String,
    val respuesta: String
)
