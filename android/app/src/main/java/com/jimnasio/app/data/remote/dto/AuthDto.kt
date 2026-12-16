package com.jimnasio.app.data.remote.dto

data class SignUpRequest(
    val email: String,
    val password: String,
    val options: SignUpOptions
)

data class SignUpOptions(
    val data: SignUpData
)

data class SignUpData(
    val nombre: String,
    val fecha_nacimiento: String,
    val ciudad: String
)

data class SignInRequest(
    val email: String,
    val password: String
)

data class AuthResponse(
    val access_token: String?,
    val refresh_token: String?,
    val user: AuthUser?,
    val session: AuthSession?
)

data class AuthUser(
    val id: String?,
    val email: String?,
    val user_metadata: Map<String, Any>? = null
)

data class AuthSession(
    val access_token: String?
)
