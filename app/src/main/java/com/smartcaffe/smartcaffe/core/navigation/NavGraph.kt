package com.smartcaffe.smartcaffe.core.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.smartcaffe.smartcaffe.feature.auth.presentation.LoginScreen
import com.smartcaffe.smartcaffe.feature.auth.presentation.SplashScreen
import com.smartcaffe.smartcaffe.feature.dashboard.presentation.DashboardScreen
import com.smartcaffe.smartcaffe.feature.product.presentation.list.ProductListScreen
import com.smartcaffe.smartcaffe.feature.profile.presentation.ProfileScreen
import com.smartcaffe.smartcaffe.feature.report.presentation.daily.DailyReportScreen
import com.smartcaffe.smartcaffe.feature.transaction.presentation.pos.PosScreen

@Composable
fun SmartCafeNavGraph(
    navController: NavHostController,
    startDestination: String
) {
    Scaffold(
        bottomBar = {
            SmartCafeBottomNavigationBar(navController = navController)
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            NavHost(
                navController = navController,
                startDestination = startDestination,
                enterTransition = AnimatedNavigation.enterTransition,
                exitTransition = AnimatedNavigation.exitTransition,
                popEnterTransition = AnimatedNavigation.popEnterTransition,
                popExitTransition = AnimatedNavigation.popExitTransition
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

                composable(Screen.ReportDaily.route) {
                    DailyReportScreen(navController = navController)
                }

                composable(Screen.Profile.route) {
                    ProfileScreen(navController = navController)
                }
            }
        }
    }
}