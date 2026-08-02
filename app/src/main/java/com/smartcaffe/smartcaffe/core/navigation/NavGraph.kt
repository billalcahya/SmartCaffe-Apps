package com.smartcaffe.smartcaffe.core.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.smartcaffe.smartcaffe.MainViewModel
import com.smartcaffe.smartcaffe.feature.auth.presentation.LoginScreen
import com.smartcaffe.smartcaffe.feature.auth.presentation.SplashScreen
import com.smartcaffe.smartcaffe.feature.category.presentation.CategoryListScreen
import com.smartcaffe.smartcaffe.feature.dashboard.presentation.DashboardScreen
import com.smartcaffe.smartcaffe.feature.product.presentation.form.ProductFormScreen
import com.smartcaffe.smartcaffe.feature.product.presentation.list.ProductListScreen
import com.smartcaffe.smartcaffe.feature.profile.presentation.ProfileScreen
import com.smartcaffe.smartcaffe.feature.report.presentation.daily.DailyReportScreen
import com.smartcaffe.smartcaffe.feature.report.presentation.monthly.MonthlyReportScreen
import com.smartcaffe.smartcaffe.feature.transaction.presentation.detail.TransactionDetailScreen
import com.smartcaffe.smartcaffe.feature.transaction.presentation.history.TransactionHistoryScreen
import com.smartcaffe.smartcaffe.feature.transaction.presentation.pos.PosScreen
import com.smartcaffe.smartcaffe.feature.user.presentation.UserListScreen

@Composable
fun SmartCafeNavGraph(
    navController: NavHostController,
    startDestination: String,
    mainViewModel: MainViewModel = hiltViewModel()
) {
    val tokenState by mainViewModel.tokenState.collectAsStateWithLifecycle()

    // Auto logout when token expires / is cleared
    LaunchedEffect(tokenState) {
        if (tokenState != MainViewModel.INITIAL_LOADING && tokenState.isNullOrEmpty()) {
            val currentRoute = navController.currentBackStackEntry?.destination?.route
            if (currentRoute != Screen.Login.route && currentRoute != Screen.Splash.route) {
                navController.navigate(Screen.Login.route) {
                    popUpTo(0) { inclusive = true }
                }
            }
        }
    }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        // Full-screen screen content area
        NavHost(
            navController = navController,
            startDestination = startDestination,
            enterTransition = AnimatedNavigation.enterTransition,
            exitTransition = AnimatedNavigation.exitTransition,
            popEnterTransition = AnimatedNavigation.popEnterTransition,
            popExitTransition = AnimatedNavigation.popExitTransition,
            modifier = Modifier.fillMaxSize()
        ) {
            composable(Screen.Splash.route) {
                SplashScreen(navController = navController)
            }

            composable(Screen.Login.route) {
                LoginScreen(navController = navController)
            }

            composable(Screen.Dashboard.route) {
                DashboardScreen(navController = navController)
            }

            composable(Screen.Pos.route) {
                PosScreen(navController = navController)
            }

            composable(Screen.ProductList.route) {
                ProductListScreen(navController = navController)
            }

            composable(Screen.CategoryList.route) {
                CategoryListScreen(navController = navController)
            }

            composable(Screen.Inventory.route) {
                com.smartcaffe.smartcaffe.feature.inventory.presentation.InventoryScreen(navController = navController)
            }

            composable(
                route = Screen.ProductForm.route,
                arguments = listOf(
                    navArgument("id") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    }
                )
            ) { backStackEntry ->
                val productId = backStackEntry.arguments?.getString("id")
                ProductFormScreen(navController = navController, productId = productId)
            }

            composable(Screen.TransactionHistory.route) {
                TransactionHistoryScreen(navController = navController)
            }

            composable(
                route = Screen.TransactionDetail.route,
                arguments = listOf(
                    navArgument("id") {
                        type = NavType.StringType
                    }
                )
            ) {
                TransactionDetailScreen(navController = navController)
            }

            composable(Screen.ReportDaily.route) {
                DailyReportScreen(navController = navController)
            }

            composable(Screen.ReportMonthly.route) {
                MonthlyReportScreen(navController = navController)
            }

            composable(Screen.Profile.route) {
                ProfileScreen(navController = navController)
            }

            composable(Screen.UserList.route) {
                UserListScreen(navController = navController)
            }

            composable(Screen.Checkout.route) { backStackEntry ->
                val parentEntry = androidx.compose.runtime.remember(backStackEntry) {
                    navController.getBackStackEntry(Screen.Pos.route)
                }
                val posViewModel: com.smartcaffe.smartcaffe.feature.transaction.presentation.pos.PosViewModel = hiltViewModel(parentEntry)
                com.smartcaffe.smartcaffe.feature.transaction.presentation.pos.CheckoutScreen(navController = navController, viewModel = posViewModel)
            }

            composable(Screen.PaymentSuccess.route) { backStackEntry ->
                val parentEntry = androidx.compose.runtime.remember(backStackEntry) {
                    navController.getBackStackEntry(Screen.Pos.route)
                }
                val posViewModel: com.smartcaffe.smartcaffe.feature.transaction.presentation.pos.PosViewModel = hiltViewModel(parentEntry)
                com.smartcaffe.smartcaffe.feature.transaction.presentation.pos.PaymentSuccessScreen(navController = navController, viewModel = posViewModel)
            }
        }

        // True Floating Bottom Navigation Bar (Overlaid at BottomCenter)
        SmartCafeBottomNavigationBar(
            navController = navController,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}