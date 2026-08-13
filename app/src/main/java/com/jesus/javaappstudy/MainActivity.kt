package com.jesus.javaappstudy

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.jesus.javaappstudy.data.local.TokenDataStore
import com.jesus.javaappstudy.data.repository.AuthRepository
import com.jesus.javaappstudy.data.repository.GlosarioRepository
import com.jesus.javaappstudy.data.repository.LeccionesRepository
import com.jesus.javaappstudy.data.repository.LogrosRepository
import com.jesus.javaappstudy.data.repository.TriviaRepository
import com.jesus.javaappstudy.ui.AppViewModelFactory
import com.jesus.javaappstudy.ui.navigation.NavGraph
import com.jesus.javaappstudy.ui.theme.JavaAppStudyTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val tokenDataStore = TokenDataStore(applicationContext)
        val authRepository = AuthRepository(tokenDataStore)
        val glosarioRepository = GlosarioRepository(tokenDataStore)
        val triviaRepository = TriviaRepository(tokenDataStore)
        val leccionesRepository = LeccionesRepository(tokenDataStore)
        val logrosRepository = LogrosRepository(tokenDataStore)
        val viewModelFactory = AppViewModelFactory(authRepository, glosarioRepository, triviaRepository, leccionesRepository, logrosRepository)
        setContent {
            val temaOscuro by authRepository.observarTema().collectAsState(initial = false)

            JavaAppStudyTheme(darkTheme = temaOscuro) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    NavGraph(viewModelFactory = viewModelFactory)
                }
            }
        }
    }
}