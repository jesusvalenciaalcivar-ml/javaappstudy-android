package com.jesus.javaappstudy.data.repository

import com.jesus.javaappstudy.data.local.TokenDataStore
import com.jesus.javaappstudy.data.remote.RetrofitClient
import com.jesus.javaappstudy.data.remote.dto.TerminoResponse
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class GlosarioRepository (private val tokenDataStore: TokenDataStore ){
    private val api = RetrofitClient.apiService

    suspend fun obtenerTerminos(): ResultadoApi<List<TerminoResponse>>{
        return try {
            val token = tokenDataStore.token.first()
                ?: return ResultadoApi.Error("No hay sesion Activa")

            val response = api.obtenerTerminos("Bearer $token")

            if (response.isSuccessful && response.body() !=null){
                ResultadoApi.Exito(response.body()!!)
            }else {
                ResultadoApi.Error("Nose pudieron cargar los terminos")
            }
        }catch (e: Exception){
            ResultadoApi.Error("No se pudo conectar al servidor")
        }
    }
    fun observarGlosarioBienvenidaMostrada(): Flow<Boolean> {
        return tokenDataStore.glosarioBienvenidaMostrada
    }

    suspend fun marcarGlosarioBienvenidaMostrada() {
        tokenDataStore.marcarGlosarioBienvenidaMostrada()
    }
}