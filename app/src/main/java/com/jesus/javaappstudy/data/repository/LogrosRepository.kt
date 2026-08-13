package com.jesus.javaappstudy.data.repository

import com.jesus.javaappstudy.data.local.TokenDataStore
import com.jesus.javaappstudy.data.remote.RetrofitClient
import com.jesus.javaappstudy.data.remote.dto.LogroResponse
import kotlinx.coroutines.flow.first

class LogrosRepository(private val tokenDataStore: TokenDataStore) {

    private val api = RetrofitClient.apiService

    suspend fun obtenerLogros(): ResultadoApi<List<LogroResponse>> {
        return try {
            val token = tokenDataStore.token.first() ?: return ResultadoApi.Error("No hay sesion activa")
            val response = api.obtenerLogros("Bearer $token")

            if (response.isSuccessful && response.body() != null) {
                ResultadoApi.Exito(response.body()!!)
            } else {
                ResultadoApi.Error("No se pudieron cargar los logros")
            }
        } catch (e: Exception) {
            ResultadoApi.Error("No se pudo conectar al servidor")
        }
    }

    suspend fun reclamarLogro(logroId: Int): ResultadoApi<LogroResponse> {
        return try {
            val token = tokenDataStore.token.first() ?: return ResultadoApi.Error("No hay sesion activa")
            val response = api.reclamarLogro(logroId, "Bearer $token")

            if (response.isSuccessful && response.body() != null) {
                ResultadoApi.Exito(response.body()!!)
            } else {
                ResultadoApi.Error("No se pudo reclamar el logro")
            }
        } catch (e: Exception) {
            ResultadoApi.Error("No se pudo conectar al servidor")
        }
    }
}