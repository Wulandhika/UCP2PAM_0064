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
import com.example.ternakku.view.EditHewanScreen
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
// DESTINASI EDIT HEWAN
// ==========================================

object DestinasiEditHewan {

    const val hewanId = "hewanId"

    const val route = "edit_hewan/{$hewanId}"

    fun createRoute(id: Int): String {

        return "edit_hewan/$id"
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

        if (id <= 0) return

        navController.navigate(
            DestinasiDetailHewan.createRoute(id)
        ) {

            launchSingleTop = true
        }
    }

    // ======================================
    // FUNGSI BUKA EDIT HEWAN
    // ======================================

    fun bukaEditHewan(id: Int) {

        if (id <= 0) return

        navController.navigate(
            DestinasiEditHewan.createRoute(id)
        ) {

            launchSingleTop = true
        }
    }

    // ======================================
    // REFRESH DATA DAN KEMBALI
    // ======================================

    fun kembaliDenganRefresh() {

        navController.previousBackStackEntry
            ?.savedStateHandle
            ?.set("refresh_hewan", true)

        navController.popBackStack()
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
        ) { backStackEntry ->

            val hewanViewModel: HewanViewModel =
                viewModel(
                    factory = factory
                )

            val refreshHewan by
            backStackEntry.savedStateHandle
                .getStateFlow(
                    "refresh_hewan",
                    false
                )
                .collectAsStateWithLifecycle()

            val hewanUiState by
            hewanViewModel.uiState
                .collectAsStateWithLifecycle()

            LaunchedEffect(
                refreshHewan,
                hewanUiState.isLoading
            ) {

                if (
                    refreshHewan &&
                    !hewanUiState.isLoading
                ) {

                    hewanViewModel.getAllHewan()

                    backStackEntry.savedStateHandle[
                        "refresh_hewan"
                    ] = false
                }
            }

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
                },

                onEditHewan = { id ->

                    bukaEditHewan(id)
                }
            )
        }

        // ==================================
        // HALAMAN DATA HEWAN
        // ==================================

        composable(
            DestinasiDataHewan.route
        ) { backStackEntry ->

            val hewanViewModel: HewanViewModel =
                viewModel(
                    factory = factory
                )

            val refreshHewan by
            backStackEntry.savedStateHandle
                .getStateFlow(
                    "refresh_hewan",
                    false
                )
                .collectAsStateWithLifecycle()

            val hewanUiState by
            hewanViewModel.uiState
                .collectAsStateWithLifecycle()

            LaunchedEffect(
                refreshHewan,
                hewanUiState.isLoading
            ) {

                if (
                    refreshHewan &&
                    !hewanUiState.isLoading
                ) {

                    hewanViewModel.getAllHewan()

                    backStackEntry.savedStateHandle[
                        "refresh_hewan"
                    ] = false
                }
            }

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
                },

                onEditHewan = { id ->

                    bukaEditHewan(id)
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

                    kembaliDenganRefresh()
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

            val refreshHewan by
            backStackEntry.savedStateHandle
                .getStateFlow(
                    "refresh_hewan",
                    false
                )
                .collectAsStateWithLifecycle()

            val hewanUiState by
            hewanViewModel.uiState
                .collectAsStateWithLifecycle()

            LaunchedEffect(
                refreshHewan,
                hewanUiState.isLoading
            ) {

                if (
                    refreshHewan &&
                    !hewanUiState.isLoading
                ) {

                    hewanViewModel.resetMessage()

                    hewanViewModel.searchHewan("")

                    hewanViewModel.filterByStatus(
                        "semua"
                    )

                    hewanViewModel.getAllHewan()

                    backStackEntry.savedStateHandle[
                        "refresh_hewan"
                    ] = false

                    backStackEntry.savedStateHandle[
                        "data_berubah"
                    ] = true
                }
            }

            DetailHewanScreen(

                hewanId = id,

                hewanViewModel = hewanViewModel,

                onKembali = {

                    val dataBerubah =
                        backStackEntry.savedStateHandle
                            .get<Boolean>(
                                "data_berubah"
                            ) == true

                    if (dataBerubah) {

                        kembaliDenganRefresh()

                    } else {

                        navController.popBackStack()
                    }
                },

                onHapusSuccess = {

                    kembaliDenganRefresh()
                },

                onEditHewan = { hewanId ->

                    bukaEditHewan(hewanId)
                }
            )
        }

        // ==================================
        // HALAMAN EDIT HEWAN
        // ==================================

        composable(

            route = DestinasiEditHewan.route,

            arguments = listOf(

                navArgument(
                    DestinasiEditHewan.hewanId
                ) {

                    type = NavType.IntType
                }
            )

        ) { backStackEntry ->

            val id = backStackEntry.arguments
                ?.getInt(
                    DestinasiEditHewan.hewanId
                ) ?: 0

            val hewanViewModel: HewanViewModel =
                viewModel(
                    factory = factory
                )

            EditHewanScreen(

                hewanId = id,

                hewanViewModel = hewanViewModel,

                onKembali = {

                    navController.popBackStack()
                },

                onEditSuccess = {

                    kembaliDenganRefresh()
                }
            )
        }
    }
}