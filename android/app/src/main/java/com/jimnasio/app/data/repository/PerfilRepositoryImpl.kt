package com.jimnasio.app.data.repository

import android.content.Context
import com.jimnasio.app.data.remote.SupabaseClient
import com.jimnasio.app.data.remote.api.SupabaseApi
import com.jimnasio.app.data.remote.dto.PerfilDto
import com.jimnasio.app.domain.model.*
import com.jimnasio.app.domain.repository.AuthRepository
import com.jimnasio.app.domain.repository.PerfilRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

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

    override suspend fun cargarPerfil(sesion: com.jimnasio.app.domain.model.UsuarioPublico?): PantallaUsuarioData {
        return withContext(Dispatchers.IO) {
            val resultado = if (sesion == null) {
                construirDatosEjemplo()
            } else {
                val datosBase = construirDatosDesdeSesion(sesion)

                try {
                    val token = accessToken()
                    val perfilResponse = api.getPerfilCompleto(token, "eq.id.${obtenerUserId(sesion)}")
                    if (perfilResponse.isSuccessful && perfilResponse.body()?.isNotEmpty() == true) {
                        val perfil = perfilResponse.body()!!.first()
                        mapPerfilDto(perfil, sesion)
                    } else {
                        datosBase
                    }
                } catch (e: Exception) {
                    datosBase
                }
            }
            resultado
        }
    }

    private suspend fun obtenerUserId(sesion: com.jimnasio.app.domain.model.UsuarioPublico): String {
        return sesion.email
    }

    private suspend fun mapPerfilDto(dto: PerfilDto, sesion: com.jimnasio.app.domain.model.UsuarioPublico): PantallaUsuarioData {
        val usuario = UsuarioPerfil(
            nombre = dto.nombre ?: sesion.nombre,
            fotoUrl = dto.foto_url ?: "",
            iniciales = dto.iniciales ?: calcularIniciales(dto.nombre ?: sesion.nombre),
            plan = dto.plan_nombre ?: "Pase Básico",
            miembroDesde = dto.miembro_desde?.let { formatearFechaLarga(it) } ?: "Desconocido",
            nivel = dto.nivel?.let { "Atleta Nivel $it" } ?: "Atleta Nivel 1",
            puntosNivel = dto.puntos_nivel ?: 0,
            puntosSiguienteNivel = dto.puntos_siguiente_nivel ?: 200,
            ciudad = dto.ciudad ?: "Madrid"
        )

        val horasTotales = ((dto.horas_totales?.toString()?.toDoubleOrNull() ?: 0.0) * 1).toInt()
        val estadisticas = listOf(
            EstadisticaUsuario("dias-totales", "calendar", (dto.dias_totales ?: 0).toString(), "Días entrenados", "Desde que eres miembro"),
            EstadisticaUsuario("dias-mes", "target", (dto.dias_mes ?: 0).toString(), "Días este mes", "Objetivo mensual: ${dto.dias_mes ?: 0} días"),
            EstadisticaUsuario("racha", "flame", (dto.racha_actual ?: 0).toString(), "Racha actual", "Tu mejor racha: ${dto.mejor_racha ?: 0} días"),
            EstadisticaUsuario("horas", "clock", "$horasTotales h", "Horas entrenadas", "Tiempo total registrado en el gimnasio")
        )

        val objetivo = ObjetivoMensual(diasMes = dto.dias_mes ?: 0, meta = 20)

        val datosPersonales = listOf(
            DatoPersonal("user", "Nombre completo", dto.nombre ?: sesion.nombre),
            DatoPersonal("mail", "Email", dto.email ?: sesion.email),
            DatoPersonal("phone", "Teléfono", dto.telefono ?: "—"),
            DatoPersonal("cake", "Fecha de nacimiento", dto.fecha_nacimiento?.let { formatearFechaLarga(it) } ?: "—"),
            DatoPersonal("ruler", "Altura", dto.altura_cm?.let { "$it cm" } ?: "—"),
            DatoPersonal("weight", "Peso", dto.peso_kg?.toString()?.let { "$it kg" } ?: "—"),
            DatoPersonal("target", "Objetivo", dto.objetivo ?: "—")
        )

        val membresia = Membresia(
            proximaRenovacion = dto.proxima_renovacion?.let { formatearFechaLarga(it) } ?: "—",
            estadoCuota = when (dto.estado_cuota) {
                "al_dia" -> "Al día"
                else -> "Pendiente"
            }
        )

        return PantallaUsuarioData(
            usuario = usuario,
            estadisticas = estadisticas,
            asistenciasSemana = emptyList(),
            objetivoMensual = objetivo,
            visitasRecientes = emptyList(),
            logros = emptyList(),
            datosPersonales = datosPersonales,
            membresia = membresia
        )
    }

    private suspend fun construirDatosDesdeSesion(sesion: com.jimnasio.app.domain.model.UsuarioPublico): PantallaUsuarioData {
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
            EstadisticaUsuario("horas", "clock", "0h", "Horas entrenadas", "Tiempo total registrado en el gimnasio")
        )

        val objetivo = ObjetivoMensual(diasMes = 0, meta = 20)

        val datosPersonales = listOf(
            DatoPersonal("user", "Nombre completo", sesion.nombre),
            DatoPersonal("mail", "Email", sesion.email),
            DatoPersonal("phone", "Teléfono", "—"),
            DatoPersonal("cake", "Fecha de nacimiento", sesion.fechaNacimiento.takeIf { it.isNotEmpty() }?.let { formatearFechaLarga(it) } ?: "—"),
            DatoPersonal("ruler", "Altura", "—"),
            DatoPersonal("weight", "Peso", "—"),
            DatoPersonal("target", "Objetivo", "—")
        )

        val membresia = Membresia(proximaRenovacion = "—", estadoCuota = "Pendiente")

        return PantallaUsuarioData(
            usuario = usuario,
            estadisticas = estadisticas,
            asistenciasSemana = emptyList(),
            objetivoMensual = objetivo,
            visitasRecientes = emptyList(),
            logros = emptyList(),
            datosPersonales = datosPersonales,
            membresia = membresia
        )
    }

    private suspend fun construirDatosEjemplo(): PantallaUsuarioData {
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
            EstadisticaUsuario("horas", "clock", "0h", "Horas entrenadas", "Tiempo total registrado en el gimnasio")
        )

        val objetivo = ObjetivoMensual(diasMes = 0, meta = 20)

        val datosPersonales = listOf(
            DatoPersonal("user", "Nombre completo", "Visitante"),
            DatoPersonal("mail", "Email", "—"),
            DatoPersonal("phone", "Teléfono", "—"),
            DatoPersonal("cake", "Fecha de nacimiento", "—"),
            DatoPersonal("ruler", "Altura", "—"),
            DatoPersonal("weight", "Peso", "—"),
            DatoPersonal("target", "Objetivo", "—")
        )

        val membresia = Membresia(proximaRenovacion = "—", estadoCuota = "Pendiente")

        return PantallaUsuarioData(
            usuario = usuario,
            estadisticas = estadisticas,
            asistenciasSemana = emptyList(),
            objetivoMensual = objetivo,
            visitasRecientes = emptyList(),
            logros = emptyList(),
            datosPersonales = datosPersonales,
            membresia = membresia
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
        val nombresMes = listOf("enero", "febrero", "marzo", "abril", "mayo", "junio",
            "julio", "agosto", "septiembre", "octubre", "noviembre", "diciembre")
        return "${partes[2].toInt()} de ${nombresMes[mes - 1]} de ${partes[0]}"
    }
}
