package com.devboard.android.presentation.navigation

import androidx.compose.runtime.*
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.*

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Register : Screen("register")
    object Dashboard : Screen("dashboard")
    object Tasks : Screen("tasks")
    object Snippets : Screen("snippets")
    object Goals : Screen("goals")
}

sealed class BottomNavItem(val screen: Screen, val label: String, val iconName: String) {
    object Dashboard : BottomNavItem(Screen.Dashboard, "Dashboard", "dashboard")
    object Tasks : BottomNavItem(Screen.Tasks, "Tasks", "task")
    object Snippets : BottomNavItem(Screen.Snippets, "Snippets", "code")
    object Goals : BottomNavItem(Screen.Goals, "Goals", "flag")
}

val bottomNavItems = listOf(
    BottomNavItem.Dashboard,
    BottomNavItem.Tasks,
    BottomNavItem.Snippets,
    BottomNavItem.Goals
)

fun NavHostController.navigateSingleTop(route: String) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
