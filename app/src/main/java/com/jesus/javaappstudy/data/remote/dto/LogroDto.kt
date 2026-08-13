package com.jesus.javaappstudy.data.remote.dto

data class LogroResponse(
    val id: Int,
    val nombre: String,
    val descripcion: String,
    val icono: String?,
    val stack: String?,
    val obtenido: Boolean
)