package com.jesus.javaappstudy.data.remote.dto

data class ModuloResponse(
    val id: Int,
    val nombre: String,
    val orden: Int,
    val descripcion: String?
)

data class LeccionResponse(
    val id: Int,
    val moduloId: Int,
    val titulo: String,
    val contenido: String,
    val orden: Int,
    val completada: Boolean
)

data class ProgresoModuloResponse(
    val moduloId: Int,
    val nombreModulo: String,
    val totalLecciones: Long,
    val leccionesCompletadas: Long,
    val porcentaje: Double
)