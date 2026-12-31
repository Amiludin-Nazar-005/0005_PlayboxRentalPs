package com.example.playboxrental.navigation

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.playboxrental.ui.screens.AdminHomeScreen
import com.example.playboxrental.ui.screens.BookingScreen
import com.example.playboxrental.ui.screens.HistoryScreen
import com.example.playboxrental.ui.screens.HomeScreen
import com.example.playboxrental.ui.screens.LoginScreen
import com.example.playboxrental.ui.screens.PackageDetailScreen
import com.example.playboxrental.ui.screens.PackageScreen
import com.example.playboxrental.ui.screens.ProfileScreen
import com.example.playboxrental.ui.screens.RegisterScreen
import com.example.playboxrental.ui.screens.SplashScreen
import com.example.playboxrental.viewmodel.AdminViewModel
import com.example.playboxrental.viewmodel.AuthViewModel
import com.example.playboxrental.viewmodel.HomeViewModel
import com.example.playboxrental.viewmodel.RentalViewModel
import kotlinx.coroutines.delay

@Composable
fun AppNavigation(
    authViewModel: AuthViewModel = viewModel(),
    homeViewModel: HomeViewModel = viewModel(),
    rentalViewModel: RentalViewModel = viewModel(),
    adminViewModel: AdminViewModel = viewModel()
) {
    val navController = rememberNavController()
    val context = LocalContext.current

    val authState by authViewModel.uiState.collectAsState()
    val homeState by homeViewModel.uiState.collectAsState()
    val rentalState by rentalViewModel.uiState.collectAsState()
    val adminState by adminViewModel.uiState.collectAsState()

    val navigateBottom: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo("home") {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    NavHost(
        navController = navController,
        startDestination = "splash"
    ) {

        // Splash Screen
        composable("splash") {
            SplashScreen()

            LaunchedEffect(Unit) {
                delay(2000)
                val target = when {
                    !authState.isLoggedIn -> "login"
                    authState.user?.role.equals("admin", ignoreCase = true) -> "admin_home"
                    else -> "home"
                }
                navController.navigate(target) {
                    popUpTo("splash") { inclusive = true }
                }
            }
        }

        // Login Screen
        composable("login") {
            LoginScreen(
                isLoading = authState.isLoading,
                errorMessage = authState.errorMessage,
                onLoginClick = { email, password ->
                    authViewModel.login(
                        email = email,
                        password = password,
                        onSuccess = {
                            homeViewModel.loadHomeData()
                            val role = authViewModel.uiState.value.user?.role
                            val destination = if (role.equals("admin", ignoreCase = true)) {
                                homeViewModel.loadUnits()
                                "admin_home"
                            } else {
                                "home"
                            }
                            navController.navigate(destination) {
                                popUpTo("login") { inclusive = true }
                            }
                        }
                    )
                },
                onRegisterClick = {
                    authViewModel.clearMessages()
                    navController.navigate("register")
                },
                onClearError = {
                    authViewModel.clearMessages()
                }
            )
        }

        // Register Screen
        composable("register") {
            RegisterScreen(
                isLoading = authState.isLoading,
                errorMessage = authState.errorMessage,
                onLoginClick = {
                    authViewModel.clearMessages()
                    navController.popBackStack()
                },
                onRegisterSubmit = { nama, email, noTelepon, password ->
                    authViewModel.register(
                        nama = nama,
                        email = email,
                        noTelepon = noTelepon,
                        password = password,
                        onSuccess = {
                            Toast.makeText(
                                context,
                                "Registrasi berhasil! Silakan masuk.",
                                Toast.LENGTH_SHORT
                            ).show()
                            authViewModel.clearMessages()
                            navController.popBackStack()
                        }
                    )
                },
                onClearError = {
                    authViewModel.clearMessages()
                }
            )
        }

        // Admin Dashboard Screen
        composable("admin_home") {
            AdminHomeScreen(
                user = authState.user,
                consoles = adminState.consoles,
                packages = adminState.packages,
                units = adminState.units,
                games = adminState.games,
                rentals = adminState.rentals,
                isLoading = adminState.isLoading,
                isProcessing = adminState.isProcessing,
                successMessage = adminState.successMessage,
                errorMessage = adminState.errorMessage,
                onRefresh = {
                    adminViewModel.loadAllAdminData()
                },
                onLoadProfile = {
                    authViewModel.loadProfile()
                },
                onCreateUnit = { req, done ->
                    adminViewModel.createUnit(req, done)
                },
                onUpdateUnit = { id, req, done ->
                    adminViewModel.updateUnit(id, req, done)
                },
                onDeleteUnit = { id ->
                    adminViewModel.deleteUnit(id)
                },
                onCreatePackage = { req, done ->
                    adminViewModel.createPackage(req, done)
                },
                onUpdatePackage = { id, req, done ->
                    adminViewModel.updatePackage(id, req, done)
                },
                onDeletePackage = { id ->
                    adminViewModel.deletePackage(id)
                },
                onCreateGame = { req, done ->
                    adminViewModel.createGame(req) {
                        homeViewModel.clearGamesCache()
                        done()
                    }
                },
                onUpdateGame = { id, req, done ->
                    adminViewModel.updateGame(id, req) {
                        homeViewModel.clearGamesCache()
                        done()
                    }
                },
                onDeleteGame = { id ->
                    adminViewModel.deleteGame(id)
                    homeViewModel.clearGamesCache()
                },
                onUpdateRentalStatus = { id, statusPesanan, statusPengiriman, done ->
                    adminViewModel.updateRentalStatus(id, statusPesanan, statusPengiriman, done)
                },
                onConfirmUnitReturn = { idRental, idDetail ->
                    adminViewModel.confirmUnitReturn(idRental, idDetail)
                },
                onClearMessages = {
                    adminViewModel.clearMessages()
                },
                onOpenCustomerView = {
                    homeViewModel.loadHomeData()
                    navController.navigate("home") {
                        launchSingleTop = true
                    }
                },
                onLogoutClick = {
                    authViewModel.logout()
                    navController.navigate("login") {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        // Home Screen
        composable("home") {
            HomeScreen(
                userName = authState.user?.nama.orEmpty(),
                consoles = homeState.consoles,
                packages = homeState.packages,
                isLoading = homeState.isLoading,
                errorMessage = homeState.errorMessage,
                onRetry = { homeViewModel.loadHomeData() },
                onExplorePackages = { navigateBottom("package") },
                onConsoleClick = { navigateBottom("package") },
                onNavigateBottom = navigateBottom
            )
        }

        // Package Screen
        composable("package") {
            PackageScreen(
                packages = homeState.packages,
                isLoading = homeState.isLoading,
                errorMessage = homeState.errorMessage,
                onRetry = { homeViewModel.loadHomeData() },
                onPackageClick = { packageId ->
                    navController.navigate("package_detail/$packageId")
                },
                onNavigateBottom = navigateBottom
            )
        }

        // Package Detail Screen
        composable(
            route = "package_detail/{packageId}",
            arguments = listOf(
                navArgument("packageId") {
                    type = NavType.IntType
                }
            )
        ) { backStackEntry ->
            val packageId = backStackEntry.arguments?.getInt("packageId") ?: 1
            val packageItem = homeState.packages.find { it.idPackage == packageId }
            val matchedConsole = homeState.consoles.find {
                it.namaPs.equals(packageItem?.namaPs, ignoreCase = true)
            }
            val games = matchedConsole?.let { homeState.gamesByConsole[it.idConsole] }.orEmpty()

            PackageDetailScreen(
                packageItem = packageItem,
                consoleId = matchedConsole?.idConsole,
                games = games,
                isLoadingGames = homeState.isLoadingGames,
                onLoadGames = { consoleId ->
                    homeViewModel.loadGamesForConsole(consoleId)
                },
                onBackClick = {
                    navController.popBackStack()
                },
                onContinueClick = {
                    rentalViewModel.resetAvailability()
                    rentalViewModel.clearBookingResult()
                    navController.navigate("booking/$packageId")
                }
            )
        }

        // Booking Screen
        composable(
            route = "booking/{packageId}",
            arguments = listOf(
                navArgument("packageId") {
                    type = NavType.IntType
                }
            )
        ) { backStackEntry ->
            val packageId = backStackEntry.arguments?.getInt("packageId") ?: 1
            val packageItem = homeState.packages.find { it.idPackage == packageId }

            BookingScreen(
                packageItem = packageItem,
                currentUser = authState.user,
                availableUnits = rentalState.availableUnits,
                isLoadingUnits = rentalState.isLoadingUnits,
                availabilityChecked = rentalState.availabilityChecked,
                isSubmitting = rentalState.isSubmittingBooking,
                bookingSuccess = rentalState.bookingSuccess,
                errorMessage = rentalState.errorMessage,
                onCheckAvailability = { mulai, selesai, namaPs ->
                    rentalViewModel.checkAvailability(
                        mulai = mulai,
                        selesai = selesai,
                        namaPsFilter = namaPs
                    )
                },
                onSubmitBooking = { nama, telepon, alamat, catatan, idUnit, idPackage, mulai, selesai ->
                    rentalViewModel.createRental(
                        namaPenerima = nama,
                        noTeleponPenerima = telepon,
                        alamatPengantaran = alamat,
                        catatan = catatan,
                        idUnit = idUnit,
                        idPackage = idPackage,
                        tanggalMulaiSewa = mulai,
                        tanggalSelesaiSewa = selesai
                    )
                },
                onBackClick = {
                    navController.popBackStack()
                },
                onBookingDone = {
                    navController.navigate("history") {
                        popUpTo("home") { inclusive = false }
                        launchSingleTop = true
                    }
                },
                onClearError = {
                    rentalViewModel.clearError()
                },
                onClearBookingResult = {
                    rentalViewModel.clearBookingResult()
                }
            )
        }

        // History Screen (Riwayat Pesanan)
        composable("history") {
            HistoryScreen(
                rentals = rentalState.myRentals,
                isLoading = rentalState.isLoadingHistory,
                errorMessage = rentalState.errorMessage,
                onRefresh = { rentalViewModel.loadMyRentals() },
                onExplorePackages = { navigateBottom("package") },
                onNavigateBottom = navigateBottom
            )
        }

        // Profile Screen
        composable("profile") {
            ProfileScreen(
                user = authState.user,
                isLoading = authState.isLoading,
                onLoadProfile = { authViewModel.loadProfile() },
                onNavigateToHistory = { navigateBottom("history") },
                onNavigateToPackages = { navigateBottom("package") },
                onLogoutClick = {
                    authViewModel.logout()
                    navController.navigate("login") {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onNavigateBottom = navigateBottom
            )
        }
    }
}
