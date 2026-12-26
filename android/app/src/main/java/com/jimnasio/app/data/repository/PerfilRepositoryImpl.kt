package com.jimnasio.app.data.repository

import android.content.Context
import com.jimnasio.app.data.remote.SupabaseClient
import com.jimnasio.app.data.remote.api.SupabaseApi
import com.jimnasio.app.data.remote.dto.AsistenciaSemanalDto
import com.jimnasio.app.data.remote.dto.LogroUsuarioDto
import com.jimnasio.app.data.remote.dto.ObjetivoMensualDto
import com.jimnasio.app.data.remote.dto.PerfilDto
import com.jimnasio.app.data.remote.dto.VisitaDto
import com.jimnasio.app.domain.model.*
import com.jimnasio.app.domain.repository.AuthRepository
import com.jimnasio.app.domain.repository.PerfilRepository
import android.util.Log
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.Response
import java.util.Calendar

/**
 * Repositorio del perfil sobre las vistas de Supabase.
 *
 * Las vistas usan `security_invoker`, por lo que RLS devuelve solo las filas
 * del usuario autenticado. Se filtra además por el UUID de Auth, que es la
 * clave de `public.perfiles`; el correo no sirve como identificador.
 */
class PerfilRepositoryImpl(
    private val context: Context,
    private val authRepository: AuthRepository
) : PerfilRepository {

    private val api: SupabaseApi = SupabaseClient.api

    private suspend fun accessToken(): String {
        val token = authRepository.accessTokenVigente()
            ?: throw IllegalStateException("No hay sesión activa")
        return "Bearer $token"
    }

    override suspend fun cargarPerfil(sesion: UsuarioPublico?): PantallaUsuarioData {
        return withContext(Dispatchers.IO) {
            if (sesion == null) return@withContext construirDatosEjemplo()

            val datosBase = construirDatosDesdeSesion(sesion)
            val token = try {
                accessToken()
            } catch (e: Exception) {
                return@withContext datosBase
            }
            val usuarioId = authRepository.usuarioIdVigente()
            if (usuarioId.isNullOrBlank()) return@withContext datosBase

            val filtroUsuario = "eq.$usuarioId"
            val ahora = Calendar.getInstance()
            val anio = ahora.get(Calendar.YEAR)
            val mes = ahora.get(Calendar.MONTH) + 1

            // Cada consulta conserva su propio respaldo: un fallo en visitas
            // no debe borrar las estadísticas ya obtenidas.
            val perfiles = consultar { api.getPerfilCompleto(token, filtroUsuario, 1) }
            val asistencias =
                consultar { api.getAsistenciaSemanal(token, filtroUsuario, "dia.asc") }
            val visitas =
                consultar { api.getVisitas(token, filtroUsuario, "entrada_at.desc", 4) }
            val logros = consultar { api.getLogrosUsuario(token, filtroUsuario, "orden.asc") }
            val objetivos =
                consultar { api.getObjetivoMensual(token, filtroUsuario, "eq.$anio", "eq.$mes", 1) }

            var datos = datosBase
            perfiles.firstOrNull()?.let { perfil ->
                val meta = objetivos.firstOrNull()?.meta_dias ?: datos.objetivoMensual.meta
                datos = mapPerfilDto(perfil, sesion, meta)
            }
            if (asistencias.isNotEmpty()) {
                datos = datos.copy(asistenciasSemana = mapAsistencias(asistencias))
            }
            if (visitas.isNotEmpty()) {
                datos = datos.copy(visitasRecientes = mapVisitas(visitas))
            }
            if (logros.isNotEmpty()) {
                datos = datos.copy(logros = mapLogros(logros))
            }
            datos
        }
    }

    /** Ejecuta una consulta de PostgREST y devuelve una lista vacía si falla. */
    private suspend fun <T> consultar(peticion: suspend () -> Response<List<T>>): List<T> {
        return try {
            val respuesta = peticion()
            if (respuesta.isSuccessful) {
                respuesta.body().orEmpty()
            } else {
                Log.w(TAG, "Consulta de perfil rechazada: HTTP ${respuesta.code()}")
                emptyList()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Consulta de perfil fallida", e)
            emptyList()
        }
    }

    private companion object {
        const val TAG = "PerfilRepository"
    }

    private fun mapPerfilDto(
        dto: PerfilDto,
        sesion: UsuarioPublico,
        metaDias: Int
    ): PantallaUsuarioData {
        val nombre = dto.nombre ?: sesion.nombre
        val usuario = UsuarioPerfil(
            nombre = nombre,
            fotoUrl = dto.foto_url ?: "",
            iniciales = dto.iniciales ?: calcularIniciales(nombre),
            plan = dto.plan_nombre ?: "Pase Básico",
            miembroDesde = dto.miembro_desde?.let { formatearFechaLarga(it) } ?: "Desconocido",
            nivel = dto.nivel?.let { "Atleta Nivel $it" } ?: "Atleta Nivel 1",
            puntosNivel = dto.puntos_nivel ?: 0,
            puntosSiguienteNivel = dto.puntos_siguiente_nivel ?: 200,
            ciudad = dto.ciudad ?: "Madrid"
        )

        val horas = dto.horas_totales?.toString()?.toDoubleOrNull() ?: 0.0
        val horasTexto = if (horas % 1.0 == 0.0) "${horas.toInt()} h" else "$horas h"
        val diasMes = dto.dias_mes ?: 0
        val estadisticas = listOf(
            EstadisticaUsuario(
                "dias-totales", "calendar", (dto.dias_totales ?: 0).toString(),
                "Días entrenados", "Desde que eres miembro"
            ),
            EstadisticaUsuario(
                "dias-mes", "target", diasMes.toString(),
                "Días este mes", "Objetivo mensual: $metaDias días"
            ),
            EstadisticaUsuario(
                "racha", "flame", (dto.racha_actual ?: 0).toString(),
                "Racha actual", "Tu mejor racha: ${dto.mejor_racha ?: 0} días"
            ),
            EstadisticaUsuario(
                "horas", "clock", horasTexto,
                "Horas entrenadas", "Tiempo total registrado en el gimnasio"
            )
        )

        val datosPersonales = listOf(
            DatoPersonal("user", "Nombre completo", nombre),
            DatoPersonal("mail", "Email", dto.email ?: sesion.email),
            DatoPersonal("phone", "Teléfono", dto.telefono ?: "—"),
            DatoPersonal(
                "cake", "Fecha de nacimiento",
                dto.fecha_nacimiento?.let { formatearFechaLarga(it) } ?: "—"
            ),
            DatoPersonal("ruler", "Altura", dto.altura_cm?.let { "$it cm" } ?: "—"),
            DatoPersonal("weight", "Peso", dto.peso_kg?.toString()?.let { "$it kg" } ?: "—"),
            DatoPersonal("target", "Objetivo", dto.objetivo ?: "—")
        )

        val membresia = Membresia(
            proximaRenovacion = dto.proxima_renovacion?.let { formatearFechaLarga(it) } ?: "—",
            estadoCuota = if (dto.estado_cuota == "al_dia") "Al día" else "Pendiente"
        )

        return PantallaUsuarioData(
            usuario = usuario,
            estadisticas = estadisticas,
            asistenciasSemana = emptyList(),
            objetivoMensual = ObjetivoMensual(diasMes = diasMes, meta = metaDias),
            visitasRecientes = emptyList(),
            logros = emptyList(),
            datosPersonales = datosPersonales,
            membresia = membresia
        )
    }

    private fun mapAsistencias(dtos: List<AsistenciaSemanalDto>): List<AsistenciaDia> =
        dtos.map { dto ->
            AsistenciaDia(
                dia = diaSemanaCompleto(dto.dia_semana),
                visitas = dto.visitas ?: 0
            )
        }

    private fun mapVisitas(dtos: List<VisitaDto>): List<VisitaReciente> =
        dtos.map { dto ->
            VisitaReciente(
                fecha = dto.fecha?.let { formatearFechaCorta(it) } ?: "—",
                diaSemana = dto.fecha?.let { diaSemanaDeFecha(it) } ?: "",
                horaEntrada = dto.hora_entrada ?: "",
                duracion = duracionLegible(dto.duracion_min),
                zona = dto.zona ?: dto.clase ?: dto.origen ?: "—"
            )
        }

    private fun mapLogros(dtos: List<LogroUsuarioDto>): List<Logro> =
        dtos.map { dto ->
            Logro(
                id = dto.logro_id ?: dto.codigo ?: "",
                titulo = dto.titulo ?: "",
                descripcion = dto.descripcion ?: "",
                icono = iconoLogro(dto.icono),
                conseguido = dto.conseguido ?: false
            )
        }

    private fun iconoLogro(icono: String?): String {
        val permitidos = setOf("dumbbell", "flame", "clock", "trophy", "target", "star")
        return if (icono in permitidos) icono!! else "star"
    }

    private fun duracionLegible(minutos: Int?): String {
        if (minutos == null || minutos <= 0) return "—"
        if (minutos < 60) return "${minutos}m"
        val horas = minutos / 60
        val resto = minutos % 60
        return if (resto == 0) "${horas}h" else "${horas}h ${resto}m"
    }

    private fun diaSemanaCompleto(corto: String?): String = when (corto) {
        "Lun" -> "Lunes"
        "Mar" -> "Martes"
        "Mié" -> "Miércoles"
        "Jue" -> "Jueves"
        "Vie" -> "Viernes"
        "Sáb" -> "Sábado"
        "Dom" -> "Domingo"
        else -> corto ?: ""
    }

    private fun diaSemanaDeFecha(fechaISO: String): String {
        val partes = fechaISO.split("-")
        if (partes.size != 3) return ""
        val anio = partes[0].toIntOrNull() ?: return ""
        val mes = partes[1].toIntOrNull() ?: return ""
        val dia = partes[2].substringBefore("T").toIntOrNull() ?: return ""
        val calendario = Calendar.getInstance()
        calendario.set(anio, mes - 1, dia)
        return when (calendario.get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> "Lunes"
            Calendar.TUESDAY -> "Martes"
            Calendar.WEDNESDAY -> "Miércoles"
            Calendar.THURSDAY -> "Jueves"
            Calendar.FRIDAY -> "Viernes"
            Calendar.SATURDAY -> "Sábado"
            Calendar.SUNDAY -> "Domingo"
            else -> ""
        }
    }

    private fun formatearFechaCorta(fechaISO: String): String {
        val partes = fechaISO.split("-")
        if (partes.size != 3) return fechaISO
        val meses = listOf(
            "ene", "feb", "mar", "abr", "may", "jun",
            "jul", "ago", "sep", "oct", "nov", "dic"
        )
        val mes = partes[1].toIntOrNull() ?: return fechaISO
        val dia = partes[2].substringBefore("T")
        return "$dia ${meses.getOrNull(mes - 1) ?: ""}".trim()
    }

    private fun construirDatosDesdeSesion(sesion: UsuarioPublico): PantallaUsuarioData {
        val usuario = UsuarioPerfil(
            nombre = sesion.nombre,
            fotoUrl = "",
            iniciales = calcularIniciales(sesion.nombre),
            plan = "Pase Básico",
            miembroDesde = "Desconocido",
            nivel = "Atleta Nivel 1",
            puntosNivel = 0,
            puntosSiguienteNivel = 200,
            ciudad = "Madrid"
        )

        val estadisticas = listOf(
            EstadisticaUsuario("dias-totales", "calendar", "0", "Días entrenados", "Desde que eres miembro"),
            EstadisticaUsuario("dias-mes", "target", "0", "Días este mes", "Objetivo mensual: 0 días"),
            EstadisticaUsuario("racha", "flame", "0", "Racha actual", "Tu mejor racha: 0 días"),
            EstadisticaUsuario("horas", "clock", "0 h", "Horas entrenadas", "Tiempo total registrado en el gimnasio")
        )

        val datosPersonales = listOf(
            DatoPersonal("user", "Nombre completo", sesion.nombre),
            DatoPersonal("mail", "Email", sesion.email),
            DatoPersonal("phone", "Teléfono", "—"),
            DatoPersonal(
                "cake", "Fecha de nacimiento",
                sesion.fechaNacimiento.takeIf { it.isNotEmpty() }?.let { formatearFechaLarga(it) } ?: "—"
            ),
            DatoPersonal("ruler", "Altura", "—"),
            DatoPersonal("weight", "Peso", "—"),
            DatoPersonal("target", "Objetivo", "—")
        )

        return PantallaUsuarioData(
            usuario = usuario,
            estadisticas = estadisticas,
            asistenciasSemana = emptyList(),
            objetivoMensual = ObjetivoMensual(diasMes = 0, meta = 20),
            visitasRecientes = emptyList(),
            logros = emptyList(),
            datosPersonales = datosPersonales,
            membresia = Membresia(proximaRenovacion = "—", estadoCuota = "Pendiente")
        )
    }

    private fun construirDatosEjemplo(): PantallaUsuarioData {
        val usuario = UsuarioPerfil(
            nombre = "Visitante",
            fotoUrl = "",
            iniciales = "VV",
            plan = "Pase Básico",
            miembroDesde = "Desconocido",
            nivel = "Atleta Nivel 1",
            puntosNivel = 0,
            puntosSiguienteNivel = 200,
            ciudad = "Madrid"
        )

        val estadisticas = listOf(
            EstadisticaUsuario("dias-totales", "calendar", "0", "Días entrenados", "Desde que eres miembro"),
            EstadisticaUsuario("dias-mes", "target", "0", "Días este mes", "Objetivo mensual: 0 días"),
            EstadisticaUsuario("racha", "flame", "0", "Racha actual", "Tu mejor racha: 0 días"),
            EstadisticaUsuario("horas", "clock", "0 h", "Horas entrenadas", "Tiempo total registrado en el gimnasio")
        )

        val datosPersonales = listOf(
            DatoPersonal("user", "Nombre completo", "Visitante"),
            DatoPersonal("mail", "Email", "—"),
            DatoPersonal("phone", "Teléfono", "—"),
            DatoPersonal("cake", "Fecha de nacimiento", "—"),
            DatoPersonal("ruler", "Altura", "—"),
            DatoPersonal("weight", "Peso", "—"),
            DatoPersonal("target", "Objetivo", "—")
        )

        return PantallaUsuarioData(
            usuario = usuario,
            estadisticas = estadisticas,
            asistenciasSemana = emptyList(),
            objetivoMensual = ObjetivoMensual(diasMes = 0, meta = 20),
            visitasRecientes = emptyList(),
            logros = emptyList(),
            datosPersonales = datosPersonales,
            membresia = Membresia(proximaRenovacion = "—", estadoCuota = "Pendiente")
        )
    }

    private fun calcularIniciales(nombre: String): String {
        val palabras = nombre.trim().split(" ").filter { it.isNotEmpty() }
        return if (palabras.isEmpty()) ""
        else if (palabras.size == 1) palabras[0].first().uppercase().toString()
        else "${palabras[0].first()}${palabras[1].first()}".uppercase()
    }

    private fun formatearFechaLarga(fechaISO: String): String {
        val partes = fechaISO.split("-")
        if (partes.size != 3) return fechaISO
        val mes = partes[1].toIntOrNull() ?: return fechaISO
        val nombresMes = listOf(
            "enero", "febrero", "marzo", "abril", "mayo", "junio",
            "julio", "agosto", "septiembre", "octubre", "noviembre", "diciembre"
        )
        val dia = partes[2].substringBefore("T").toIntOrNull() ?: return fechaISO
        return "$dia de ${nombresMes.getOrNull(mes - 1) ?: return fechaISO} de ${partes[0]}"
    }
}
