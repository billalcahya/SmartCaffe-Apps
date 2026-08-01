package com.smartcaffe.smartcaffe.core.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.navigation.NavBackStackEntry

object AnimatedNavigation {

    private fun getTabIndex(route: String?): Int {
        return BottomNavItem.items.firstOrNull { it.route == route }?.index ?: 0
    }

    private fun isFormRoute(route: String?): Boolean {
        return route?.startsWith("products/form") == true
    }

    val enterTransition: (AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition) = {
        val targetRoute = targetState.destination.route
        val initialRoute = initialState.destination.route

        if (isFormRoute(targetRoute)) {
            slideInVertically(
                initialOffsetY = { height -> (height * 0.12f).toInt() },
                animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing)
            ) + fadeIn(animationSpec = tween(durationMillis = 250, easing = FastOutSlowInEasing))
        } else {
            val initialIndex = getTabIndex(initialRoute)
            val targetIndex = getTabIndex(targetRoute)
            val isForward = targetIndex >= initialIndex

            if (isForward) {
                slideInHorizontally(
                    initialOffsetX = { width -> (width * 0.08f).toInt() },
                    animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing)
                ) + fadeIn(animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing))
            } else {
                slideInHorizontally(
                    initialOffsetX = { width -> -(width * 0.08f).toInt() },
                    animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing)
                ) + fadeIn(animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing))
            }
        }
    }

    val exitTransition: (AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition) = {
        val targetRoute = targetState.destination.route
        val initialRoute = initialState.destination.route

        if (isFormRoute(initialRoute)) {
            slideOutVertically(
                targetOffsetY = { height -> (height * 0.12f).toInt() },
                animationSpec = tween(durationMillis = 240, easing = LinearOutSlowInEasing)
            ) + fadeOut(animationSpec = tween(durationMillis = 200, easing = LinearOutSlowInEasing))
        } else {
            val initialIndex = getTabIndex(initialRoute)
            val targetIndex = getTabIndex(targetRoute)
            val isForward = targetIndex >= initialIndex

            if (isForward) {
                slideOutHorizontally(
                    targetOffsetX = { width -> -(width * 0.08f).toInt() },
                    animationSpec = tween(durationMillis = 220, easing = LinearOutSlowInEasing)
                ) + fadeOut(animationSpec = tween(durationMillis = 180, easing = LinearOutSlowInEasing))
            } else {
                slideOutHorizontally(
                    targetOffsetX = { width -> (width * 0.08f).toInt() },
                    animationSpec = tween(durationMillis = 220, easing = LinearOutSlowInEasing)
                ) + fadeOut(animationSpec = tween(durationMillis = 180, easing = LinearOutSlowInEasing))
            }
        }
    }

    val popEnterTransition: (AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition) = {
        val targetRoute = targetState.destination.route
        val initialRoute = initialState.destination.route

        if (isFormRoute(initialRoute)) {
            slideInHorizontally(
                initialOffsetX = { width -> -(width * 0.08f).toInt() },
                animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing)
            ) + fadeIn(animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing))
        } else {
            enterTransition(this)
        }
    }

    val popExitTransition: (AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition) = {
        val initialRoute = initialState.destination.route

        if (isFormRoute(initialRoute)) {
            slideOutVertically(
                targetOffsetY = { height -> (height * 0.12f).toInt() },
                animationSpec = tween(durationMillis = 240, easing = LinearOutSlowInEasing)
            ) + fadeOut(animationSpec = tween(durationMillis = 200, easing = LinearOutSlowInEasing))
        } else {
            exitTransition(this)
        }
    }
}
