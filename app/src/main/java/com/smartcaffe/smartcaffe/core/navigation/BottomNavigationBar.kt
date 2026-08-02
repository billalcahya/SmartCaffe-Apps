package com.smartcaffe.smartcaffe.core.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState

@Composable
fun SmartCafeBottomNavigationBar(
    navController: NavController,
    modifier: Modifier = Modifier
) {
    val navBackStackEntry = navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry.value?.destination?.route

    val isVisible = currentRoute != Screen.Splash.route &&
            currentRoute != Screen.Login.route &&
            currentRoute?.startsWith("products/form") != true &&
            currentRoute != Screen.Checkout.route &&
            currentRoute != Screen.PaymentSuccess.route &&
            currentRoute != Screen.UserList.route

    val scrollState = rememberScrollState()

    AnimatedVisibility(
        visible = isVisible,
        enter = slideInVertically(
            initialOffsetY = { height -> height * 2 },
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioLowBouncy,
                stiffness = Spring.StiffnessMediumLow
            )
        ) + fadeIn(animationSpec = tween(durationMillis = 280, easing = FastOutSlowInEasing)),
        exit = slideOutVertically(
            targetOffsetY = { height -> height * 2 },
            animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing)
        ) + fadeOut(animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing)),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            // High-Contrast Monochrome Obsidian Black Floating Dock with Horizontal Scroll
            Surface(
                modifier = Modifier
                    .height(68.dp)
                    .shadow(
                        elevation = 16.dp,
                        shape = RoundedCornerShape(32.dp),
                        spotColor = Color.Black.copy(alpha = 0.35f),
                        ambientColor = Color.Black.copy(alpha = 0.15f)
                    )
                    .border(
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.15f)),
                        shape = RoundedCornerShape(32.dp)
                    ),
                shape = RoundedCornerShape(32.dp),
                color = Color(0xFF09090B)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFF09090B)),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxHeight()
                            .horizontalScroll(scrollState)
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BottomNavItem.items.forEach { item ->
                            val isSelected = currentRoute == item.route ||
                                    (item == BottomNavItem.Report && currentRoute == Screen.ReportMonthly.route) ||
                                    (item == BottomNavItem.Transactions && currentRoute?.startsWith("transactions") == true)

                            SmartCafeBottomNavItem(
                                item = item,
                                isSelected = isSelected,
                                onClick = {
                                    if (currentRoute != item.route) {
                                        val isNavigatingToDashboard = item.route == Screen.Dashboard.route

                                        navController.navigate(item.route) {
                                            popUpTo(Screen.Dashboard.route) {
                                                saveState = !isNavigatingToDashboard
                                                inclusive = isNavigatingToDashboard
                                            }
                                            launchSingleTop = true
                                            restoreState = !isNavigatingToDashboard
                                        }
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
