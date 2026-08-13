package com.jesus.javaappstudy.ui.screens.home

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Style
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.jesus.javaappstudy.ui.AppViewModelFactory
import com.jesus.javaappstudy.ui.screens.bienvenida.BienvenidaScreen
import com.jesus.javaappstudy.ui.screens.bienvenida.BienvenidaViewModel
import com.jesus.javaappstudy.ui.screens.glosario.GlosarioScreen
import com.jesus.javaappstudy.ui.screens.glosario.GlosarioViewModel
import com.jesus.javaappstudy.ui.screens.lecciones.LeccionesScreen
import com.jesus.javaappstudy.ui.screens.lecciones.LeccionesViewModel
import com.jesus.javaappstudy.ui.screens.trivias.TriviaScreen
import com.jesus.javaappstudy.ui.screens.trivias.TriviaViewModel

private object TabRutas {
    const val HOME = "tab_home"
    const val LECCIONES = "tab_lecciones"
    const val GLOSARIO = "tab_glosario"
    const val TRIVIAS = "tab_trivias"
}

private data class TabItem(
    val ruta: String,
    val etiqueta: String,
    val icono: androidx.compose.ui.graphics.vector.ImageVector
)

private val tabs = listOf(
    TabItem(TabRutas.HOME, "Home", Icons.Filled.Home),
    TabItem(TabRutas.LECCIONES, "Lecciones", Icons.AutoMirrored.Filled.MenuBook),
    TabItem(TabRutas.GLOSARIO, "Glosario", Icons.Filled.Style),
    TabItem(TabRutas.TRIVIAS, "Trivias", Icons.Filled.Quiz)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModelFactory: AppViewModelFactory,
    onAbrirPerfil: () -> Unit
) {
    val tabNavController = rememberNavController()
    var tituloBarra by remember { mutableStateOf("JavaAppStudy") }
    var accionAtras by remember { mutableStateOf<(() -> Unit)?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(tituloBarra) },
                navigationIcon = {
                    val accion = accionAtras
                    if (accion != null) {
                        IconButton(onClick = accion) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Volver"
                            )
                        }
                    }
                },
                actions = {
                    IconButton(onClick = onAbrirPerfil) {
                        Icon(
                            imageVector = Icons.Filled.AccountCircle,
                            contentDescription = "Perfil"
                        )
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                val navBackStackEntry by tabNavController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination

                tabs.forEach { tab ->
                    val seleccionado = currentDestination?.hierarchy?.any { it.route == tab.ruta } == true

                    NavigationBarItem(
                        selected = seleccionado,
                        onClick = {
                            tabNavController.navigate(tab.ruta) {
                                popUpTo(tabNavController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(tab.icono, contentDescription = tab.etiqueta) },
                        label = { Text(tab.etiqueta) }
                    )
                }
            }
        }
    ) { paddingInterno ->
        NavHost(
            navController = tabNavController,
            startDestination = TabRutas.HOME,
            modifier = Modifier.padding(paddingInterno)
        ) {
            composable(TabRutas.HOME) {
                val bienvenidaViewModel: BienvenidaViewModel = viewModel(factory = viewModelFactory)
                BienvenidaScreen(viewModel = bienvenidaViewModel)
            }
            composable(TabRutas.LECCIONES) {
                val leccionesViewModel: LeccionesViewModel = viewModel(factory = viewModelFactory)
                LeccionesScreen(
                    viewModel = leccionesViewModel,
                    onNavegacionChange = { titulo, accion ->
                        tituloBarra = titulo
                        accionAtras = accion
                    }
                )
            }
            composable(TabRutas.GLOSARIO) {
                val glosarioViewModel: GlosarioViewModel = viewModel(factory = viewModelFactory)
                GlosarioScreen(viewModel = glosarioViewModel)
            }
            composable(TabRutas.TRIVIAS) {
                val triviaViewModel: TriviaViewModel = viewModel(factory = viewModelFactory)
                TriviaScreen(viewModel = triviaViewModel)
            }
        }
    }
}