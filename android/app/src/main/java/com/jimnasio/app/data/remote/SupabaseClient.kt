package com.jimnasio.app.data.remote

import com.jimnasio.app.data.remote.api.SupabaseApi
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * URL del proyecto remoto de Supabase (misma que usa la web Angular).
 * Retrofit exige que la URL base termine en `/` para poder resolver las rutas.
 */
const val SUPABASE_URL = "https://gjdcnqvybuwhiwulrevv.supabase.co/"

/**
 * Clave publicable (anon) del proyecto de Supabase.
 * Solo autoriza a evaluar las políticas RLS; el service_role nunca viaja al cliente.
 */
const val SUPABASE_ANON_KEY = "sb_publishable_NODmtBbgIZ1R_aIlLp5LrA_BespOBPZ"

/**
 * Cliente HTTP con la clave publicable en todas las peticiones y Retrofit
 * configurado con el convertidor Gson.
 */
object SupabaseClient {

    // Supabase exige `apikey` en Auth y REST. Las consultas autenticadas ya
    // envían su propio `Authorization: Bearer <access_token>`, que se respeta.
    private val apiKeyInterceptor = Interceptor { chain ->
        val original = chain.request()
        val builder = original.newBuilder().header("apikey", SUPABASE_ANON_KEY)
        if (original.header("Authorization") == null) {
            builder.header("Authorization", "Bearer $SUPABASE_ANON_KEY")
        }
        chain.proceed(builder.build())
    }

    // BASIC evita volcar contraseñas y tokens de acceso en los logs.
    private val loggingInterceptor =
        HttpLoggingInterceptor().setLevel(HttpLoggingInterceptor.Level.BASIC)

    private val okHttpClient = OkHttpClient.Builder()
        // Evita que una petición sin respuesta deje el login cargando indefinidamente.
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .callTimeout(45, TimeUnit.SECONDS)
        .addInterceptor(apiKeyInterceptor)
        .addInterceptor(loggingInterceptor)
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(SUPABASE_URL)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val api: SupabaseApi = retrofit.create(SupabaseApi::class.java)
}
