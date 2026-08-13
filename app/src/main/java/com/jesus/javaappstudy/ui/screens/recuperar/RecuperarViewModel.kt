package com.jesus.javaappstudy.ui.screens.recuperar

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jesus.javaappstudy.data.repository.AuthRepository
import com.jesus.javaappstudy.data.repository.ResultadoApi
import kotlinx.coroutines.launch

data class RecuperarUiState(
    val email: String = "",
    val codigoEnviado: Boolean = false,
    val codigo: String = "",
    val nuevaPassword: String = "",
    val confirmarPassword: String = "",
    val mostrarPassword: Boolean = false,
    val cargando: Boolean = false,
    val error: String? = null,
    val exito: Boolean = false
)

class RecuperarViewModel(private val authRepository: AuthRepository) : ViewModel() {

    var uiState by mutableStateOf(RecuperarUiState())
        private set

    fun onEmailChange(valor: String) {
        uiState = uiState.copy(email = valor, error = null)
    }

    fun onCodigoChange(valor: String) {
        uiState = uiState.copy(codigo = valor, error = null)
    }

    fun onNuevaPasswordChange(valor: String) {
        uiState = uiState.copy(nuevaPassword = valor, error = null)
    }

    fun onConfirmarPasswordChange(valor: String) {
        uiState = uiState.copy(confirmarPassword = valor, error = null)
    }

    fun toggleMostrarPassword() {
        uiState = uiState.copy(mostrarPassword = !uiState.mostrarPassword)
    }

    fun solicitarCodigo() {
        viewModelScope.launch {
            uiState = uiState.copy(cargando = true, error = null)
            val resultado = authRepository.solicitarRecuperacion(uiState.email)
            uiState = when (resultado) {
                is ResultadoApi.Exito -> uiState.copy(cargando = false, codigoEnviado = true)
                is ResultadoApi.Error -> uiState.copy(cargando = false, error = resultado.mensaje)
            }
        }
    }

    fun confirmarNuevaPassword() {
        if (uiState.nuevaPassword != uiState.confirmarPassword) {
            uiState = uiState.copy(error = "Las contrasenas no coinciden")
            return
        }

        viewModelScope.launch {
            uiState = uiState.copy(cargando = true, error = null)
            val resultado = authRepository.confirmarRecuperacion(
                email = uiState.email,
                codigo = uiState.codigo,
                nuevaPassword = uiState.nuevaPassword
            )
            uiState = when (resultado) {
                is ResultadoApi.Exito -> uiState.copy(cargando = false, exito = true)
                is ResultadoApi.Error -> uiState.copy(cargando = false, error = resultado.mensaje)
            }
        }
    }
}