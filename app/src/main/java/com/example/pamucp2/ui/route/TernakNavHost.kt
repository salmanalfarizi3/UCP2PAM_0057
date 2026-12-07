package com.example.pamucp2.ui.route

import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.pamucp2.TernakApplication
import com.example.pamucp2.ui.screen.*
import com.example.pamucp2.viewmodel.KatalogViewModel
import com.example.pamucp2.viewmodel.LoginViewModel

@Composable
fun TernakNavHost() {
    val navController = rememberNavController()
    val app = LocalContext.current.applicationContext as TernakApplication

    val loginViewModel: LoginViewModel = viewModel(
        factory = LoginViewModel.provideFactory(app.container.authRepository)
    )
    val katalogViewModel: KatalogViewModel = viewModel(
        factory = KatalogViewModel.provideFactory(app.container.ternakRepository)
    )

    val loginState by loginViewModel.uiState.collectAsState()
    val katalogState by katalogViewModel.uiState.collectAsState()

    val startDestination = remember {
        if (loginViewModel.isLoggedIn()) ScreenRoute.Dashboard.route else ScreenRoute.Login.route
    }

    LaunchedEffect(Unit) {
        if (loginViewModel.isLoggedIn()) {
            katalogViewModel.loadAllHewan()
        }
    }

    LaunchedEffect(loginState.isLoginSuccess) {
        if (loginState.isLoginSuccess) {
            loginViewModel.resetState()
            katalogViewModel.loadAllHewan()
            navController.navigate(ScreenRoute.Dashboard.route) {
                popUpTo(ScreenRoute.Login.route) { inclusive = true }
            }
        }
    }

    LaunchedEffect(katalogState.isUnauthorized) {
        if (katalogState.isUnauthorized) {
            loginViewModel.logout()
            navController.navigate(ScreenRoute.Login.route) {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    val navigateToTab: (String) -> Unit = { targetRoute ->
        navController.navigate(targetRoute) {
            popUpTo(ScreenRoute.Dashboard.route) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(ScreenRoute.Login.route) {
            LoginScreen(
                isLoading = loginState.isLoading,
                errorMessage = loginState.errorMessage,
                onLoginClick = { email, password ->
                    loginViewModel.login(email, password)
                },
                onNavigateRegister = {
                    loginViewModel.resetState()
                    navController.navigate(ScreenRoute.Register.route)
                }
            )
        }

        composable(ScreenRoute.Register.route) {
            LaunchedEffect(loginState.isRegisterSuccess) {
                if (loginState.isRegisterSuccess) {
                    loginViewModel.resetState()
                    navController.popBackStack()
                }
            }

            RegisterScreen(
                isLoading = loginState.isLoading,
                errorMessage = loginState.errorMessage,
                onRegisterClick = { username, email, password ->
                    loginViewModel.register(username, email, password)
                },
                onNavigateLogin = {
                    loginViewModel.resetState()
                    navController.popBackStack()
                }
            )
        }

        composable(ScreenRoute.Dashboard.route) {
            DashboardScreen(
                namaPengguna = loginViewModel.getUsername(),
                daftarHewan = katalogState.hewanList,
                isLoading = katalogState.isLoading,
                errorMessage = katalogState.errorMessage,
                onRetry = { katalogViewModel.loadAllHewan() },
                onNavigateTab = navigateToTab,
                onNavigateTambah = {
                    katalogViewModel.resetActionSuccess()
                    navController.navigate(ScreenRoute.TambahTernak.route)
                },
                onNavigateKatalog = { navigateToTab(ScreenRoute.Katalog.route) },
                onSelectHewan = { hewan ->
                    navController.navigate(ScreenRoute.DetailTernak.createRoute(hewan.id))
                }
            )
        }

        composable(ScreenRoute.Katalog.route) {
            KatalogScreen(
                daftarHewan = katalogState.hewanList,
                isLoading = katalogState.isLoading,
                errorMessage = katalogState.errorMessage,
                onRetry = { katalogViewModel.loadAllHewan() },
                onNavigateTab = navigateToTab,
                onNavigateTambah = {
                    katalogViewModel.resetActionSuccess()
                    navController.navigate(ScreenRoute.TambahTernak.route)
                },
                onSelectHewan = { hewan ->
                    navController.navigate(ScreenRoute.DetailTernak.createRoute(hewan.id))
                }
            )
        }

        composable(ScreenRoute.TambahTernak.route) {
            LaunchedEffect(katalogState.actionSuccess) {
                if (katalogState.actionSuccess) {
                    katalogViewModel.resetActionSuccess()
                    navController.popBackStack()
                }
            }

            TambahTernakScreen(
                isLoading = katalogState.isLoading,
                errorMessage = katalogState.errorMessage,
                onNavigateBack = { navController.popBackStack() },
                onSimpanClick = { nama, jenis, tanggalLahir, harga, status ->
                    katalogViewModel.createHewan(nama, jenis, tanggalLahir, harga, status)
                }
            )
        }

        composable(
            route = ScreenRoute.DetailTernak.route,
            arguments = listOf(navArgument("ternakId") { type = NavType.IntType })
        ) { backStackEntry ->
            val ternakId = backStackEntry.arguments?.getInt("ternakId") ?: 0

            LaunchedEffect(ternakId) {
                katalogViewModel.loadHewanById(ternakId)
            }

            LaunchedEffect(katalogState.actionSuccess) {
                if (katalogState.actionSuccess) {
                    katalogViewModel.resetActionSuccess()
                    navController.popBackStack()
                }
            }

            DetailTernakScreen(
                hewan = katalogState.selectedHewan ?: katalogState.hewanList.find { it.id == ternakId },
                isLoading = katalogState.isLoading,
                onNavigateBack = { navController.popBackStack() },
                onNavigateEdit = { item ->
                    katalogViewModel.resetActionSuccess()
                    navController.navigate(ScreenRoute.EditTernak.createRoute(item.id))
                },
                onDeleteConfirm = { item ->
                    katalogViewModel.deleteHewan(item.id)
                }
            )
        }

        composable(
            route = ScreenRoute.EditTernak.route,
            arguments = listOf(navArgument("ternakId") { type = NavType.IntType })
        ) { backStackEntry ->
            val ternakId = backStackEntry.arguments?.getInt("ternakId") ?: 0
            val hewan = katalogState.selectedHewan ?: katalogState.hewanList.find { it.id == ternakId }

            LaunchedEffect(katalogState.actionSuccess) {
                if (katalogState.actionSuccess) {
                    katalogViewModel.resetActionSuccess()
                    navController.popBackStack()
                }
            }

            if (hewan != null) {
                EditTernakScreen(
                    hewanAwal = hewan,
                    isLoading = katalogState.isLoading,
                    errorMessage = katalogState.errorMessage,
                    onNavigateBack = { navController.popBackStack() },
                    onUpdateClick = { id, nama, jenis, tanggalLahir, harga, status ->
                        katalogViewModel.updateHewan(id, nama, jenis, tanggalLahir, harga, status)
                    }
                )
            }
        }

        composable(ScreenRoute.Profil.route) {
            ProfilScreen(
                nama = loginViewModel.getUsername(),
                email = loginViewModel.getEmail(),
                onNavigateTab = navigateToTab,
                onLogoutClick = {
                    loginViewModel.logout()
                    navController.navigate(ScreenRoute.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
    }
}