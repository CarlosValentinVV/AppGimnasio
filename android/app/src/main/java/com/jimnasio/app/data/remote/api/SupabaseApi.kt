package com.jimnasio.app.data.remote.api

import com.jimnasio.app.data.remote.dto.ClaseDto
import com.jimnasio.app.data.remote.dto.EntrenadorDto
import com.jimnasio.app.data.remote.dto.PlanDto
import com.jimnasio.app.data.remote.dto.PlanCaracteristicaDto
import com.jimnasio.app.data.remote.dto.TestimonioDto
import com.jimnasio.app.data.remote.dto.EstadisticaDto
import com.jimnasio.app.data.remote.dto.CaracteristicaDto
import com.jimnasio.app.data.remote.dto.FaqDto
import com.jimnasio.app.data.remote.dto.PerfilDto
import com.jimnasio.app.data.remote.dto.AsistenciaSemanalDto
import com.jimnasio.app.data.remote.dto.VisitaDto
import com.jimnasio.app.data.remote.dto.LogroUsuarioDto
import com.jimnasio.app.data.remote.dto.ObjetivoMensualDto
import com.jimnasio.app.data.remote.dto.AuthResponse
import com.jimnasio.app.data.remote.dto.SignUpRequest
import com.jimnasio.app.data.remote.dto.SignInRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.Headers
import retrofit2.http.POST
import retrofit2.http.GET
import retrofit2.http.Query

interface SupabaseApi {

    // ------------------------------------------------------------
    // Auth (Supabase Auth API)
    // ------------------------------------------------------------
    @POST("/auth/v1/signup")
    fun signUp(@Body request: SignUpRequest): Response<AuthResponse>

    @POST("/auth/v1/token?grant_type=password")
    fun signIn(@Body request: SignInRequest): Response<AuthResponse>

    // ------------------------------------------------------------
    // Contenido público de la home (tablas de Supabase vía REST)
    // ------------------------------------------------------------
    @Headers("apikey: " + "sb_publishable_NODmtBbgIZ1R_aIlLp5LrA_BespOBPZ")
    @GET("/rest/v1/estadisticas_gimnasio")
    fun getEstadisticas(@Query("activa") eq: String, @Query("order") order: String): Response<List<EstadisticaDto>>

    @Headers("apikey: " + "sb_publishable_NODmtBbgIZ1R_aIlLp5LrA_BespOBPZ")
    @GET("/rest/v1/caracteristicas_gimnasio")
    fun getCaracteristicas(@Query("activa") eq: String, @Query("order") order: String): Response<List<CaracteristicaDto>>

    @Headers("apikey: " + "sb_publishable_NODmtBbgIZ1R_aIlLp5LrA_BespOBPZ")
    @GET("/rest/v1/clases")
    fun getClases(@Query("activa") eq: String, @Query("order") order: String): Response<List<ClaseDto>>

    @Headers("apikey: " + "sb_publishable_NODmtBbgIZ1R_aIlLp5LrA_BespOBPZ")
    @GET("/rest/v1/entrenadores")
    fun getEntrenadores(@Query("activo") eq: String): Response<List<EntrenadorDto>>

    @Headers("apikey: " + "sb_publishable_NODmtBbgIZ1R_aIlLp5LrA_BespOBPZ")
    @GET("/rest/v1/planes")
    fun getPlanes(@Query("activo") eq: String, @Query("order") order: String): Response<List<PlanDto>>

    @Headers("apikey: " + "sb_publishable_NODmtBbgIZ1R_aIlLp5LrA_BespOBPZ")
    @GET("/rest/v1/plan_caracteristicas")
    fun getPlanCaracteristicas(@Query("order") order: String): Response<List<PlanCaracteristicaDto>>

    @Headers("apikey: " + "sb_publishable_NODmtBbgIZ1R_aIlLp5LrA_BespOBPZ")
    @GET("/rest/v1/testimonios")
    fun getTestimonios(@Query("aprobado") eq: String, @Query("order") order: String): Response<List<TestimonioDto>>

    @Headers("apikey: " + "sb_publishable_NODmtBbgIZ1R_aIlLp5LrA_BespOBPZ")
    @GET("/rest/v1/preguntas_frecuentes")
    fun getFaqs(@Query("activa") eq: String, @Query("order") order: String): Response<List<FaqDto>>

    // ------------------------------------------------------------
    // Perfil del usuario autenticado (vistas con security_invoker)
    // Requiere Authorization: Bearer <access_token>
    // ------------------------------------------------------------
    @Headers("apikey: " + "sb_publishable_NODmtBbgIZ1R_aIlLp5LrA_BespOBPZ")
    @GET("/rest/v1/vista_perfil_completo")
    fun getPerfilCompleto(
        @Header("Authorization") authorization: String,
        @Query("id") id: String
    ): Response<List<PerfilDto>>

    @Headers("apikey: " + "sb_publishable_NODmtBbgIZ1R_aIlLp5LrA_BespOBPZ")
    @GET("/rest/v1/vista_asistencia_semanal")
    fun getAsistenciaSemanal(
        @Header("Authorization") authorization: String,
        @Query("usuario_id") usuarioId: String,
        @Query("order") order: String
    ): Response<List<AsistenciaSemanalDto>>

    @Headers("apikey: " + "sb_publishable_NODmtBbgIZ1R_aIlLp5LrA_BespOBPZ")
    @GET("/rest/v1/vista_visitas")
    fun getVisitas(
        @Header("Authorization") authorization: String,
        @Query("usuario_id") usuarioId: String,
        @Query("order") order: String,
        @Query("limit") limit: Int
    ): Response<List<VisitaDto>>

    @Headers("apikey: " + "sb_publishable_NODmtBbgIZ1R_aIlLp5LrA_BespOBPZ")
    @GET("/rest/v1/vista_logros_usuario")
    fun getLogrosUsuario(
        @Header("Authorization") authorization: String,
        @Query("usuario_id") usuarioId: String,
        @Query("order") order: String
    ): Response<List<LogroUsuarioDto>>

    @Headers("apikey: " + "sb_publishable_NODmtBbgIZ1R_aIlLp5LrA_BespOBPZ")
    @GET("/rest/v1/objetivos_mensuales")
    fun getObjetivoMensual(
        @Header("Authorization") authorization: String,
        @Query("usuario_id") usuarioId: String,
        @Query("anio") anio: Int,
        @Query("mes") mes: Int,
        @Query("limit") limit: Int
    ): Response<List<ObjetivoMensualDto>>
}
