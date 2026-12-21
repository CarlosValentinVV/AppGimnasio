package com.jimnasio.app.data.remote.api

import com.jimnasio.app.data.remote.dto.AuthResponse
import com.jimnasio.app.data.remote.dto.AsistenciaSemanalDto
import com.jimnasio.app.data.remote.dto.CaracteristicaDto
import com.jimnasio.app.data.remote.dto.ClaseDto
import com.jimnasio.app.data.remote.dto.EntrenadorDto
import com.jimnasio.app.data.remote.dto.EstadisticaDto
import com.jimnasio.app.data.remote.dto.FaqDto
import com.jimnasio.app.data.remote.dto.LogroUsuarioDto
import com.jimnasio.app.data.remote.dto.ObjetivoMensualDto
import com.jimnasio.app.data.remote.dto.PerfilDto
import com.jimnasio.app.data.remote.dto.PlanCaracteristicaDto
import com.jimnasio.app.data.remote.dto.PlanDto
import com.jimnasio.app.data.remote.dto.SignInRequest
import com.jimnasio.app.data.remote.dto.SignUpRequest
import com.jimnasio.app.data.remote.dto.TestimonioDto
import com.jimnasio.app.data.remote.dto.VisitaDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Query

/**
 * API REST de Supabase. La clave `apikey` se añade en [com.jimnasio.app.data.remote.SupabaseClient]
 * para todas las peticiones; las consultas privadas añaden además el token del usuario.
 *
 * Los filtros de PostgREST se pasan ya formateados (`eq.`), porque Retrofit
 * no debe codificar el punto como parte del operador.
 */
interface SupabaseApi {

    // ------------------------------------------------------------
    // Auth (Supabase Auth API)
    // ------------------------------------------------------------
    @POST("auth/v1/signup")
    fun signUp(@Body request: SignUpRequest): Response<AuthResponse>

    @POST("auth/v1/token?grant_type=password")
    fun signIn(@Body request: SignInRequest): Response<AuthResponse>

    // ------------------------------------------------------------
    // Contenido público de la home (tablas de Supabase vía REST)
    // ------------------------------------------------------------
    @GET("rest/v1/estadisticas_gimnasio")
    fun getEstadisticas(
        @Query("activa") activa: String,
        @Query("order") order: String
    ): Response<List<EstadisticaDto>>

    @GET("rest/v1/caracteristicas_gimnasio")
    fun getCaracteristicas(
        @Query("activa") activa: String,
        @Query("order") order: String
    ): Response<List<CaracteristicaDto>>

    @GET("rest/v1/clases")
    fun getClases(
        @Query("activa") activa: String,
        @Query("categoria") categoria: String?,
        @Query("order") order: String
    ): Response<List<ClaseDto>>

    @GET("rest/v1/entrenadores")
    fun getEntrenadores(@Query("activo") activo: String): Response<List<EntrenadorDto>>

    @GET("rest/v1/planes")
    fun getPlanes(
        @Query("activo") activo: String,
        @Query("order") order: String
    ): Response<List<PlanDto>>

    @GET("rest/v1/plan_caracteristicas")
    fun getPlanCaracteristicas(@Query("order") order: String): Response<List<PlanCaracteristicaDto>>

    @GET("rest/v1/testimonios")
    fun getTestimonios(
        @Query("aprobado") aprobado: String,
        @Query("order") order: String
    ): Response<List<TestimonioDto>>

    @GET("rest/v1/preguntas_frecuentes")
    fun getFaqs(
        @Query("activa") activa: String,
        @Query("order") order: String
    ): Response<List<FaqDto>>

    // ------------------------------------------------------------
    // Perfil del usuario autenticado (vistas con security_invoker)
    // Requiere Authorization: Bearer <access_token>
    // ------------------------------------------------------------
    @GET("rest/v1/vista_perfil_completo")
    fun getPerfilCompleto(
        @Header("Authorization") authorization: String,
        @Query("id") idFiltro: String,
        @Query("limit") limit: Int
    ): Response<List<PerfilDto>>

    @GET("rest/v1/vista_asistencia_semanal")
    fun getAsistenciaSemanal(
        @Header("Authorization") authorization: String,
        @Query("usuario_id") usuarioFiltro: String,
        @Query("order") order: String
    ): Response<List<AsistenciaSemanalDto>>

    @GET("rest/v1/vista_visitas")
    fun getVisitas(
        @Header("Authorization") authorization: String,
        @Query("usuario_id") usuarioFiltro: String,
        @Query("order") order: String,
        @Query("limit") limit: Int
    ): Response<List<VisitaDto>>

    @GET("rest/v1/vista_logros_usuario")
    fun getLogrosUsuario(
        @Header("Authorization") authorization: String,
        @Query("usuario_id") usuarioFiltro: String,
        @Query("order") order: String
    ): Response<List<LogroUsuarioDto>>

    @GET("rest/v1/objetivos_mensuales")
    fun getObjetivoMensual(
        @Header("Authorization") authorization: String,
        @Query("usuario_id") usuarioFiltro: String,
        @Query("anio") anio: Int,
        @Query("mes") mes: Int,
        @Query("limit") limit: Int
    ): Response<List<ObjetivoMensualDto>>
}
