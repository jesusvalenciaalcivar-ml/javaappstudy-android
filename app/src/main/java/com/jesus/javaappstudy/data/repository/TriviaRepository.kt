package com.jesus.javaappstudy.data.repository

import com.jesus.javaappstudy.data.local.TokenDataStore
import com.jesus.javaappstudy.data.remote.RetrofitClient
import com.jesus.javaappstudy.data.remote.dto.PuntuacionResponse
import com.jesus.javaappstudy.data.remote.dto.ResponderTriviaRequest
import com.jesus.javaappstudy.data.remote.dto.ResultadoTriviaResponse
import com.jesus.javaappstudy.data.remote.dto.TriviaResponse
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class TriviaRepository (private val tokenDataStore: TokenDataStore){

    private val api = RetrofitClient.apiService
    suspend fun obtenerTrivias(): ResultadoApi<List<TriviaResponse>> {
        return try {
            val token = obtenerToken() ?: return ResultadoApi.Error("No hay sesion activa")
            val response = api.obtenerTrivias("Bearer $token")

            if (response.isSuccessful && response.body() != null) {
                ResultadoApi.Exito(response.body()!!)
            } else {
                ResultadoApi.Error("No se pudieron cargar las trivias")
            }
        } catch (e: Exception) {
            ResultadoApi.Error("No se pudo conectar al servidor")
        }
    }
    suspend fun responder(triviaId: Int, opcionId: Int): ResultadoApi<ResultadoTriviaResponse> {
        return try {
            val token = obtenerToken() ?: return ResultadoApi.Error("No hay sesion activa")
            val response = api.responderTrivia(
                triviaId = triviaId,
                token = "Bearer $token",
                request = ResponderTriviaRequest(opcionId = opcionId)
            )

            if (response.isSuccessful && response.body() != null) {
                ResultadoApi.Exito(response.body()!!)
            } else {
                ResultadoApi.Error("No se pudo procesar tu respuesta")
            }
        } catch (e: Exception) {
            ResultadoApi.Error("No se pudo conectar al servidor")
        }
    }
    suspend fun obtenerPuntuacion(): ResultadoApi<PuntuacionResponse> {
        return try {
            val token = obtenerToken() ?: return ResultadoApi.Error("No hay sesion activa")
            val response = api.obtenerPuntuacion("Bearer $token")
            if (response.isSuccessful && response.body()!= null){
                ResultadoApi.Exito(response.body()!!)
            } else{
                ResultadoApi.Error("No se pudo cargar tu puntuacion")
            }
        }catch (e: Exception){
            ResultadoApi.Error("Nose pudo conectar al servidor")
        }
    }

    fun observarTriviaBienvenidaMostrada(): Flow<Boolean> {
        return tokenDataStore.triviasBienvenidaMostrada
    }

    suspend fun marcarTriviaBienvenidaMostrada() {
        tokenDataStore.marcarTriviasBienvenidaMostrada()
    }

    private suspend fun obtenerToken(): String?{
        return tokenDataStore.token.first()
    }
}