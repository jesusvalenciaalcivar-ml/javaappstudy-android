package com.jesus.javaappstudy.ui.screens.glosario

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jesus.javaappstudy.data.remote.dto.TerminoResponse
import com.jesus.javaappstudy.data.repository.GlosarioRepository
import com.jesus.javaappstudy.data.repository.ResultadoApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class GlosarioUiState(
    val cargando: Boolean = true,
    val terminos: List<TerminoResponse> = emptyList(),
    val categoriaSeleccionada: String? = null,
    val error: String? = null,
    val esPrimeraVez: Boolean = false
) {
    val categoriasConConteo: List<Pair<String, Int>>
        get() = terminos
            .groupBy { it.categoria }
            .map { (categoria, lista) -> categoria to lista.size }
            .sortedBy { it.first }

    val terminosDeLaCategoria: List<TerminoResponse>
        get() = terminos.filter { it.categoria == categoriaSeleccionada }
}

class GlosarioViewModel(private val glosarioRepository: GlosarioRepository) : ViewModel() {

    var uiState by mutableStateOf(GlosarioUiState())
        private set

    init {
        cargarTerminos()
        revisarPrimeraVez()
    }

    fun cargarTerminos() {
        viewModelScope.launch {
            uiState = uiState.copy(cargando = true, error = null)

            val resultado = glosarioRepository.obtenerTerminos()

            uiState = when (resultado) {
                is ResultadoApi.Exito -> uiState.copy(cargando = false, terminos = resultado.datos)
                is ResultadoApi.Error -> uiState.copy(cargando = false, error = resultado.mensaje)
            }
        }
    }

    private fun revisarPrimeraVez() {
        viewModelScope.launch {
            val yaMostrada = glosarioRepository.observarGlosarioBienvenidaMostrada().first()
            uiState = uiState.copy(esPrimeraVez = !yaMostrada)

            if (!yaMostrada) {
                glosarioRepository.marcarGlosarioBienvenidaMostrada()
            }
        }
    }

    fun seleccionarCategoria(categoria: String) {
        uiState = uiState.copy(categoriaSeleccionada = categoria)
    }

    fun volverACategorias() {
        uiState = uiState.copy(categoriaSeleccionada = null)
    }
}