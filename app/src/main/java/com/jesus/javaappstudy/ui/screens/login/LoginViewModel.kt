package com.jesus.javaappstudy.ui.screens.login

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jesus.javaappstudy.data.remote.dto.LoginRequest
import com.jesus.javaappstudy.data.repository.AuthRepository
import com.jesus.javaappstudy.data.repository.ResultadoApi
import kotlinx.coroutines.launch

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val cargando: Boolean = false,
    val error: String? = null,
    val loginExitoso: Boolean = false,
    val mostrarPassword: Boolean = false
)

class LoginViewModel(private val authRepository: AuthRepository) : ViewModel() {

    var uiState by mutableStateOf(LoginUiState())
        private set

    fun onEmailChange(nuevoEmail: String) {
        uiState = uiState.copy(email = nuevoEmail, error = null)
    }

    fun onPasswordChange(nuevoPassword: String) {
        uiState = uiState.copy(password = nuevoPassword, error = null)
    }

    fun toggleMostrarPassword() {
        uiState = uiState.copy(mostrarPassword = !uiState.mostrarPassword)
    }

    fun login() {
        viewModelScope.launch {
            uiState = uiState.copy(cargando = true, error = null)

            val resultado = authRepository.login(
                LoginRequest(email = uiState.email, password = uiState.password)
            )

            uiState = when (resultado) {
                is ResultadoApi.Exito -> uiState.copy(cargando = false, loginExitoso = true)
                is ResultadoApi.Error -> uiState.copy(cargando = false, error = resultado.mensaje)
            }
        }
    }
}