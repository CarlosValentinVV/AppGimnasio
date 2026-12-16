package com.jimnasio.app.data.remote

import com.jimnasio.app.data.remote.api.SupabaseApi
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/**
 * URL del proyecto remoto de Supabase (misma que usa la web Angular).
 */
const val SUPABASE_URL = "https://gjdcnqvybuwhiwulrevv.supabase.co"

/**
 * Clave publicable (anon) del proyecto de Supabase.
 * Solo autoriza a evaluar las políticas RLS; el service_role nunca viaja al cliente.
 */
const val SUPABASE_ANON_KEY = "sb_publishable_NODmtBbgIZ1R_aIlLp5LrA_BespOBPZ"

/**
 * Cliente HTTP con logging para depuración y Retrofit configurado con el convertidor Gson.
 */
object SupabaseClient {

    private val loggingInterceptor = HttpLoggingInterceptor().setLevel(HttpLoggingInterceptor.Level.BODY)

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(SUPABASE_URL)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val api: SupabaseApi = retrofit.create(SupabaseApi::class.java)
}
