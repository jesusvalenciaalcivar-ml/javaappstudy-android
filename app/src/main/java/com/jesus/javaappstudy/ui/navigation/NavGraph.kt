package com.jesus.javaappstudy.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.jesus.javaappstudy.ui.AppViewModelFactory
import com.jesus.javaappstudy.ui.screens.home.HomeScreen
import com.jesus.javaappstudy.ui.screens.login.LoginScreen
import com.jesus.javaappstudy.ui.screens.login.LoginViewModel
import com.jesus.javaappstudy.ui.screens.perfil.PerfilScreen
import com.jesus.javaappstudy.ui.screens.perfil.PerfilViewModel
import com.jesus.javaappstudy.ui.screens.recuperar.RecuperarScreen
import com.jesus.javaappstudy.ui.screens.recuperar.RecuperarViewModel
import com.jesus.javaappstudy.ui.screens.registro.RegistroScreen
import com.jesus.javaappstudy.ui.screens.registro.RegistroViewModel

object Rutas {
    const val LOGIN = "login"
    const val REGISTRO = "registro"
    const val RECUPERAR = "recuperar"
    const val PRINCIPAL = "principal"
    const val PERFIL = "perfil"
}
@Composable
fun NavGraph(
    navController: NavHostController = rememberNavController(),
    viewModelFactory: AppViewModelFactory
) {
    NavHost(navController = navController, startDestination = Rutas.LOGIN) {

        composable(Rutas.LOGIN) {
            val loginViewModel: LoginViewModel = viewModel(factory = viewModelFactory)

            LoginScreen(
                viewModel = loginViewModel,
                onLoginExitoso = {
                    navController.navigate(Rutas.PRINCIPAL) {
                        popUpTo(Rutas.LOGIN) { inclusive = true }
                    }
                },
                onIrARegistro = {
                    navController.navigate(Rutas.REGISTRO)
                },
                onIrARecuperar = {navController.navigate(Rutas.RECUPERAR)}
            )
        }
        composable(Rutas.RECUPERAR) {
            val recuperarViewModel: RecuperarViewModel = viewModel(factory = viewModelFactory)

            RecuperarScreen(
                viewModel = recuperarViewModel,
                onVolver = { navController.popBackStack() },
                onExito = {
                    navController.navigate(Rutas.LOGIN) {
                        popUpTo(Rutas.RECUPERAR) { inclusive = true }
                    }
                }
            )
        }

        composable(Rutas.REGISTRO) {
            val registroViewModel: RegistroViewModel = viewModel(factory = viewModelFactory)

            RegistroScreen(
                viewModel = registroViewModel,
                onRegistroExitoso = {
                    navController.navigate(Rutas.LOGIN) {
                        popUpTo(Rutas.REGISTRO) { inclusive = true }
                    }
                },
                onIrALogin = {
                    navController.popBackStack()
                }
            )
        }

        composable(Rutas.PRINCIPAL) {
            HomeScreen(
                viewModelFactory = viewModelFactory,
                onAbrirPerfil = {
                    navController.navigate(Rutas.PERFIL)
                }
            )
        }

        composable(Rutas.PERFIL) {
            val perfilViewModel: PerfilViewModel = viewModel(factory = viewModelFactory)

            PerfilScreen(
                viewModel = perfilViewModel,
                onBack = { navController.popBackStack() },
                onSesionCerrada = {
                    navController.navigate(Rutas.LOGIN) {
                        popUpTo(navController.graph.id) { inclusive = true }
                    }
                }
            )
        }
    }
}