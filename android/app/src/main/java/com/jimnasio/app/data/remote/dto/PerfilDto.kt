package com.jimnasio.app.data.remote.dto

data class PerfilDto(
    val id: String?,
    val nombre: String?,
    val email: String?,
    val fecha_nacimiento: String?,
    val telefono: String?,
    val ciudad: String?,
    val foto_url: String?,
    val altura_cm: Int?,
    val peso_kg: Any?,
    val objetivo: String?,
    val nivel: Int?,
    val puntos_nivel: Int?,
    val puntos_siguiente_nivel: Int?,
    val miembro_desde: String?,
    val iniciales: String?,
    val dias_totales: Int?,
    val dias_mes: Int?,
    val visitas_mes: Int?,
    val visitas_totales: Int?,
    val racha_actual: Int?,
    val mejor_racha: Int?,
    val minutos_totales: Any?,
    val horas_totales: Any?,
    val plan_nombre: String?,
    val proxima_renovacion: String?,
    val estado_cuota: String?
)

data class AsistenciaSemanalDto(
    val usuario_id: String?,
    val dia: String?,
    val dia_semana: String?,
    val visitas: Int?
)

data class VisitaDto(
    val id: String?,
    val usuario_id: String?,
    val entrada_at: String?,
    val salida_at: String?,
    val duracion_min: Int?,
    val origen: String?,
    val notas: String?,
    val zona: String?,
    val clase: String?,
    val fecha: String?,
    val hora_entrada: String?,
    val hora_salida: String?
)

data class LogroUsuarioDto(
    val usuario_id: String?,
    val logro_id: String?,
    val codigo: String?,
    val titulo: String?,
    val descripcion: String?,
    val icono: String?,
    val tipo: String?,
    val umbral: Int?,
    val orden: Int?,
    val progreso: Int?,
    val conseguido: Boolean?,
    val conseguido_at: String?
)

data class ObjetivoMensualDto(
    val id: String?,
    val usuario_id: String?,
    val anio: Int?,
    val mes: Int?,
    val meta_dias: Int?
)
