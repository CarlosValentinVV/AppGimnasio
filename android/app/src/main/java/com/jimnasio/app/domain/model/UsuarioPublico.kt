package com.jimnasio.app.domain.model

/**
 * Datos públicos del usuario que la aplicación puede mostrar.
 * Nunca incluye contraseñas ni tokens.
 */
data class UsuarioPublico(
    val nombre: String,
    val email: String,
    val fechaNacimiento: String = ""
)

/**
 * Datos que introduce la persona en el formulario de registro.
 */
data class DatosRegistro(
    val nombre: String,
    val email: String,
    val fechaNacimiento: String,
    val password: String
)

/**
 * Códigos internos de error que puede emitir el servicio de autenticación.
 */
object CodigoErrorAutenticacion {
    const val EMAIL_YA_REGISTRADO = "EMAIL_YA_REGISTRADO"
    const val CREDENCIALES_INVALIDAS = "CREDENCIALES_INVALIDAS"
    const val ENTORNO_NO_SEGURO = "ENTORNO_NO_SEGURO"
    const val CORREO_NO_CONFIRMADO = "CORREO_NO_CONFIRMADO"
    const val ERROR_SERVIDOR = "ERROR_SERVIDOR"
    const val ERROR_RED = "ERROR_RED"
}

/**
 * Error de autenticación con un mensaje pensado para mostrarse en pantalla.
 */
class ErrorAutenticacion(
    val codigo: String,
    val mensaje: String
) : Exception(mensaje)
