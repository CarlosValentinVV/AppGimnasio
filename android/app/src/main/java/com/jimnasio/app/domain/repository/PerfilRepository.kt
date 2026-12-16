package com.jimnasio.app.domain.repository

import com.jimnasio.app.domain.model.PantallaUsuarioData
import com.jimnasio.app.domain.model.UsuarioPublico

/**
 * Contrato del repositorio de perfil de usuario.
 */
interface PerfilRepository {
    /** Obtiene los datos completos del perfil del usuario autenticado. */
    suspend fun cargarPerfil(sesion: UsuarioPublico?): PantallaUsuarioData
}
