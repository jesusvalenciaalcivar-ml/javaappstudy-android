package com.jesus.javaappstudy.data.repository

import com.jesus.javaappstudy.data.local.TokenDataStore
import com.jesus.javaappstudy.data.remote.RetrofitClient
import com.jesus.javaappstudy.data.remote.dto.LeccionResponse
import com.jesus.javaappstudy.data.remote.dto.ModuloResponse
import com.jesus.javaappstudy.data.remote.dto.ProgresoModuloResponse
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class LeccionesRepository(private val tokenDataStore: TokenDataStore) {

    private val api = RetrofitClient.apiService

    suspend fun obtenerModulos(stack: String): ResultadoApi<List<ModuloResponse>> {
        return try {
            val token = obtenerToken() ?: return ResultadoApi.Error("No hay sesion activa")
            val response = api.obtenerModulos("Bearer $token", stack)

            if (response.isSuccessful && response.body() != null) {
                ResultadoApi.Exito(response.body()!!)
            } else {
                ResultadoApi.Error("No se pudieron cargar los modulos")
            }
        } catch (e: Exception) {
            ResultadoApi.Error("No se pudo conectar al servidor")
        }
    }

    suspend fun obtenerLecciones(moduloId: Int): ResultadoApi<List<LeccionResponse>> {
        return try {
            val token = obtenerToken() ?: return ResultadoApi.Error("No hay sesion activa")
            val response = api.obtenerLecciones("Bearer $token", moduloId)

            if (response.isSuccessful && response.body() != null) {
                ResultadoApi.Exito(response.body()!!)
            } else {
                ResultadoApi.Error("No se pudieron cargar las lecciones")
            }
        } catch (e: Exception) {
            ResultadoApi.Error("No se pudo conectar al servidor")
        }
    }

    suspend fun marcarCompletada(leccionId: Int): ResultadoApi<Unit> {
        return try {
            val token = obtenerToken() ?: return ResultadoApi.Error("No hay sesion activa")
            val response = api.marcarCompletada(leccionId, "Bearer $token")

            if (response.isSuccessful) {
                ResultadoApi.Exito(Unit)
            } else {
                ResultadoApi.Error("No se pudo marcar la leccion")
            }
        } catch (e: Exception) {
            ResultadoApi.Error("No se pudo conectar al servidor")
        }
    }

    suspend fun desmarcarCompletada(leccionId: Int): ResultadoApi<Unit>{
        return try {
            val token = obtenerToken() ?: return ResultadoApi.Error("No hay sesion activa")
            val response = api.desmarcarCompletada(leccionId, "Bearer $token")

            if (response.isSuccessful){
                ResultadoApi.Exito(Unit)
            }else{
                ResultadoApi.Error("No se desmarcar la leccion")
            }
        }catch (e: Exception){
            ResultadoApi.Error("No se pudo conectar al servidor")
        }

    }fun observarLeccionesBienvenidaMostrada(): Flow<Boolean> {
        return tokenDataStore.leccionesBienvenidaMostrada
    }

    suspend fun marcarLeccionesBienvenidaMostrada() {
        tokenDataStore.marcarLeccionesBienvenidaMostrada()
    }

    fun observarRoadmapBienvenidaMostrada(): Flow<Boolean> {
        return tokenDataStore.roadmapBienvenidaMostrada
    }

    suspend fun marcarRoadmapBienvenidaMostrada() {
        tokenDataStore.marcarRoadmapBienvenidaMostrada()
    }

    suspend fun obtenerProgreso(moduloId: Int): ResultadoApi<ProgresoModuloResponse> {
        return try {
            val token = obtenerToken() ?: return ResultadoApi.Error("No hay sesion activa")
            val response = api.obtenerProgreso("Bearer $token", moduloId)

            if (response.isSuccessful && response.body() != null) {
                ResultadoApi.Exito(response.body()!!)
            } else {
                ResultadoApi.Error("No se pudo cargar el progreso")
            }
        } catch (e: Exception) {
            ResultadoApi.Error("No se pudo conectar al servidor")
        }
    }

    private suspend fun obtenerToken(): String? {
        return tokenDataStore.token.first()
    }
}