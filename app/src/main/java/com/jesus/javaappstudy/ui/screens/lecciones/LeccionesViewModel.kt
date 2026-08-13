package com.jesus.javaappstudy.ui.screens.lecciones

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jesus.javaappstudy.data.remote.dto.LeccionResponse
import com.jesus.javaappstudy.data.remote.dto.LogroResponse
import com.jesus.javaappstudy.data.remote.dto.ModuloResponse
import com.jesus.javaappstudy.data.remote.dto.ProgresoModuloResponse
import com.jesus.javaappstudy.data.repository.LeccionesRepository
import com.jesus.javaappstudy.data.repository.LogrosRepository
import com.jesus.javaappstudy.data.repository.ResultadoApi
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class LeccionesUiState(
    val stackSeleccionado: String? = null,
    val cargandoRoadmap: Boolean = false,
    val modulosPorStack: Map<String, List<ModuloResponse>> = emptyMap(),
    val leccionesPorModulo: Map<Int, List<LeccionResponse>> = emptyMap(),
    val progresoPorModulo: Map<Int, ProgresoModuloResponse> = emptyMap(),
    val logrosPorStack: Map<String, LogroResponse> = emptyMap(),
    val leccionSeleccionada: LeccionResponse? = null,
    val marcandoCompletada: Boolean = false,
    val error: String? = null,
    val esPrimeraVezEnLecciones: Boolean = false,
    val esPrimeraVezEnRoadmap: Boolean = false,
    val reclamando: Boolean = false
) {
    val modulosActuales: List<ModuloResponse>
        get() = stackSeleccionado?.let { modulosPorStack[it] } ?: emptyList()

    val logroActual: LogroResponse?
        get() = stackSeleccionado?.let { logrosPorStack[it] }

    val roadmapCompleto: Boolean
        get() = modulosActuales.isNotEmpty() && modulosActuales.all { modulo ->
            val progreso = progresoPorModulo[modulo.id]
            progreso != null && progreso.totalLecciones > 0 &&
                    progreso.leccionesCompletadas == progreso.totalLecciones
        }
}

class LeccionesViewModel(
    private val leccionesRepository: LeccionesRepository,
    private val logrosRepository: LogrosRepository
) : ViewModel() {

    var uiState by mutableStateOf(LeccionesUiState())
        private set

    init {
        revisarPrimeraVezEnLecciones()
    }

    private fun revisarPrimeraVezEnLecciones() {
        viewModelScope.launch {
            val yaMostrada = leccionesRepository.observarLeccionesBienvenidaMostrada().first()
            uiState = uiState.copy(esPrimeraVezEnLecciones = !yaMostrada)

            if (!yaMostrada) {
                leccionesRepository.marcarLeccionesBienvenidaMostrada()
            }
        }
    }

    fun seleccionarStack(stack: String) {
        uiState = uiState.copy(stackSeleccionado = stack)
        if (uiState.modulosPorStack[stack] == null) {
            cargarRoadmap(stack)
        }
    }

    fun seleccionarLeccion(leccion: LeccionResponse) {
        uiState = uiState.copy(leccionSeleccionada = leccion)
    }

    fun retroceder() {
        uiState = when {
            uiState.leccionSeleccionada != null -> uiState.copy(leccionSeleccionada = null)
            else -> uiState.copy(stackSeleccionado = null)
        }
    }

    fun hayNavegacionActiva(): Boolean = uiState.stackSeleccionado != null

    fun nombreModuloDe(leccion: LeccionResponse): String {
        return uiState.modulosActuales.firstOrNull { it.id == leccion.moduloId }?.nombre ?: ""
    }

    private fun cargarRoadmap(stack: String) {
        viewModelScope.launch {
            uiState = uiState.copy(cargandoRoadmap = true, error = null)

            if (stack == "Java") {
                val yaMostradaRoadmap = leccionesRepository.observarRoadmapBienvenidaMostrada().first()
                uiState = uiState.copy(esPrimeraVezEnRoadmap = !yaMostradaRoadmap)
                if (!yaMostradaRoadmap) {
                    leccionesRepository.marcarRoadmapBienvenidaMostrada()
                }
            }

            val resultadoModulos = leccionesRepository.obtenerModulos(stack)

            if (resultadoModulos !is ResultadoApi.Exito) {
                uiState = uiState.copy(cargandoRoadmap = false, error = "No se pudo cargar el roadmap")
                return@launch
            }

            val modulos = resultadoModulos.datos

            val datosPorModulo = coroutineScope {
                modulos.map { modulo ->
                    async {
                        Triple(
                            modulo.id,
                            leccionesRepository.obtenerLecciones(modulo.id),
                            leccionesRepository.obtenerProgreso(modulo.id)
                        )
                    }
                }.awaitAll()
            }

            val mapaLecciones = uiState.leccionesPorModulo.toMutableMap()
            val mapaProgreso = uiState.progresoPorModulo.toMutableMap()

            datosPorModulo.forEach { (moduloId, lecciones, progreso) ->
                if (lecciones is ResultadoApi.Exito) mapaLecciones[moduloId] = lecciones.datos
                if (progreso is ResultadoApi.Exito) mapaProgreso[moduloId] = progreso.datos
            }

            uiState = uiState.copy(
                cargandoRoadmap = false,
                modulosPorStack = uiState.modulosPorStack + (stack to modulos),
                leccionesPorModulo = mapaLecciones,
                progresoPorModulo = mapaProgreso
            )

            cargarLogroDe(stack)
        }
    }

    private fun cargarLogroDe(stack: String) {
        viewModelScope.launch {
            val resultado = logrosRepository.obtenerLogros()
            if (resultado is ResultadoApi.Exito) {
                val logroDeEsteStack = resultado.datos.firstOrNull { it.stack == stack }
                if (logroDeEsteStack != null) {
                    uiState = uiState.copy(
                        logrosPorStack = uiState.logrosPorStack + (stack to logroDeEsteStack)
                    )
                }
            }
        }
    }

    fun reclamarLogro() {
        val logro = uiState.logroActual ?: return
        viewModelScope.launch {
            uiState = uiState.copy(reclamando = true)
            val resultado = logrosRepository.reclamarLogro(logro.id)
            uiState = if (resultado is ResultadoApi.Exito) {
                uiState.copy(
                    reclamando = false,
                    logrosPorStack = uiState.logrosPorStack + (resultado.datos.stack!! to resultado.datos)
                )
            } else {
                uiState.copy(reclamando = false)
            }
        }
    }

    fun toggleCompletada(leccion: LeccionResponse) {
        viewModelScope.launch {
            uiState = uiState.copy(marcandoCompletada = true)

            val resultado = if (leccion.completada) {
                leccionesRepository.desmarcarCompletada(leccion.id)
            } else {
                leccionesRepository.marcarCompletada(leccion.id)
            }

            if (resultado is ResultadoApi.Exito) {
                val nuevaLeccion = leccion.copy(completada = !leccion.completada)

                uiState = uiState.copy(
                    marcandoCompletada = false,
                    leccionSeleccionada = if (uiState.leccionSeleccionada?.id == leccion.id) {
                        nuevaLeccion
                    } else {
                        uiState.leccionSeleccionada
                    }
                )
                recargarModulo(leccion.moduloId)
            } else {
                uiState = uiState.copy(marcandoCompletada = false)
            }
        }
    }

    private fun recargarModulo(moduloId: Int) {
        viewModelScope.launch {
            val lecciones = leccionesRepository.obtenerLecciones(moduloId)
            val progreso = leccionesRepository.obtenerProgreso(moduloId)

            if (lecciones is ResultadoApi.Exito) {
                uiState = uiState.copy(
                    leccionesPorModulo = uiState.leccionesPorModulo + (moduloId to lecciones.datos)
                )
            }
            if (progreso is ResultadoApi.Exito) {
                uiState = uiState.copy(
                    progresoPorModulo = uiState.progresoPorModulo + (moduloId to progreso.datos)
                )
            }

            uiState.stackSeleccionado?.let { cargarLogroDe(it) }
        }
    }
}