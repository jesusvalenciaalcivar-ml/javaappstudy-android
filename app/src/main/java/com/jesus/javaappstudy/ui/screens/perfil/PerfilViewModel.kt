package com.jesus.javaappstudy.ui.screens.perfil


import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jesus.javaappstudy.data.remote.dto.LogroResponse
import com.jesus.javaappstudy.data.remote.dto.PuntuacionResponse
import com.jesus.javaappstudy.data.remote.dto.UsuarioResponse
import com.jesus.javaappstudy.data.repository.AuthRepository
import com.jesus.javaappstudy.data.repository.LogrosRepository
import com.jesus.javaappstudy.data.repository.ResultadoApi
import com.jesus.javaappstudy.data.repository.TriviaRepository
import kotlinx.coroutines.launch

data class PerfilUiState(
    val cargando: Boolean = true,
    val usuario: UsuarioResponse? = null,
    val puntuaacion: PuntuacionResponse? = null,
    val error: String? = null,
    val sesionCerrada: Boolean = false,
    val temaOscuro: Boolean = false,
    val logros: List<LogroResponse> = emptyList()
)

class PerfilViewModel(private val authRepository: AuthRepository, private val triviaRepository: TriviaRepository, private val logrosRepository: LogrosRepository) : ViewModel() {

    var uiState by mutableStateOf(PerfilUiState())
        private set

    init {
        cargarPerfil()
        observarTema()
        cargarPuntuacion()
        cargarLogros()
    }
    private fun cargarLogros() {
        viewModelScope.launch {
            val resultado = logrosRepository.obtenerLogros()
            if (resultado is ResultadoApi.Exito) {
                uiState = uiState.copy(logros = resultado.datos)
            }
        }
    }

    private fun observarTema() {
        viewModelScope.launch {
            authRepository.observarTema().collect { oscuro ->
                uiState = uiState.copy(temaOscuro = oscuro)
            }
        }
    }
    private fun cargarPuntuacion(){
        viewModelScope.launch {
            val resultado = triviaRepository.obtenerPuntuacion()

            if (resultado is ResultadoApi.Exito){
                uiState = uiState.copy(puntuaacion = resultado.datos)
            }
        }
    }
    fun cambiarTema(oscuro: Boolean) {
        viewModelScope.launch {
            authRepository.cambiarTema(oscuro)
        }
    }

    private fun cargarPerfil() {
        viewModelScope.launch {
            uiState = uiState.copy(cargando = true, error = null)

            val resultado = authRepository.obtenerPerfil()

            uiState = when (resultado) {
                is ResultadoApi.Exito -> uiState.copy(cargando = false, usuario = resultado.datos)
                is ResultadoApi.Error -> uiState.copy(cargando = false, error = resultado.mensaje)
            }
        }
    }

    fun cerrarSesion(){
        viewModelScope.launch {
            authRepository.logout()
            uiState = uiState.copy(sesionCerrada = true)
        }
    }
}