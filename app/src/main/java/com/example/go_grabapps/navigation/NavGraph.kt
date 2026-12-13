package com.example.go_grabapps.navigation

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.go_grabapps.ui.screens.*
import com.example.go_grabapps.ui.theme.BottomSheetShape
import com.example.go_grabapps.ui.theme.CardSurface
import com.example.go_grabapps.ui.theme.PrimaryDark
import com.example.go_grabapps.viewmodel.AuthViewModel
import com.example.go_grabapps.viewmodel.CartViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GoGrabNavGraph(
    navController: NavHostController,
    authViewModel: AuthViewModel,
    viewModel: CartViewModel,
    modifier: Modifier = Modifier
) {
    val isLoggedIn by authViewModel.isLoggedIn.collectAsState()
    var showToppingsSheet by remember { mutableStateOf(false) }

    val startDest = if (isLoggedIn) ScreenRoutes.Home.route else ScreenRoutes.Login.route

    NavHost(
        navController = navController,
        startDestination = startDest,
        modifier = modifier
    ) {
        composable(ScreenRoutes.Login.route) {
            LoginScreen(
                authViewModel = authViewModel,
                cartViewModel = viewModel,
                onNavigate = { route ->
                    if (route == ScreenRoutes.Home.route) {
                        navController.navigate(route) {
                            popUpTo(ScreenRoutes.Login.route) { inclusive = true }
                        }
                    } else {
                        navController.navigate(route)
                    }
                }
            )
        }

        composable(ScreenRoutes.Register.route) {
            RegisterScreen(
                authViewModel = authViewModel,
                onNavigate = { route ->
                    navController.navigate(route) {
                        popUpTo(ScreenRoutes.Register.route) { inclusive = true }
                    }
                },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(ScreenRoutes.ForgotPassword.route) {
            ForgotPasswordScreen(
                authViewModel = authViewModel,
                onNavigate = { route ->
                    navController.navigate(route) {
                        popUpTo(ScreenRoutes.ForgotPassword.route) { inclusive = true }
                    }
                },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(ScreenRoutes.Home.route) {
            HomeScreen(
                viewModel = viewModel,
                onNavigate = { route ->
                    navController.navigate(route) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(ScreenRoutes.Menu.route) {
            MenuScreen(
                viewModel = viewModel,
                onNavigate = { route ->
                    navController.navigate(route) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(ScreenRoutes.ProductDetail.route) {
            ProductDetailScreen(
                viewModel = viewModel,
                onNavigate = { route -> navController.navigate(route) },
                onBackClick = { navController.popBackStack() },
                onOpenToppings = { showToppingsSheet = true }
            )
        }

        composable(ScreenRoutes.Toppings.route) {
            ToppingsContent(
                viewModel = viewModel,
                onApply = { navController.popBackStack() }
            )
        }

        composable(ScreenRoutes.Cart.route) {
            CartScreen(
                viewModel = viewModel,
                onNavigate = { route -> navController.navigate(route) },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(ScreenRoutes.Pickup.route) {
            PickupScreen(
                viewModel = viewModel,
                onNavigate = { route -> navController.navigate(route) },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(ScreenRoutes.Payment.route) {
            PaymentScreen(
                viewModel = viewModel,
                onNavigate = { route -> navController.navigate(route) },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(ScreenRoutes.OrderSuccess.route) {
            OrderSuccessScreen(
                viewModel = viewModel,
                onNavigate = { route ->
                    navController.navigate(route) {
                        popUpTo(ScreenRoutes.Home.route) { inclusive = false }
                    }
                }
            )
        }

        composable(ScreenRoutes.OngoingOrder.route) {
            OngoingOrderScreen(
                viewModel = viewModel,
                onNavigate = { route -> navController.navigate(route) },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(ScreenRoutes.OrderProgress.route) {
            OrderProgressScreen(
                viewModel = viewModel,
                onNavigate = { route -> navController.navigate(route) },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(ScreenRoutes.PickupQR.route) {
            PickupQRScreen(
                viewModel = viewModel,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(ScreenRoutes.OrderHistory.route) {
            OrderHistoryScreen(
                viewModel = viewModel,
                onNavigate = { route -> navController.navigate(route) },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(ScreenRoutes.RewardsPoints.route) {
            RewardsPointsScreen(
                viewModel = viewModel,
                onNavigate = { route -> navController.navigate(route) },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(ScreenRoutes.RewardsCatalog.route) {
            RewardsCatalogScreen(
                viewModel = viewModel,
                onNavigate = { route -> navController.navigate(route) },
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(ScreenRoutes.RewardDetail.route) {
            RewardDetailScreen(
                viewModel = viewModel,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(ScreenRoutes.Profile.route) {
            ProfileScreen(
                viewModel = viewModel,
                onNavigate = { route ->
                    if (route == ScreenRoutes.Home.route) {
                        // Log Out action returns to Login
                        authViewModel.logout()
                        navController.navigate(ScreenRoutes.Login.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    } else {
                        navController.navigate(route)
                    }
                }
            )
        }

        composable(ScreenRoutes.PaymentMethods.route) {
            PaymentMethodsScreen(
                viewModel = viewModel,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(ScreenRoutes.Notifications.route) {
            NotificationsScreen(
                viewModel = viewModel,
                onBackClick = { navController.popBackStack() }
            )
        }

        composable(ScreenRoutes.Help.route) {
            HelpScreen(
                viewModel = viewModel,
                onBackClick = { navController.popBackStack() }
            )
        }
    }

    // Modal Bottom Sheet for Toppings customization from Product Detail
    if (showToppingsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showToppingsSheet = false },
            containerColor = PrimaryDark,
            shape = BottomSheetShape
        ) {
            ToppingsContent(
                viewModel = viewModel,
                onApply = { showToppingsSheet = false }
            )
        }
    }
}
