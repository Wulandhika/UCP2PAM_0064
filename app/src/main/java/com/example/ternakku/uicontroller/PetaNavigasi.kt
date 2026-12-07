package com.example.ternakku.uicontroller

import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ternakku.utils.LocalProfileUserId
import com.example.ternakku.view.LoginScreen
import com.example.ternakku.view.RegisterScreen
import com.example.ternakku.view.HomeScreen
import com.example.ternakku.view.TambahHewanScreen
import com.example.ternakku.view.DataHewanScreen
import com.example.ternakku.view.DetailHewanScreen
import com.example.ternakku.view.EditHewanScreen
import com.example.ternakku.view.ProfileScreen
import com.example.ternakku.viewmodel.AuthViewModel
import com.example.ternakku.viewmodel.HewanViewModel
import com.example.ternakku.viewmodel.ViewModelFactory

// DESTINASI LOGIN

object DestinasiLogin {
    const val route = "login"
}

// DESTINASI REGISTER

object DestinasiRegister {
    const val route = "register"
}

// DESTINASI BERANDA

object DestinasiHome {
    const val route = "home"
}

// DESTINASI DATA HEWAN

object DestinasiDataHewan {
    const val route = "data_hewan"
}

// DESTINASI TAMBAH HEWAN

object DestinasiTambahHewan {
    const val route = "tambah_hewan"
}

// DESTINASI DETAIL HEWAN

object DestinasiDetailHewan {

    const val hewanId = "hewanId"
    const val route = "detail_hewan/{$hewanId}"

    fun createRoute(id: Int): String {
        return "detail_hewan/$id"
    }
}

// DESTINASI EDIT HEWAN

object DestinasiEditHewan {

    const val hewanId = "hewanId"
    const val route = "edit_hewan/{$hewanId}"

    fun createRoute(id: Int): String {
        return "edit_hewan/$id"
    }
}

// DESTINASI PROFILE

object DestinasiProfile {
    const val route = "profile"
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
        viewModel(factory = factory)

    val uiState by authViewModel.uiState
        .collectAsStateWithLifecycle()

    val startDestination = remember {

        if (uiState.isLoggedIn) {
            DestinasiHome.route
        } else {
            DestinasiLogin.route
        }
    }

    // LOGOUT

    fun logout() {

        authViewModel.logout()

        navController.navigate(
            DestinasiLogin.route
        ) {

            popUpTo(navController.graph.id) {
                inclusive = false
            }

            launchSingleTop = true
        }
    }

    // BUKA BERANDA

    fun bukaBeranda() {

        if (
            navController.currentDestination?.route ==
            DestinasiHome.route
        ) return

        val berhasilKembali =
            navController.popBackStack(
                DestinasiHome.route,
                inclusive = false
            )

        if (!berhasilKembali) {

            navController.navigate(
                DestinasiHome.route
            ) {
                launchSingleTop = true
            }
        }
    }

    // BUKA DATA HEWAN

    fun bukaDataHewan() {

        if (
            navController.currentDestination?.route ==
            DestinasiDataHewan.route
        ) return

        navController.navigate(
            DestinasiDataHewan.route
        ) {

            popUpTo(DestinasiHome.route) {
                inclusive = false
            }

            launchSingleTop = true
        }
    }

    // BUKA TAMBAH HEWAN

    fun bukaTambahHewan() {

        navController.navigate(
            DestinasiTambahHewan.route
        ) {
            launchSingleTop = true
        }
    }

    // BUKA DETAIL HEWAN

    fun bukaDetailHewan(id: Int) {

        if (id <= 0) return

        navController.navigate(
            DestinasiDetailHewan.createRoute(id)
        ) {
            launchSingleTop = true
        }
    }

    // BUKA EDIT HEWAN

    fun bukaEditHewan(id: Int) {

        if (id <= 0) return

        navController.navigate(
            DestinasiEditHewan.createRoute(id)
        ) {
            launchSingleTop = true
        }
    }

    // BUKA PROFIL

    fun bukaProfile() {

        if (
            navController.currentDestination?.route ==
            DestinasiProfile.route
        ) return

        navController.navigate(
            DestinasiProfile.route
        ) {

            popUpTo(DestinasiHome.route) {
                inclusive = false
            }

            launchSingleTop = true
        }
    }

    // KEMBALI DAN REFRESH DATA

    fun kembaliDenganRefresh() {

        navController.previousBackStackEntry
            ?.savedStateHandle
            ?.set("refresh_hewan", true)

        navController.popBackStack()
    }

    // ======================================
    // PROVIDER FOTO PROFIL
    // ======================================

    CompositionLocalProvider(
        LocalProfileUserId provides uiState.userId
    ) {

        NavHost(
            navController = navController,
            startDestination = startDestination
        ) {

            // ==============================
            // HALAMAN LOGIN
            // ==============================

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

            // ==============================
            // HALAMAN REGISTER
            // ==============================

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

            // ==============================
            // HALAMAN BERANDA
            // ==============================

            composable(
                DestinasiHome.route
            ) { backStackEntry ->

                val hewanViewModel: HewanViewModel =
                    viewModel(factory = factory)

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
                        bukaTambahHewan()
                    },

                    onDataHewan = {
                        bukaDataHewan()
                    },

                    onDetailHewan = { id ->
                        bukaDetailHewan(id)
                    },

                    onEditHewan = { id ->
                        bukaEditHewan(id)
                    },

                    onProfileClick = {
                        bukaProfile()
                    }
                )
            }

            // ==============================
            // HALAMAN DATA HEWAN
            // ==============================

            composable(
                DestinasiDataHewan.route
            ) { backStackEntry ->

                val hewanViewModel: HewanViewModel =
                    viewModel(factory = factory)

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
                        bukaBeranda()
                    },

                    onTambahHewan = {
                        bukaTambahHewan()
                    },

                    onLogout = {
                        logout()
                    },

                    onDetailHewan = { id ->
                        bukaDetailHewan(id)
                    },

                    onEditHewan = { id ->
                        bukaEditHewan(id)
                    },

                    onProfileClick = {
                        bukaProfile()
                    }
                )
            }

            // ==============================
            // HALAMAN TAMBAH HEWAN
            // ==============================

            composable(
                DestinasiTambahHewan.route
            ) {

                val hewanViewModel: HewanViewModel =
                    viewModel(factory = factory)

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

            // ==============================
            // HALAMAN DETAIL HEWAN
            // ==============================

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
                    viewModel(factory = factory)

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

            // ==============================
            // HALAMAN EDIT HEWAN
            // ==============================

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
                    viewModel(factory = factory)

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

            // ==============================
            // HALAMAN PROFIL
            // ==============================

            composable(
                DestinasiProfile.route
            ) { backStackEntry ->

                val hewanViewModel: HewanViewModel =
                    viewModel(factory = factory)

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

                ProfileScreen(
                    username = uiState.username,

                    userId = uiState.userId,

                    hewanViewModel = hewanViewModel,

                    onBeranda = {
                        bukaBeranda()
                    },

                    onDataHewan = {
                        bukaDataHewan()
                    },

                    onTambahHewan = {
                        bukaTambahHewan()
                    },

                    onLogout = {
                        logout()
                    }
                )
            }
        }
    }
}