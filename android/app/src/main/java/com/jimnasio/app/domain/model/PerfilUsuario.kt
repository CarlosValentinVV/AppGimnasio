package com.jimnasio.app.domain.model

/**
 * Datos públicos del usuario mostrados en la cabecera del perfil.
 */
data class UsuarioPerfil(
    val nombre: String,
    val fotoUrl: String,
    val iniciales: String,
    val plan: String,
    val miembroDesde: String,
    val nivel: String,
    val puntosNivel: Int,
    val puntosSiguienteNivel: Int,
    val ciudad: String
)

/**
 * Tarjeta de estadística del resumen del perfil.
 */
data class EstadisticaUsuario(
    val id: String,
    val icono: String,
    val valor: String,
    val etiqueta: String,
    val detalle: String
)

/**
 * Asistencias registradas en un día concreto de la semana.
 */
data class AsistenciaDia(
    val dia: String,
    val visitas: Int
)

/**
 * Visita reciente mostrada en el historial del usuario.
 */
data class VisitaReciente(
    val fecha: String,
    val diaSemana: String,
    val horaEntrada: String,
    val duracion: String,
    val zona: String
)

/**
 * Logro o medalla del sistema de gamificación.
 */
data class Logro(
    val id: String,
    val titulo: String,
    val descripcion: String,
    val icono: String,
    val conseguido: Boolean
)

/**
 * Dato personal o de contacto del usuario.
 */
data class DatoPersonal(
    val icono: String,
    val etiqueta: String,
    val valor: String
)

/**
 * Información de la membresía del usuario.
 */
data class Membresia(
    val proximaRenovacion: String,
    val estadoCuota: String
)

/**
 * Progreso del objetivo mensual de visitas.
 */
data class ObjetivoMensual(
    val diasMes: Int,
    val meta: Int
)

/**
 * Conjunto completo de datos de la pantalla de perfil.
 */
data class PantallaUsuarioData(
    val usuario: UsuarioPerfil,
    val estadisticas: List<EstadisticaUsuario>,
    val asistenciasSemana: List<AsistenciaDia>,
    val objetivoMensual: ObjetivoMensual,
    val visitasRecientes: List<VisitaReciente>,
    val logros: List<Logro>,
    val datosPersonales: List<DatoPersonal>,
    val membresia: Membresia
)

/**
 * Clase dirigida ofrecida por el gimnasio.
 */
data class ClaseGym(
    val id: String,
    val nombre: String,
    val categoria: String,
    val duracion: String,
    val intensidad: String,
    val entrenador: String,
    val descripcion: String,
    val etiqueta: String,
    val horario: String,
    val plazas: Int
)

/**
 * Plan de membresía disponible en la aplicación.
 */
data class PlanMembresia(
    val nombre: String,
    val subtitulo: String,
    val mensual: String,
    val anual: String,
    val features: List<String>,
    val inactives: List<String>,
    val popular: Boolean
)
