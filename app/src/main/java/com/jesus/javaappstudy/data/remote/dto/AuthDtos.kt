package com.jesus.javaappstudy.data.remote.dto

data class RegistroRequest(
    val email: String,
    val password: String,
    val nombre : String
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class UsuarioResponse(
    val id: String,
    val email: String,
    val nombre: String,
    val temaPreferido: String,
    val fechaRegistro: String
)

data class LoginResponse(
    val token: String,
    val usuario: UsuarioResponse
)