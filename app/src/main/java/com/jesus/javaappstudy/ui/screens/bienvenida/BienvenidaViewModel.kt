package com.jesus.javaappstudy.ui.screens.bienvenida

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jesus.javaappstudy.data.remote.dto.PuntuacionResponse
import com.jesus.javaappstudy.data.repository.AuthRepository
import com.jesus.javaappstudy.data.repository.ResultadoApi
import com.jesus.javaappstudy.data.repository.TriviaRepository
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.first
data class BienvenidaUiState(
    val cargando: Boolean = true,
    val nombreUsuario: String = "",
    val puntuacion: PuntuacionResponse? = null,
    val esPrimeraVez: Boolean = false
)

class BienvenidaViewModel(
    private val authRepository: AuthRepository,
    private val triviaRepository: TriviaRepository
) : ViewModel() {

    var uiState by mutableStateOf(BienvenidaUiState())
        private set

    init {
        cargarResumen()
    }

    private fun cargarResumen() {
        viewModelScope.launch {
            val yaMostrada = authRepository.observarBienvenidaMostrada().first()

            val resultadoPerfil = authRepository.obtenerPerfil()
            val nombre = if (resultadoPerfil is ResultadoApi.Exito) {
                resultadoPerfil.datos.nombre
            } else {
                ""
            }

            val resultadoPuntuacion = triviaRepository.obtenerPuntuacion()
            val puntuacion = if (resultadoPuntuacion is ResultadoApi.Exito) {
                resultadoPuntuacion.datos
            } else {
                null
            }

            uiState = uiState.copy(
                cargando = false,
                nombreUsuario = nombre,
                puntuacion = puntuacion,
                esPrimeraVez = !yaMostrada
            )

            if (!yaMostrada) {
                authRepository.marcarBienvenidaMostrada()
            }
        }
    }
}