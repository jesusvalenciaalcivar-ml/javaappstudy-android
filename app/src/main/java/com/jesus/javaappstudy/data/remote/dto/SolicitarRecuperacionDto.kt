package com.jesus.javaappstudy.data.remote.dto

data class SolicitarRecuperacionRequest(val email: String)

data class ConfirmarRecuperacionRequest(
    val email: String,
    val codigo: String,
    val nuevaPassword: String
)