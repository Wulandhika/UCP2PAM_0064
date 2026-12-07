package com.example.ternakku.uicontroller

import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ternakku.view.LoginScreen
import com.example.ternakku.view.RegisterScreen
import com.example.ternakku.view.HomeScreen
import com.example.ternakku.view.TambahHewanScreen
import com.example.ternakku.view.DataHewanScreen
import com.example.ternakku.view.DetailHewanScreen
import com.example.ternakku.viewmodel.AuthViewModel
import com.example.ternakku.viewmodel.HewanViewModel
import com.example.ternakku.viewmodel.ViewModelFactory

// ==========================================
// DESTINASI LOGIN
// ==========================================

object DestinasiLogin {

    const val route = "login"
}

// ==========================================
// DESTINASI REGISTER
// ==========================================

object DestinasiRegister {

    const val route = "register"
}

// ==========================================
// DESTINASI HOME
// ==========================================

object DestinasiHome {

    const val route = "home"
}

// ==========================================
// DESTINASI DATA HEWAN
// ==========================================

object DestinasiDataHewan {

    const val route = "data_hewan"
}

// ==========================================
// DESTINASI TAMBAH HEWAN
// ==========================================

object DestinasiTambahHewan {

    const val route = "tambah_hewan"
}

// ==========================================
// DESTINASI DETAIL HEWAN
// ==========================================

object DestinasiDetailHewan {

    const val hewanId = "hewanId"

    const val route = "detail_hewan/{$hewanId}"

    fun createRoute(id: Int): String {

        return "detail_hewan/$id"
    }
}

// ==========================================
// PETA NAVIGASI
// ==========================================

@Composable
fun PetaNavigasi(
    factory: ViewModelFactory
) {

    val navController =
        rememberNavController()

    val authViewModel: AuthViewModel =
        viewModel(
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

    // ======================================
    // FUNGSI LOGOUT
    // ======================================

    fun logout() {

        authViewModel.logout()

        navController.navigate(
            DestinasiLogin.route
        ) {

            popUpTo(
                navController.graph.id
            ) {

                inclusive = false
            }

            launchSingleTop = true
        }
    }

    // ======================================
    // FUNGSI BUKA DETAIL HEWAN
    // ======================================

    fun bukaDetailHewan(id: Int) {

        navController.navigate(
            DestinasiDetailHewan.createRoute(id)
        ) {

            launchSingleTop = true
        }
    }

    // ======================================
    // NAV HOST
    // ======================================

    NavHost(
        navController = navController,

        startDestination = startDestination
    ) {

        // ==================================
        // HALAMAN LOGIN
        // ==================================

        composable(
            DestinasiLogin.route
        ) {

            LoginScreen(
                authViewModel = authViewModel,

                onLoginSuccess = {

                    navController.navigate(
                        DestinasiHome.route
                    ) {

                        popUpTo(
                            DestinasiLogin.route
                        ) {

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

        // ==================================
        // HALAMAN REGISTER
        // ==================================

        composable(
            DestinasiRegister.route
        ) {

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

        // ==================================
        // HALAMAN DASHBOARD
        // ==================================

        composable(
            DestinasiHome.route
        ) {

            val hewanViewModel: HewanViewModel =
                viewModel(
                    factory = factory
                )

            HomeScreen(
                username = uiState.username,

                hewanViewModel = hewanViewModel,

                onLogout = {

                    logout()
                },

                onTambahHewan = {

                    navController.navigate(
                        DestinasiTambahHewan.route
                    ) {

                        launchSingleTop = true
                    }
                },

                onDataHewan = {

                    navController.navigate(
                        DestinasiDataHewan.route
                    ) {

                        launchSingleTop = true
                    }
                },

                onDetailHewan = { id ->

                    bukaDetailHewan(id)
                }
            )
        }

        // ==================================
        // HALAMAN DATA HEWAN
        // ==================================

        composable(
            DestinasiDataHewan.route
        ) {

            val hewanViewModel: HewanViewModel =
                viewModel(
                    factory = factory
                )

            DataHewanScreen(
                username = uiState.username,

                hewanViewModel = hewanViewModel,

                onBeranda = {

                    navController.popBackStack(
                        DestinasiHome.route,

                        inclusive = false
                    )
                },

                onTambahHewan = {

                    navController.navigate(
                        DestinasiTambahHewan.route
                    ) {

                        launchSingleTop = true
                    }
                },

                onLogout = {

                    logout()
                },

                onDetailHewan = { id ->

                    bukaDetailHewan(id)
                }
            )
        }

        // ==================================
        // HALAMAN TAMBAH HEWAN
        // ==================================

        composable(
            DestinasiTambahHewan.route
        ) {

            val hewanViewModel: HewanViewModel =
                viewModel(
                    factory = factory
                )

            TambahHewanScreen(
                hewanViewModel = hewanViewModel,

                onKembali = {

                    navController.popBackStack()
                },

                onSimpanSuccess = {

                    navController.popBackStack()
                }
            )
        }

        // ==================================
        // HALAMAN DETAIL HEWAN
        // ==================================

        composable(
            route = DestinasiDetailHewan.route,

            arguments = listOf(

                navArgument(
                    DestinasiDetailHewan.hewanId
                ) {

                    type = NavType.IntType
                }
            )

        ) { backStackEntry ->

            val id = backStackEntry.arguments
                ?.getInt(
                    DestinasiDetailHewan.hewanId
                ) ?: 0

            val hewanViewModel: HewanViewModel =
                viewModel(
                    factory = factory
                )

            DetailHewanScreen(
                hewanId = id,

                hewanViewModel = hewanViewModel,

                onKembali = {

                    navController.popBackStack()
                },

                onHapusSuccess = {

                    navController.popBackStack()
                }
            )
        }
    }
}