package com.jesus.javaappstudy.data.remote

import com.jesus.javaappstudy.data.remote.dto.ConfirmarRecuperacionRequest
import com.jesus.javaappstudy.data.remote.dto.LeccionResponse
import com.jesus.javaappstudy.data.remote.dto.RegistroRequest
import com.jesus.javaappstudy.data.remote.dto.UsuarioResponse
import com.jesus.javaappstudy.data.remote.dto.LoginRequest
import com.jesus.javaappstudy.data.remote.dto.LoginResponse
import com.jesus.javaappstudy.data.remote.dto.LogroResponse
import com.jesus.javaappstudy.data.remote.dto.ModuloResponse
import com.jesus.javaappstudy.data.remote.dto.ProgresoModuloResponse
import com.jesus.javaappstudy.data.remote.dto.PuntuacionResponse
import com.jesus.javaappstudy.data.remote.dto.ResponderTriviaRequest
import com.jesus.javaappstudy.data.remote.dto.ResultadoTriviaResponse
import com.jesus.javaappstudy.data.remote.dto.SolicitarRecuperacionRequest
import com.jesus.javaappstudy.data.remote.dto.TerminoResponse
import com.jesus.javaappstudy.data.remote.dto.TriviaResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {

    @POST("api/auth/registro")
    suspend fun registrar(@Body request: RegistroRequest): Response<UsuarioResponse>

    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @GET("api/usuarios/perfil")
    suspend fun obtenerPerfil(@Header("Authorization") token: String): Response<UsuarioResponse>

    @GET("api/terminos")
    suspend fun obtenerTerminos(@Header("Authorization") token: String): Response<List<TerminoResponse>>

    @GET("api/trivias")
    suspend fun obtenerTrivias(@Header("Authorization") token: String): Response<List<TriviaResponse>>

    @POST("api/trivias/{id}/responder")
    suspend fun responderTrivia(
        @Path("id") triviaId: Int,
        @Header("Authorization") token: String,
        @Body request: ResponderTriviaRequest
    ): Response<ResultadoTriviaResponse>

    @GET("api/trivias/puntuacion")
    suspend fun obtenerPuntuacion(@Header("Authorization") token: String): Response<PuntuacionResponse>

    @GET("api/modulos")
    suspend fun obtenerModulos(
        @Header("Authorization") token: String,
        @Query("stack") stack: String
    ): Response<List<ModuloResponse>>

    @GET("api/lecciones")
    suspend fun obtenerLecciones(
        @Header("Authorization") token: String,
        @Query("moduloId") moduloId: Int
    ): Response<List<LeccionResponse>>

    @POST("api/lecciones/{id}/completar")
    suspend fun marcarCompletada(
        @Path("id") leccionId: Int,
        @Header("Authorization") token: String
    ): Response<Unit>

    @GET("api/lecciones/progreso")
    suspend fun obtenerProgreso(
        @Header("Authorization") token: String,
        @Query("moduloId") moduloId: Int
    ): Response<ProgresoModuloResponse>

    @DELETE("api/lecciones/{id}/completar")
    suspend fun desmarcarCompletada(@Path("id") leccionId: Int, @Header("Authorization") token: String): Response<Unit>

    @GET("api/logros")
    suspend fun obtenerLogros(@Header("Authorization") token: String): Response<List<LogroResponse>>

    @POST("api/logros/{id}/reclamar")
    suspend fun reclamarLogro(
        @Path("id") logroId: Int,
        @Header("Authorization") token: String
    ): Response<LogroResponse>

    @POST("api/auth/recuperar/solicitar")
    suspend fun solicitarRecuperacion(@Body request: SolicitarRecuperacionRequest): Response<Unit>

    @POST("api/auth/recuperar/confirmar")
    suspend fun confirmarRecuperacion(@Body request: ConfirmarRecuperacionRequest): Response<Unit>


}