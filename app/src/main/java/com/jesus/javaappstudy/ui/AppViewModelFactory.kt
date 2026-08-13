package com.jesus.javaappstudy.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.jesus.javaappstudy.data.repository.AuthRepository
import com.jesus.javaappstudy.data.repository.GlosarioRepository
import com.jesus.javaappstudy.data.repository.LeccionesRepository
import com.jesus.javaappstudy.data.repository.LogrosRepository
import com.jesus.javaappstudy.data.repository.TriviaRepository
import com.jesus.javaappstudy.ui.screens.bienvenida.BienvenidaViewModel
import com.jesus.javaappstudy.ui.screens.glosario.GlosarioViewModel
import com.jesus.javaappstudy.ui.screens.lecciones.LeccionesViewModel
import com.jesus.javaappstudy.ui.screens.login.LoginViewModel
import com.jesus.javaappstudy.ui.screens.perfil.PerfilViewModel
import com.jesus.javaappstudy.ui.screens.recuperar.RecuperarViewModel
import com.jesus.javaappstudy.ui.screens.registro.RegistroViewModel
import com.jesus.javaappstudy.ui.screens.trivias.TriviaViewModel

class AppViewModelFactory(
    private val authRepository: AuthRepository,
    private val glosarioRepository: GlosarioRepository,
    private val triviaRepository: TriviaRepository,
    private val leccionesRepository: LeccionesRepository,
    private val logrosRepository: LogrosRepository
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(LoginViewModel::class.java) ->
                LoginViewModel(authRepository) as T

            modelClass.isAssignableFrom(RegistroViewModel:: class.java) ->
                RegistroViewModel(authRepository) as T

            modelClass.isAssignableFrom(BienvenidaViewModel::class.java) ->
                BienvenidaViewModel(authRepository, triviaRepository) as T

            modelClass.isAssignableFrom(PerfilViewModel::class.java) ->
                PerfilViewModel(authRepository, triviaRepository, logrosRepository) as T

            modelClass.isAssignableFrom(GlosarioViewModel::class.java) ->
                GlosarioViewModel(glosarioRepository) as T

            modelClass.isAssignableFrom(TriviaViewModel::class.java) ->
                TriviaViewModel(triviaRepository) as T

            modelClass.isAssignableFrom(LeccionesViewModel::class.java) ->
                LeccionesViewModel(leccionesRepository, logrosRepository) as T

            modelClass.isAssignableFrom(RecuperarViewModel::class.java) ->
                RecuperarViewModel(authRepository) as T


            else -> throw IllegalArgumentException("ViewModel desconocido: ${modelClass.name}")
        }
    }
}