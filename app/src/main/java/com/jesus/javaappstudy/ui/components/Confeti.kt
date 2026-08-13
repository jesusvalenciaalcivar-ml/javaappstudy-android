package com.jesus.javaappstudy.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.random.Random

private data class Confeti(
    val xInicial: Float,
    val colorIndex: Int,
    val retraso: Int,
    val duracion: Int,
    val tamano: Float,
    val rotacionInicial: Float
)

private val coloresConfeti = listOf(
    Color(0xFFE76F51), Color(0xFF2A9D8F), Color(0xFFE9C46A),
    Color(0xFF6A994E), Color(0xFFE63946), Color(0xFF457B9D)
)

@Composable
fun ConfetiOverlay(modifier: Modifier = Modifier) {
    val piezas = remember {
        List(60) {
            Confeti(
                xInicial = Random.nextFloat(),
                colorIndex = Random.nextInt(coloresConfeti.size),
                retraso = Random.nextInt(0, 800),
                duracion = Random.nextInt(2200, 3200),
                tamano = Random.nextFloat() * 8f + 6f,
                rotacionInicial = Random.nextFloat() * 360f
            )
        }
    }

    val infinite = rememberInfiniteTransition(label = "confeti")

    // Las 60 animaciones se calculan AQUI, en contexto Composable normal,
    // fuera de Canvas. Cada una es un State<Float> que se lee mas abajo.
    val progresos: List<State<Float>> = piezas.map { pieza ->
        infinite.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = pieza.duracion,
                    delayMillis = pieza.retraso,
                    easing = LinearEasing
                )
            ),
            label = "pieza"
        )
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        piezas.forEachIndexed { index, pieza ->
            // Aqui SOLO se lee el valor ya calculado, sin invocar nada @Composable.
            val progreso = progresos[index].value

            val y = progreso * (size.height + 60f) - 60f
            val x = pieza.xInicial * size.width + kotlin.math.sin(progreso * 6f) * 30f
            val rotacion = pieza.rotacionInicial + progreso * 540f

            rotate(degrees = rotacion, pivot = Offset(x, y)) {
                drawRect(
                    color = coloresConfeti[pieza.colorIndex],
                    topLeft = Offset(x - pieza.tamano / 2, y - pieza.tamano / 2),
                    size = Size(pieza.tamano, pieza.tamano * 0.6f)
                )
            }
        }
    }
}