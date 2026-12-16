package com.jimnasio.app.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.jimnasio.app.data.remote.SupabaseClient
import com.jimnasio.app.data.remote.api.SupabaseApi
import com.jimnasio.app.data.remote.dto.AuthResponse
import com.jimnasio.app.data.remote.dto.SignUpRequest
import com.jimnasio.app.data.remote.dto.SignInRequest
import com.jimnasio.app.domain.model.ErrorAutenticacion
import com.jimnasio.app.domain.model.UsuarioPublico
import com.jimnasio.app.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers
import retrofit2.Response

const val PREF_SESSION = "appgimnasio_session"
const val PREF_ACCESS_TOKEN = "access_token"
const val PREF_USER_JSON = "user_json"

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
        val token = prefs.getString(PREF_ACCESS_TOKEN, null) ?: return
        val email = prefs.getString("user_email", null) ?: return
        val nombre = prefs.getString("user_nombre", null) ?: "Usuario"
        val fechaNacimiento = prefs.getString("user_fecha_nacimiento", null) ?: ""
        _sesion.value = UsuarioPublico(nombre = nombre, email = email, fechaNacimiento = fechaNacimiento)
        // Nota: el token se guarda para usarse en las peticiones autenticadas a Supabase.
    }

    private fun guardarSesion(usuario: UsuarioPublico, accessToken: String?) {
        val editor = prefs.edit()
        editor.putString("user_email", usuario.email)
        editor.putString("user_nombre", usuario.nombre)
        editor.putString("user_fecha_nacimiento", usuario.fechaNacimiento)
        accessToken?.let { editor.putString(PREF_ACCESS_TOKEN, it) }
        editor.apply()
        _sesion.value = usuario
    }

    private fun limpiarSesion() {
        prefs.edit().clear().apply()
        _sesion.value = null
    }

    private suspend fun obtenerAccessToken(): String? = prefs.getString(PREF_ACCESS_TOKEN, null)

    override suspend fun registrar(datos: com.jimnasio.app.domain.model.DatosRegistro): UsuarioPublico {
        return withContext(Dispatchers.IO) {
            val request = SignUpRequest(
                email = datos.email,
                password = datos.password,
                options = com.jimnasio.app.data.remote.dto.SignUpOptions(
                    data = com.jimnasio.app.data.remote.dto.SignUpData(
                        nombre = datos.nombre,
                        fecha_nacimiento = datos.fechaNacimiento,
                        ciudad = "Madrid"
                    )
                )
            )
            val response: Response<AuthResponse> = api.signUp(request)

            if (!response.isSuccessful || response.body() == null) {
                val errorBody = response.errorBody()?.string() ?: "Error desconocido"
                throw ErrorAutenticacion(
                    ErrorAutenticacion.ERROR_SERVIDOR,
                    "No se ha podido crear la cuenta. ($errorBody)"
                )
            }

            val body = response.body()!!
            val user = body.user ?: throw ErrorAutenticacion(
                ErrorAutenticacion.ERROR_SERVIDOR,
                "No se ha podido crear la cuenta."
            )

            val accessToken = body.session?.access_token
            val email = user.email ?: datos.email
            val metadata = user.user_metadata ?: emptyMap()
            val nombre = metadata["nombre"]?.toString()
                .takeIf { it.isNotBlank() }
                ?: email.substringBefore('@')
            val fechaNacimiento = metadata["fecha_nacimiento"]?.toString() ?: ""

            val usuario = UsuarioPublico(
                nombre = nombre,
                email = email,
                fechaNacimiento = fechaNacimiento
            )

            // Supabase exige confirmación de correo; sin sesión no se puede usar /perfil.
            if (accessToken == null) {
                throw ErrorAutenticacion(
                    ErrorAutenticacion.CORREO_NO_CONFIRMADO,
                    "Hemos enviado un correo de confirmación. Confirma tu cuenta y vuelve a iniciar sesión."
                )
            }

            guardarSesion(usuario, accessToken)
            usuario
        }
    }

    override suspend fun iniciarSesion(email: String, password: String): UsuarioPublico {
        return withContext(Dispatchers.IO) {
            val request = SignInRequest(email = email, password = password)
            val response: Response<AuthResponse> = api.signIn(request)

            if (!response.isSuccessful || response.body() == null) {
                val errorBody = response.errorBody()?.string() ?: ""
                val mensaje = when {
                    errorBody.contains("invalid login credentials", ignoreCase = true) ->
                        "Correo o contraseña incorrectos."
                    errorBody.contains("email not confirmed", ignoreCase = true) ->
                        "Confirma tu correo electrónico antes de iniciar sesión."
                    else -> "No se ha podido iniciar sesión. Inténtalo de nuevo."
                }
                throw ErrorAutenticacion(ErrorAutenticacion.CREDENCIALES_INVALIDAS, mensaje)
            }

            val body = response.body()!!
            val user = body.user ?: throw ErrorAutenticacion(
                ErrorAutenticacion.ERROR_SERVIDOR,
                "No se ha podido iniciar sesión."
            )

            val accessToken = body.session?.access_token
            val emailResuelto = user.email ?: email
            val metadata = user.user_metadata ?: emptyMap()
            val nombre = metadata["nombre"]?.toString()
                .takeIf { it.isNotBlank() }
                ?: emailResuelto.substringBefore('@')
            val fechaNacimiento = metadata["fecha_nacimiento"]?.toString() ?: ""

            val usuario = UsuarioPublico(
                nombre = nombre,
                email = emailResuelto,
                fechaNacimiento = fechaNacimiento
            )

            accessToken?.let { guardarSesion(usuario, it) }
            usuario
        }
    }

    override suspend fun cerrarSesion() {
        withContext(Dispatchers.IO) {
            limpiarSesion()
            // Supabase elimina el token persistido; aquí solo limpiamos localmente.
            // No llamamos a signOut() de Supabase SDK porque usamos REST directamente.
        }
    }

    override suspend fun usuarioActual(): UsuarioPublico? {
        return _sesion.value
    }

    /** Token de acceso vigente para peticiones autenticadas a Supabase. */
    suspend fun accessTokenVigente(): String? = obtenerAccessToken()
}
