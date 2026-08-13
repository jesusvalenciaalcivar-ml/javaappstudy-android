package com.jesus.javaappstudy.ui.screens.registro

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jesus.javaappstudy.data.remote.dto.RegistroRequest
import com.jesus.javaappstudy.data.repository.AuthRepository
import com.jesus.javaappstudy.data.repository.ResultadoApi
import kotlinx.coroutines.launch

data class RegistroUiState(
    val email: String = "",
    val password: String = "",
    val nombre: String = "",
    val cargando: Boolean = false,
    val error: String? = null,
    val registroExitoso: Boolean = false
)

class RegistroViewModel(private val authRepository: AuthRepository) : ViewModel() {

    var uiState by mutableStateOf(RegistroUiState())
        private set

    fun onEmailChange(nuevoEmail: String) {
        uiState = uiState.copy(email = nuevoEmail, error = null)
    }

    fun onPasswordChange(nuevoPassword: String) {
        uiState = uiState.copy(password = nuevoPassword, error = null)
    }

    fun onNombreChange(nuevoNombre: String) {
        uiState = uiState.copy(nombre = nuevoNombre, error = null)
    }

    fun registrar() {
        viewModelScope.launch {
            uiState = uiState.copy(cargando = true, error = null)

            val resultado = authRepository.registrar(
                RegistroRequest(
                    email = uiState.email,
                    password = uiState.password,
                    nombre = uiState.nombre
                )
            )

            uiState = when (resultado) {
                is ResultadoApi.Exito -> uiState.copy(cargando = false, registroExitoso = true)
                is ResultadoApi.Error -> uiState.copy(cargando = false, error = resultado.mensaje)
            }
        }
    }
}
