package com.jesus.javaappstudy.data.repository

import com.jesus.javaappstudy.data.local.TokenDataStore
import com.jesus.javaappstudy.data.remote.RetrofitClient
import com.jesus.javaappstudy.data.remote.dto.ConfirmarRecuperacionRequest
import com.jesus.javaappstudy.data.remote.dto.LoginRequest
import com.jesus.javaappstudy.data.remote.dto.LoginResponse
import com.jesus.javaappstudy.data.remote.dto.RegistroRequest
import com.jesus.javaappstudy.data.remote.dto.SolicitarRecuperacionRequest
import com.jesus.javaappstudy.data.remote.dto.UsuarioResponse
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

sealed class ResultadoApi<out T>{
    data class Exito<T>(val datos: T): ResultadoApi<T>()
    data class Error(val mensaje: String): ResultadoApi<Nothing>()
}

class AuthRepository(private val tokenDataStore: TokenDataStore){
    private val api = RetrofitClient.apiService

    suspend fun registrar(request: RegistroRequest): ResultadoApi<UsuarioResponse>{
        return try {
            val response = api.registrar(request)
            if (response.isSuccessful && response.body() !=null){
                ResultadoApi.Exito(response.body()!!)
            }else{
                ResultadoApi.Error(interpretarError(response.code()))
            }
        }catch (e: Exception){
            ResultadoApi.Error("No se pudo conectaer al servidor")
        }
    }

    suspend fun logout(){
        tokenDataStore.limpiarToken()
    }

    suspend fun login(request: LoginRequest): ResultadoApi<LoginResponse> {
        return try {
            val response = api.login(request)
            if (response.isSuccessful && response.body() != null) {
                val loginResponse = response.body()!!
                tokenDataStore.guardarToken(loginResponse.token)
                ResultadoApi.Exito(loginResponse)
            } else {
                ResultadoApi.Error(interpretarError(response.code()))
            }
        } catch (e: Exception) {
            ResultadoApi.Error("No se pudo conectar al servidor")
        }
    }

    suspend fun obtenerPerfil(): ResultadoApi<UsuarioResponse>{
        return try {
            val token = tokenDataStore.token.first() ?: return ResultadoApi.Error("NO HAY SESION ACTIVA")
            val response = api.obtenerPerfil("Bearer $token")
            if (response.isSuccessful && response.body() != null){
                ResultadoApi.Exito(response.body()!!)
            }else{
                ResultadoApi.Error(interpretarError(response.code()))
            }
        }catch (e: Exception){
            ResultadoApi.Error("NO SE PUDO CONECTAR AL SERVIDOR")
        }
    }
    suspend fun cambiarTema(oscuro: Boolean){
        tokenDataStore.guardarTema(oscuro)
    }

    fun observarBienvenidaMostrada(): Flow<Boolean>{
        return tokenDataStore.bienvenidaMostrada
    }

    suspend fun marcarBienvenidaMostrada(){
        tokenDataStore.marcarBienvenidaMostrada()
    }

     fun observarTema(): Flow<Boolean>{
        return tokenDataStore.temaOscuro
    }
    private fun interpretarError(codigo: Int): String {
        return when (codigo) {
            401 -> "Email o contrasena incorrectos"
            409 -> "Ya existe una cuenta con ese email"
            400 -> "Datos invalidos, revisa el formulario"
            else -> "Ocurrio un error, intenta de nuevo"
        }
    }

    suspend fun solicitarRecuperacion(email: String): ResultadoApi<Unit> {
        return try {
            val response = api.solicitarRecuperacion(SolicitarRecuperacionRequest(email))
            if (response.isSuccessful) {
                ResultadoApi.Exito(Unit)
            } else {
                ResultadoApi.Error("No se pudo enviar el codigo")
            }
        } catch (e: Exception) {
            ResultadoApi.Error("No se pudo conectar al servidor")
        }
    }

    suspend fun confirmarRecuperacion(email: String, codigo: String, nuevaPassword: String): ResultadoApi<Unit> {
        return try {
            val response = api.confirmarRecuperacion(
                ConfirmarRecuperacionRequest(email, codigo, nuevaPassword)
            )
            if (response.isSuccessful) {
                ResultadoApi.Exito(Unit)
            } else {
                ResultadoApi.Error("Codigo invalido o expirado")
            }
        } catch (e: Exception) {
            ResultadoApi.Error("No se pudo conectar al servidor")
        }
    }
}