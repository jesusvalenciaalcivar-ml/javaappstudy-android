package com.jesus.javaappstudy.ui.screens.trivias

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jesus.javaappstudy.data.remote.dto.ResultadoTriviaResponse
import com.jesus.javaappstudy.data.remote.dto.TriviaResponse
import com.jesus.javaappstudy.data.repository.ResultadoApi
import com.jesus.javaappstudy.data.repository.TriviaRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class TriviaUiState(
    val cargando: Boolean = true,
    val trivias: List<TriviaResponse> = emptyList(),
    val dificultadSeleccionada: String? = null,
    val indiceActual: Int = 0,
    val opcionSeleccionada: Int? = null,
    val resultado: ResultadoTriviaResponse? = null,
    val enviando: Boolean = false,
    val error: String? = null,
    val terminado: Boolean = false,
    val esPrimeraVez: Boolean = false
) {
    val dificultadesConConteo: List<Pair<String, Int>>
        get() = trivias
            .groupBy { it.dificultad }
            .map { (dificultad, lista) -> dificultad to lista.size }
            .sortedBy { orden(it.first) }

    private fun orden(dificultad: String): Int = when (dificultad) {
        "facil" -> 0
        "media" -> 1
        "dificil" -> 2
        else -> 3
    }

    val triviasDeLaDificultad: List<TriviaResponse>
        get() = trivias.filter { it.dificultad == dificultadSeleccionada }

    val triviaActual: TriviaResponse?
        get() = triviasDeLaDificultad.getOrNull(indiceActual)
}

class TriviaViewModel(private val triviaRepository: TriviaRepository) : ViewModel() {

    var uiState by mutableStateOf(TriviaUiState())
        private set

    init {
        cargarTrivias()
        revisarPrimeraVez()
    }

    private fun cargarTrivias() {
        viewModelScope.launch {
            uiState = uiState.copy(cargando = true, error = null)

            val resultado = triviaRepository.obtenerTrivias()

            uiState = when (resultado) {
                is ResultadoApi.Exito -> uiState.copy(cargando = false, trivias = resultado.datos)
                is ResultadoApi.Error -> uiState.copy(cargando = false, error = resultado.mensaje)
            }
        }
    }

    private fun revisarPrimeraVez() {
        viewModelScope.launch {
            val yaMostrada = triviaRepository.observarTriviaBienvenidaMostrada().first()
            uiState = uiState.copy(esPrimeraVez = !yaMostrada)

            if (!yaMostrada) {
                triviaRepository.marcarTriviaBienvenidaMostrada()
            }
        }
    }

    fun seleccionarDificultad(dificultad: String) {
        uiState = uiState.copy(
            dificultadSeleccionada = dificultad,
            indiceActual = 0,
            opcionSeleccionada = null,
            resultado = null,
            terminado = false
        )
    }

    fun volverADificultades() {
        uiState = uiState.copy(dificultadSeleccionada = null)
    }

    fun seleccionarOpcion(opcionId: Int) {
        if (uiState.resultado != null) return
        uiState = uiState.copy(opcionSeleccionada = opcionId)
    }

    fun responder() {
        val trivia = uiState.triviaActual ?: return
        val opcionId = uiState.opcionSeleccionada ?: return

        viewModelScope.launch {
            uiState = uiState.copy(enviando = true)

            val resultado = triviaRepository.responder(trivia.id, opcionId)

            uiState = when (resultado) {
                is ResultadoApi.Exito -> uiState.copy(enviando = false, resultado = resultado.datos)
                is ResultadoApi.Error -> uiState.copy(enviando = false, error = resultado.mensaje)
            }
        }
    }

    fun siguientePregunta() {
        val siguienteIndice = uiState.indiceActual + 1

        if (siguienteIndice >= uiState.triviasDeLaDificultad.size) {
            uiState = uiState.copy(terminado = true)
        } else {
            uiState = uiState.copy(
                indiceActual = siguienteIndice,
                opcionSeleccionada = null,
                resultado = null
            )
        }
    }
}