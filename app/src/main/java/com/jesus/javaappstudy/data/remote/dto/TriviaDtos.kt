package com.jesus.javaappstudy.data.remote.dto

data class OpcionTriviaResponse(
    val id: Int,
    val textoOpcion: String
)

data class TriviaResponse(
    val id: Int,
    val pregunta: String,
    val categoria: String,
    val dificultad: String,
    val opciones: List<OpcionTriviaResponse>
)

data class ResponderTriviaRequest(
    val opcionId: Int
)

data class ResultadoTriviaResponse(
    val esCorrecta: Boolean,
    val opcionCorrectaId: Int,
    val mensaje: String
)

data class PuntuacionResponse(
    val totalRespondidas: Long,
    val totalCorrectas: Long,
    val porcentaje: Double
)