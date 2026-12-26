package com.jimnasio.app.domain.repository

import com.jimnasio.app.domain.model.DatosRegistro
import com.jimnasio.app.domain.model.ErrorAutenticacion
import com.jimnasio.app.domain.model.UsuarioPublico
import kotlinx.coroutines.flow.Flow

/**
 * Contrato del repositorio de autenticación.
 * La implementación concreta decide si usa Supabase, una API REST o local storage.
 */
interface AuthRepository {
    /** Sesión activa como flujo reactivo. */
    val sesion: Flow<UsuarioPublico?>

    /** Crea una cuenta nueva, abre su sesión y devuelve sus datos públicos. */
    suspend fun registrar(datos: DatosRegistro): UsuarioPublico

    /** Comprueba las credenciales, abre la sesión y devuelve el usuario. */
    suspend fun iniciarSesion(email: String, password: String): UsuarioPublico

    /** Cierra la sesión activa, si existe. */
    suspend fun cerrarSesion()

    /** Devuelve el usuario de la sesión activa o null si no hay sesión. */
    suspend fun usuarioActual(): UsuarioPublico?

    /** Token de acceso vigente para peticiones autenticadas a Supabase. */
    suspend fun accessTokenVigente(): String?

    /** Identificador UUID del usuario de Auth, clave de `public.perfiles`. */
    suspend fun usuarioIdVigente(): String?
}
