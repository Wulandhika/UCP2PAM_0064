package com.example.ternakku.uicontroller

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ternakku.view.LoginScreen
import com.example.ternakku.view.RegisterScreen
import com.example.ternakku.viewmodel.AuthViewModel
import com.example.ternakku.viewmodel.ViewModelFactory
import com.example.ternakku.ui.theme.*

object DestinasiLogin {
    const val route = "login"
}

object DestinasiRegister {
    const val route = "register"
}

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

        // Halaman Login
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

        // Halaman Register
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

        // Halaman Home sementara
        composable(DestinasiHome.route) {

            HomeSementara(
                username = uiState.username,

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

@Composable
private fun HomeSementara(
    username: String,
    onLogout: () -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Cream)
            .safeDrawingPadding()
            .padding(24.dp),

        horizontalAlignment = Alignment.CenterHorizontally,

        verticalArrangement = Arrangement.Center
    ) {

        Text(
            text = "TernakKU",
            color = ForestGreen,
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Selamat datang, $username!",
            color = DarkForest,
            fontSize = 23.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "Login berhasil",
            color = TextSecondary,
            fontSize = 15.sp
        )

        Spacer(modifier = Modifier.height(28.dp))

        Button(
            onClick = onLogout,

            colors = ButtonDefaults.buttonColors(
                containerColor = EarthBrown,
                contentColor = PureWhite
            ),

            shape = RoundedCornerShape(14.dp)
        ) {

            Text("Keluar")
        }
    }
}