package com.smartcaffe.smartcaffe.core.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.navigation.NavBackStackEntry

object AnimatedNavigation {

    private fun getTabIndex(route: String?): Int {
        return BottomNavItem.items.firstOrNull { it.route == route }?.index ?: 0
    }

    val enterTransition: (AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition) = {
        val initialIndex = getTabIndex(initialState.destination.route)
        val targetIndex = getTabIndex(targetState.destination.route)
        val isForward = targetIndex >= initialIndex

        if (isForward) {
            slideInHorizontally(
                initialOffsetX = { width -> (width * 0.3f).toInt() },
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessLow
                )
            ) + fadeIn(animationSpec = tween(300)) + scaleIn(initialScale = 0.95f)
        } else {
            slideInHorizontally(
                initialOffsetX = { width -> -(width * 0.3f).toInt() },
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessLow
                )
            ) + fadeIn(animationSpec = tween(300)) + scaleIn(initialScale = 0.95f)
        }
    }

    val exitTransition: (AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition) = {
        val initialIndex = getTabIndex(initialState.destination.route)
        val targetIndex = getTabIndex(targetState.destination.route)
        val isForward = targetIndex >= initialIndex

        if (isForward) {
            slideOutHorizontally(
                targetOffsetX = { width -> -(width * 0.3f).toInt() },
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessLow
                )
            ) + fadeOut(animationSpec = tween(300)) + scaleOut(targetScale = 0.95f)
        } else {
            slideOutHorizontally(
                targetOffsetX = { width -> (width * 0.3f).toInt() },
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessLow
                )
            ) + fadeOut(animationSpec = tween(300)) + scaleOut(targetScale = 0.95f)
        }
    }

    val popEnterTransition: (AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition) = enterTransition
    val popExitTransition: (AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition) = exitTransition
}
