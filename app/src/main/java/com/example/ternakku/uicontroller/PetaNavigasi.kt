package com.example.ternakku.uicontroller

import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ternakku.view.LoginScreen
import com.example.ternakku.view.RegisterScreen
import com.example.ternakku.view.HomeScreen
import com.example.ternakku.viewmodel.AuthViewModel
import com.example.ternakku.viewmodel.HewanViewModel
import com.example.ternakku.viewmodel.ViewModelFactory

// Destinasi Login
object DestinasiLogin {
    const val route = "login"
}

// Destinasi Register
object DestinasiRegister {
    const val route = "register"
}

// Destinasi Home
object DestinasiHome {
    const val route = "home"
}

@Composable
fun PetaNavigasi(
    factory: ViewModelFactory
) {

    val navController = rememberNavController()

    val authViewModel: AuthViewModel = viewModel(
        factory = factory
    )

    val uiState by authViewModel.uiState
        .collectAsStateWithLifecycle()

    val startDestination = remember {
        if (uiState.isLoggedIn) {
            DestinasiHome.route
        } else {
            DestinasiLogin.route
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {

        // =====================================
        // HALAMAN LOGIN
        // =====================================

        composable(DestinasiLogin.route) {

            LoginScreen(
                authViewModel = authViewModel,

                onLoginSuccess = {

                    navController.navigate(
                        DestinasiHome.route
                    ) {
                        popUpTo(DestinasiLogin.route) {
                            inclusive = true
                        }

                        launchSingleTop = true
                    }
                },

                onRegisterClick = {

                    navController.navigate(
                        DestinasiRegister.route
                    ) {
                        launchSingleTop = true
                    }
                }
            )
        }

        // =====================================
        // HALAMAN REGISTER
        // =====================================

        composable(DestinasiRegister.route) {

            RegisterScreen(
                authViewModel = authViewModel,

                onRegisterSuccess = {
                    navController.popBackStack()
                },

                onLoginClick = {
                    navController.popBackStack()
                }
            )
        }

        // =====================================
        // HALAMAN DASHBOARD
        // =====================================

        composable(DestinasiHome.route) {

            val hewanViewModel: HewanViewModel = viewModel(
                factory = factory
            )

            HomeScreen(
                username = uiState.username,

                hewanViewModel = hewanViewModel,

                onLogout = {

                    authViewModel.logout()

                    navController.navigate(
                        DestinasiLogin.route
                    ) {

                        popUpTo(DestinasiHome.route) {
                            inclusive = true
                        }

                        launchSingleTop = true
                    }
                }
            )
        }
    }
}