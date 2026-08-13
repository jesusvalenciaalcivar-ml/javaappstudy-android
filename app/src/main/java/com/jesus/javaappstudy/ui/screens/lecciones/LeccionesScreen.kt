package com.jesus.javaappstudy.ui.screens.lecciones

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Construction
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.jesus.javaappstudy.R
import com.jesus.javaappstudy.data.remote.dto.LeccionResponse
import com.jesus.javaappstudy.data.remote.dto.LogroResponse
import com.jesus.javaappstudy.data.remote.dto.ModuloResponse
import com.jesus.javaappstudy.data.remote.dto.ProgresoModuloResponse
import com.jesus.javaappstudy.ui.components.AvatarByte
import com.jesus.javaappstudy.ui.components.BurbujaChat
import com.jesus.javaappstudy.ui.components.ConfetiOverlay
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

private data class Stack(val nombre: String, val logoRes: Int)

private val stacks = listOf(
    Stack("Java", R.drawable.java),
    Stack("SQL", R.drawable.mysql),
    Stack("Spring", R.drawable.spring),
    Stack("Angular", R.drawable.angular)
)

@Composable
fun LeccionesScreen(
    viewModel: LeccionesViewModel,
    onNavegacionChange: (titulo: String, accionAtras: (() -> Unit)?) -> Unit
) {
    val uiState = viewModel.uiState

    val scrollStateRoadmap = rememberScrollState()

    val titulo = when {
        uiState.leccionSeleccionada != null -> uiState.leccionSeleccionada.titulo
        uiState.stackSeleccionado != null -> "Roadmap ${uiState.stackSeleccionado}"
        else -> "Lecciones"
    }

    val accionAtras: (() -> Unit)? = if (viewModel.hayNavegacionActiva()) viewModel::retroceder else null

    LaunchedEffect(titulo, accionAtras) {
        onNavegacionChange(titulo, accionAtras)
    }

    DisposableEffect(Unit) {
        onDispose { onNavegacionChange("JavaAppStudy", null) }
    }

    BackHandler(enabled = viewModel.hayNavegacionActiva()) {
        viewModel.retroceder()
    }

    when {
        uiState.stackSeleccionado == null -> {
            SelectorStack(
                esPrimeraVez = uiState.esPrimeraVezEnLecciones,
                onStackClick = viewModel::seleccionarStack
            )
        }
        uiState.leccionSeleccionada != null -> {
            DetalleLeccion(
                leccion = uiState.leccionSeleccionada,
                nombreModulo = viewModel.nombreModuloDe(uiState.leccionSeleccionada),
                marcando = uiState.marcandoCompletada,
                onToggleCompletada = { viewModel.toggleCompletada(uiState.leccionSeleccionada) }
            )
        }
        uiState.cargandoRoadmap -> {
            Box(modifier = Modifier.fillMaxSize()) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            }
        }
        uiState.modulosActuales.isEmpty() -> {
            PlaceholderStack()
        }
        else -> {
            RoadmapStack(
                stack = uiState.stackSeleccionado,
                esPrimeraVez = uiState.esPrimeraVezEnRoadmap,
                modulos = uiState.modulosActuales,
                leccionesPorModulo = uiState.leccionesPorModulo,
                progresoPorModulo = uiState.progresoPorModulo,
                onLeccionClick = viewModel::seleccionarLeccion,
                onToggleCompletada = viewModel::toggleCompletada,
                scrollState = scrollStateRoadmap,
                roadmapCompleto = uiState.roadmapCompleto,
                logro = uiState.logroActual,
                reclamando = uiState.reclamando,
                onReclamarLogro = viewModel::reclamarLogro
            )
        }
    }
}

@Composable
private fun SelectorStack(
    esPrimeraVez: Boolean,
    onStackClick: (String) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            AvatarByte()

            val mensaje = if (esPrimeraVez) {
                "Bienvenido a la seccion de Lecciones! Aqui puedes encontrar varias tecnologias para aprender."
            } else {
                "Que quieres aprender hoy?"
            }

            BurbujaChat(
                mensaje = mensaje,
                modifier = Modifier.padding(start = 4.dp)
            )
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(stacks) { stack ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .clickable { onStackClick(stack.nombre) }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            painter = painterResource(id = stack.logoRes),
                            contentDescription = stack.nombre,
                            modifier = Modifier.size(64.dp),
                            tint = Color.Unspecified
                        )
                        Text(
                            text = stack.nombre,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 12.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PlaceholderStack() {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(Icons.Filled.Construction, contentDescription = null, modifier = Modifier.size(48.dp))
        Text(
            text = "Proximamente",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(top = 12.dp)
        )
    }
}

// =========================================================
// EL ARBOL RAMIFICADO (ROADMAP) - GENERICO PARA CUALQUIER STACK
// =========================================================

@Composable
private fun RoadmapStack(
    stack: String,
    esPrimeraVez: Boolean,
    modulos: List<ModuloResponse>,
    leccionesPorModulo: Map<Int, List<LeccionResponse>>,
    progresoPorModulo: Map<Int, ProgresoModuloResponse>,
    onLeccionClick: (LeccionResponse) -> Unit,
    onToggleCompletada: (LeccionResponse) -> Unit,
    scrollState: ScrollState,
    roadmapCompleto: Boolean,
    logro: LogroResponse?,
    reclamando: Boolean,
    onReclamarLogro: () -> Unit
) {
    var mostrarMensaje by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        delay(5000)
        mostrarMensaje = false
    }

    var tamanoContenedor by remember { mutableStateOf(IntSize.Zero) }
    var tamanoAvatar by remember { mutableStateOf(IntSize.Zero) }
    var offsetX by remember { mutableFloatStateOf(16f) }
    var offsetY by remember { mutableFloatStateOf(12f) }

    fun limitarPosicion() {
        val maxX = (tamanoContenedor.width - tamanoAvatar.width).coerceAtLeast(0).toFloat()
        val maxY = (tamanoContenedor.height - tamanoAvatar.height).coerceAtLeast(0).toFloat()
        offsetX = offsetX.coerceIn(0f, maxX)
        offsetY = offsetY.coerceIn(0f, maxY)
    }

    val mostrarLogro = roadmapCompleto && logro != null

    Box(
        modifier = Modifier
            .fillMaxSize()
            .onSizeChanged { tamanoContenedor = it }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(top = 96.dp, bottom = 20.dp)
        ) {
            modulos.forEachIndexed { indiceModulo, modulo ->
                HubModulo(modulo = modulo, progreso = progresoPorModulo[modulo.id])
                EspinaVertical(alto = 16.dp)

                val lecciones = leccionesPorModulo[modulo.id].orEmpty()
                lecciones.forEachIndexed { index, leccion ->
                    NodoLeccion(
                        leccion = leccion,
                        esIzquierda = index % 2 == 0,
                        onClick = { onLeccionClick(leccion) },
                        onToggleCompletada = { onToggleCompletada(leccion) }
                    )
                    if (index != lecciones.lastIndex) {
                        EspinaVertical(alto = 10.dp)
                    }
                }

                if (indiceModulo != modulos.lastIndex) {
                    EspinaVertical(alto = 32.dp)
                }
            }

            if (mostrarLogro && logro != null) {
                TarjetaLogro(
                    logro = logro,
                    reclamando = reclamando,
                    onReclamar = onReclamarLogro,
                    modifier = Modifier.padding(top = 24.dp, start = 16.dp, end = 16.dp)
                )
            }
        }

        if (mostrarLogro && logro?.obtenido == false) {
            ConfetiOverlay(modifier = Modifier.fillMaxSize())
        }

        // Mascota flotante y arrastrable, con burbuja que desaparece a los 5s.
        Row(
            modifier = Modifier
                .offset { IntOffset(offsetX.roundToInt(), offsetY.roundToInt()) }
                .onSizeChanged { tamanoAvatar = it }
                .pointerInput(Unit) {
                    detectDragGestures { change, drag ->
                        change.consume()
                        offsetX += drag.x
                        offsetY += drag.y
                        limitarPosicion()
                    }
                },
            verticalAlignment = Alignment.CenterVertically
        ) {
            AvatarByte()

            AnimatedVisibility(
                visible = mostrarMensaje,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                val mensaje = when {
                    mostrarLogro -> "Felicidades, completaste todo el roadmap de $stack! De verdad, muy bien hecho. Reclama tu logro abajo."
                    esPrimeraVez && stack == "Java" -> "Bienvenido al mundo de Java! Sabias que se lanzo en 1995 y su lema es Escribe una vez, ejecuta en cualquier lugar? Este roadmap es una guia con lo basico para arrancar - para dominarlo de verdad, complementa con documentacion oficial, libros y mucha practica en proyectos propios."
                    esPrimeraVez -> "Bienvenido al roadmap de $stack! Esta es una guia con los fundamentos para arrancar - complementa siempre con documentacion oficial y practica real."
                    else -> "Sigue avanzando, cada leccion te acerca mas a dominar $stack!"
                }

                BurbujaChat(
                    mensaje = mensaje,
                    modifier = Modifier.padding(start = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun TarjetaLogro(
    logro: LogroResponse,
    reclamando: Boolean,
    onReclamar: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "🎉 Felicidades!",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = logro.nombre,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 8.dp)
            )
            Text(
                text = logro.descripcion,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 4.dp)
            )

            if (logro.obtenido) {
                Text(
                    text = "Logro reclamado",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(top = 16.dp)
                )
            } else {
                Button(
                    onClick = onReclamar,
                    enabled = !reclamando,
                    modifier = Modifier.padding(top = 16.dp)
                ) {
                    Text(if (reclamando) "Reclamando..." else "Reclamar logro")
                }
            }
        }
    }
}

@Composable
private fun EspinaVertical(alto: Dp) {
    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .width(3.dp)
                .height(alto)
                .background(MaterialTheme.colorScheme.outlineVariant)
        )
    }
}

@Composable
private fun HubModulo(modulo: ModuloResponse, progreso: ProgresoModuloResponse?) {
    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Card(
            modifier = Modifier.fillMaxWidth(0.72f),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)
        ) {
            Column(
                modifier = Modifier.padding(vertical = 14.dp, horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = modulo.nombre,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimary,
                    textAlign = TextAlign.Center
                )
                if (progreso != null) {
                    Text(
                        text = "${progreso.leccionesCompletadas}/${progreso.totalLecciones} completadas",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun NodoLeccion(
    leccion: LeccionResponse,
    esIzquierda: Boolean,
    onClick: () -> Unit,
    onToggleCompletada: () -> Unit
) {
    val colorLinea = MaterialTheme.colorScheme.outlineVariant

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .size(9.dp)
                .clip(CircleShape)
                .background(
                    if (leccion.completada) MaterialTheme.colorScheme.primary else colorLinea
                )
        )

        Row(
            modifier = Modifier
                .fillMaxWidth(0.47f)
                .align(if (esIzquierda) Alignment.CenterStart else Alignment.CenterEnd),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (esIzquierda) {
                LeccionChip(
                    leccion = leccion,
                    onClick = onClick,
                    onToggleCompletada = onToggleCompletada,
                    modifier = Modifier.weight(1f)
                )
                ConectorLinea(colorLinea)
            } else {
                ConectorLinea(colorLinea)
                LeccionChip(
                    leccion = leccion,
                    onClick = onClick,
                    onToggleCompletada = onToggleCompletada,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun ConectorLinea(color: Color) {
    Box(
        modifier = Modifier
            .width(14.dp)
            .height(2.dp)
            .background(color)
    )
}

@Composable
private fun LeccionChip(
    leccion: LeccionResponse,
    onClick: () -> Unit,
    onToggleCompletada: () -> Unit,
    modifier: Modifier
) {
    val colorFondo = if (leccion.completada)
        MaterialTheme.colorScheme.primaryContainer
    else
        MaterialTheme.colorScheme.surfaceVariant

    Card(
        modifier = modifier.clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = colorFondo)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp)
        ) {
            IconButton(
                onClick = onToggleCompletada,
                modifier = Modifier.size(28.dp)
            ) {
                Icon(
                    imageVector = if (leccion.completada) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                    contentDescription = if (leccion.completada) "Desmarcar leccion" else "Marcar leccion",
                    modifier = Modifier.size(16.dp),
                    tint = if (leccion.completada) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = leccion.titulo,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                modifier = Modifier.padding(start = 2.dp, end = 6.dp)
            )
        }
    }
}

// =========================================================
// DETALLE DE LECCION
// =========================================================

@Composable
private fun DetalleLeccion(
    leccion: LeccionResponse,
    nombreModulo: String,
    marcando: Boolean,
    onToggleCompletada: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        if (nombreModulo.isNotEmpty()) {
            Text(
                text = nombreModulo.uppercase(),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
        }

        ContenidoLeccion(
            texto = leccion.contenido,
            modifier = Modifier.padding(top = 8.dp)
        )

        if (leccion.completada) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 24.dp)
                    .clickable(onClick = onToggleCompletada),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = null)
                    Column(modifier = Modifier.padding(start = 8.dp)) {
                        Text(text = "Leccion completada", fontWeight = FontWeight.Bold)
                        Text(
                            text = "Toca para desmarcar",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            Button(
                onClick = onToggleCompletada,
                enabled = !marcando,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 24.dp)
            ) {
                Text(if (marcando) "Guardando..." else "Marcar como completada")
            }
        }
    }
}