package com.jesus.javaappstudy.ui.screens.trivias

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.jesus.javaappstudy.ui.components.AvatarByte
import com.jesus.javaappstudy.ui.components.BurbujaChat

@Composable
fun TriviaScreen(viewModel: TriviaViewModel) {
    val uiState = viewModel.uiState

    Box(modifier = Modifier.fillMaxSize()) {
        when {
            uiState.cargando -> {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            }

            uiState.error != null -> {
                Text(
                    text = uiState.error,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(24.dp)
                )
            }

            uiState.dificultadSeleccionada == null -> {
                SelectorDificultad(
                    esPrimeraVez = uiState.esPrimeraVez,
                    dificultades = uiState.dificultadesConConteo,
                    onDificultadClick = viewModel::seleccionarDificultad
                )
            }

            uiState.terminado -> {
                PantallaFinal(onVolver = viewModel::volverADificultades)
            }

            uiState.triviaActual != null -> {
                PreguntaActual(
                    uiState = uiState,
                    viewModel = viewModel,
                    onVolver = viewModel::volverADificultades
                )
            }
        }
    }
}

@Composable
private fun SelectorDificultad(
    esPrimeraVez: Boolean,
    dificultades: List<Pair<String, Int>>,
    onDificultadClick: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AvatarByte()

            val mensaje = if (esPrimeraVez) {
                "Bienvenido a las Trivias! Pon a prueba tus conocimientos eligiendo un nivel de dificultad."
            } else {
                "Listo para poner a prueba lo que sabes?"
            }

            BurbujaChat(
                mensaje = mensaje,
                modifier = Modifier.padding(start = 4.dp)
            )
        }

        dificultades.forEach { (dificultad, cantidad) ->
            val colores = when (dificultad) {
                "facil" -> CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                "dificil" -> CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                else -> CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
            }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 20.dp)
                    .selectable(selected = false, onClick = { onDificultadClick(dificultad) }),
                colors = colores
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = dificultad.replaceFirstChar { it.uppercase() },
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "$cantidad preguntas",
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }
    }
}

@Composable
private fun PreguntaActual(
    uiState: TriviaUiState,
    viewModel: TriviaViewModel,
    onVolver: () -> Unit
) {
    val trivia = uiState.triviaActual ?: return
    val totalDeLaDificultad = uiState.triviasDeLaDificultad.size

    Column(modifier = Modifier.padding(24.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onVolver) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
            }
            Text(
                text = uiState.dificultadSeleccionada?.replaceFirstChar { it.uppercase() } ?: "",
                style = MaterialTheme.typography.titleMedium
            )
        }

        LinearProgressIndicator(
            progress = { (uiState.indiceActual + 1f) / totalDeLaDificultad },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp)
        )
        Text(
            text = "Pregunta ${uiState.indiceActual + 1} de $totalDeLaDificultad",
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(top = 8.dp)
        )

        Text(
            text = trivia.pregunta,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 16.dp)
        )

        trivia.opciones.forEach { opcion ->
            val esSeleccionada = uiState.opcionSeleccionada == opcion.id
            val colores = when {
                uiState.resultado == null -> CardDefaults.cardColors()
                opcion.id == uiState.resultado.opcionCorrectaId -> CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
                esSeleccionada -> CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer
                )
                else -> CardDefaults.cardColors()
            }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp)
                    .selectable(
                        selected = esSeleccionada,
                        enabled = uiState.resultado == null,
                        onClick = { viewModel.seleccionarOpcion(opcion.id) }
                    ),
                colors = colores
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(
                        selected = esSeleccionada,
                        onClick = { viewModel.seleccionarOpcion(opcion.id) },
                        enabled = uiState.resultado == null
                    )
                    Text(text = opcion.textoOpcion)
                }
            }
        }

        if (uiState.resultado != null) {
            Text(
                text = uiState.resultado.mensaje,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = if (uiState.resultado.esCorrecta)
                    MaterialTheme.colorScheme.primary
                else
                    MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(top = 16.dp)
            )

            Button(
                onClick = { viewModel.siguientePregunta() },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp)
            ) {
                Text("Siguiente")
            }
        } else {
            Button(
                onClick = { viewModel.responder() },
                enabled = uiState.opcionSeleccionada != null && !uiState.enviando,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 24.dp)
            ) {
                Text("Responder")
            }
        }
    }
}

@Composable
private fun PantallaFinal(onVolver: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Nivel completado!",
            style = MaterialTheme.typography.headlineMedium
        )
        Text(
            text = "Revisa tu puntuacion en tu perfil",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(top = 8.dp)
        )
        Button(
            onClick = onVolver,
            modifier = Modifier.padding(top = 24.dp)
        ) {
            Text("Elegir otro nivel")
        }
    }
}