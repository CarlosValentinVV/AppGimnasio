package com.jimnasio.app.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.jimnasio.app.data.remote.SupabaseClient
import com.jimnasio.app.data.remote.api.SupabaseApi
import com.jimnasio.app.data.remote.dto.AuthResponse
import com.jimnasio.app.data.remote.dto.SignUpData
import com.jimnasio.app.data.remote.dto.SignUpRequest
import com.jimnasio.app.data.remote.dto.SignInRequest
import com.jimnasio.app.domain.model.CodigoErrorAutenticacion
import com.jimnasio.app.domain.model.DatosRegistro
import com.jimnasio.app.domain.model.ErrorAutenticacion
import com.jimnasio.app.domain.model.UsuarioPublico
import com.jimnasio.app.domain.repository.AuthRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import retrofit2.Response
import java.io.IOException

const val PREF_SESSION = "appgimnasio_session"
const val PREF_ACCESS_TOKEN = "access_token"
const val PREF_USER_ID = "user_id"

class AuthRepositoryImpl(
    private val context: Context
) : AuthRepository {

    private val api: SupabaseApi = SupabaseClient.api
    private val prefs: SharedPreferences by lazy {
        context.getSharedPreferences(PREF_SESSION, Context.MODE_PRIVATE)
    }

    private val _sesion = MutableStateFlow<UsuarioPublico?>(null)
    override val sesion: Flow<UsuarioPublico?> = _sesion.asStateFlow()

    init {
        restaurarSesion()
    }

    private fun restaurarSesion() {
        prefs.getString(PREF_ACCESS_TOKEN, null) ?: return
        val email = prefs.getString("user_email", null) ?: return
        val nombre = prefs.getString("user_nombre", null) ?: "Usuario"
        val fechaNacimiento = prefs.getString("user_fecha_nacimiento", null) ?: ""
        _sesion.value = UsuarioPublico(nombre = nombre, email = email, fechaNacimiento = fechaNacimiento)
    }

    private fun guardarSesion(usuario: UsuarioPublico, accessToken: String, userId: String) {
        val editor = prefs.edit()
        editor.putString("user_email", usuario.email)
        editor.putString("user_nombre", usuario.nombre)
        editor.putString("user_fecha_nacimiento", usuario.fechaNacimiento)
        editor.putString(PREF_ACCESS_TOKEN, accessToken)
        editor.putString(PREF_USER_ID, userId)
        editor.apply()
        _sesion.value = usuario
    }

    private fun limpiarSesion() {
        prefs.edit().clear().apply()
        _sesion.value = null
    }

    override suspend fun registrar(datos: DatosRegistro): UsuarioPublico {
        return withContext(Dispatchers.IO) {
            val request = SignUpRequest(
                email = datos.email.trim(),
                password = datos.password,
                data = SignUpData(
                    nombre = datos.nombre.trim(),
                    fecha_nacimiento = datos.fechaNacimiento.trim(),
                    ciudad = "Madrid"
                )
            )
            val response: Response<AuthResponse> = try {
                api.signUp(request)
            } catch (e: IOException) {
                throw ErrorAutenticacion(
                    CodigoErrorAutenticacion.ERROR_RED,
                    "Sin conexión con Supabase. Revisa tu red e inténtalo de nuevo."
                )
            }

            if (!response.isSuccessful || response.body() == null) {
                val errorBody = response.errorBody()?.string() ?: "Error desconocido"
                throw ErrorAutenticacion(
                    CodigoErrorAutenticacion.ERROR_SERVIDOR,
                    "No se ha podido crear la cuenta. ($errorBody)"
                )
            }

            val body = response.body()!!
            val user = body.user ?: throw ErrorAutenticacion(
                CodigoErrorAutenticacion.ERROR_SERVIDOR,
                "No se ha podido crear la cuenta."
            )

            // `/auth/v1/signup` devuelve la sesión dentro de `session` cuando
            // el correo no exige confirmación; con confirmación no hay sesión.
            val accessToken = body.access_token ?: body.session?.access_token
            val userId = user.id ?: throw ErrorAutenticacion(
                CodigoErrorAutenticacion.ERROR_SERVIDOR,
                "No se ha podido crear la cuenta."
            )
            val email = user.email ?: datos.email
            val metadata = user.user_metadata ?: emptyMap()
            val nombreRaw = metadata["nombre"]?.toString()
            val nombre = nombreRaw
                ?.takeIf { it.isNotBlank() }
                ?: email.substringAfter('@')
            val fechaNacimiento = metadata["fecha_nacimiento"]?.toString() ?: ""

            val usuario = UsuarioPublico(
                nombre = nombre,
                email = email,
                fechaNacimiento = fechaNacimiento
            )

            if (accessToken == null) {
                throw ErrorAutenticacion(
                    CodigoErrorAutenticacion.CORREO_NO_CONFIRMADO,
                    "Hemos enviado un correo de confirmación. Confirma tu cuenta y vuelve a iniciar sesión."
                )
            }

            guardarSesion(usuario, accessToken, userId)
            usuario
        }
    }

    override suspend fun iniciarSesion(email: String, password: String): UsuarioPublico {
        return withContext(Dispatchers.IO) {
            val request = SignInRequest(email = email.trim(), password = password)
            val response: Response<AuthResponse> = try {
                api.signIn(request)
            } catch (e: IOException) {
                throw ErrorAutenticacion(
                    CodigoErrorAutenticacion.ERROR_RED,
                    "Sin conexión con Supabase. Revisa tu red e inténtalo de nuevo."
                )
            }

            if (!response.isSuccessful || response.body() == null) {
                val errorBody = response.errorBody()?.string() ?: ""
                throw when {
                    errorBody.contains("invalid login credentials", ignoreCase = true) ||
                        errorBody.contains("invalid_credentials", ignoreCase = true) ->
                        ErrorAutenticacion(
                            CodigoErrorAutenticacion.CREDENCIALES_INVALIDAS,
                            "Correo o contraseña incorrectos."
                        )
                    errorBody.contains("email not confirmed", ignoreCase = true) ||
                        errorBody.contains("email_not_confirmed", ignoreCase = true) ->
                        ErrorAutenticacion(
                            CodigoErrorAutenticacion.CORREO_NO_CONFIRMADO,
                            "Confirma tu correo electrónico antes de iniciar sesión."
                        )
                    else -> ErrorAutenticacion(
                        CodigoErrorAutenticacion.ERROR_SERVIDOR,
                        "No se ha podido iniciar sesión (HTTP ${response.code()}). Inténtalo de nuevo."
                    )
                }
            }

            val body = response.body()!!
            val user = body.user ?: throw ErrorAutenticacion(
                CodigoErrorAutenticacion.ERROR_SERVIDOR,
                "No se ha podido iniciar sesión."
            )

            // La respuesta de `/auth/v1/token` es la sesión misma: el token
            // viene en la raíz, no dentro de `session`.
            val accessToken = body.access_token ?: body.session?.access_token
                ?: throw ErrorAutenticacion(
                    CodigoErrorAutenticacion.ERROR_SERVIDOR,
                    "No se ha podido iniciar sesión."
                )
            val userId = user.id ?: throw ErrorAutenticacion(
                CodigoErrorAutenticacion.ERROR_SERVIDOR,
                "No se ha podido iniciar sesión."
            )
            val emailResuelto = user.email ?: email
            val metadata = user.user_metadata ?: emptyMap()
            val nombreRaw = metadata["nombre"]?.toString()
            val nombre = nombreRaw
                ?.takeIf { it.isNotBlank() }
                ?: emailResuelto.substringAfter('@')
            val fechaNacimiento = metadata["fecha_nacimiento"]?.toString() ?: ""

            val usuario = UsuarioPublico(
                nombre = nombre,
                email = emailResuelto,
                fechaNacimiento = fechaNacimiento
            )

            guardarSesion(usuario, accessToken, userId)
            usuario
        }
    }

    override suspend fun cerrarSesion() {
        withContext(Dispatchers.IO) {
            limpiarSesion()
        }
    }

    override suspend fun usuarioActual(): UsuarioPublico? {
        return _sesion.value
    }

    override suspend fun accessTokenVigente(): String? = prefs.getString(PREF_ACCESS_TOKEN, null)

    override suspend fun usuarioIdVigente(): String? = prefs.getString(PREF_USER_ID, null)
}
