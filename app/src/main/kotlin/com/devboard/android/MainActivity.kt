package com.devboard.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.devboard.android.presentation.navigation.*
import com.devboard.android.presentation.screens.auth.LoginScreen
import com.devboard.android.presentation.screens.auth.RegisterScreen
import com.devboard.android.presentation.screens.dashboard.DashboardScreen
import com.devboard.android.presentation.screens.goals.GoalsScreen
import com.devboard.android.presentation.screens.snippets.SnippetsScreen
import com.devboard.android.presentation.screens.tasks.TasksScreen
import com.devboard.android.presentation.theme.DevBoardTheme
import com.devboard.android.presentation.viewmodel.AuthViewModel
import org.koin.androidx.compose.koinViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DevBoardTheme {
                DevBoardMainApp()
            }
        }
    }
}

@Composable
fun DevBoardMainApp() {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = koinViewModel()
    val authState by authViewModel.uiState.collectAsState()

    val startDestination = if (authState.isLoggedIn) Screen.Dashboard.route else Screen.Login.route

    val mainScreens = listOf(Screen.Dashboard.route, Screen.Tasks.route, Screen.Snippets.route, Screen.Goals.route)
    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route

    Scaffold(
        bottomBar = {
            if (currentRoute in mainScreens) {
                NavigationBar {
                    bottomNavItems.forEach { item ->
                        val icon: ImageVector = when (item) {
                            BottomNavItem.Dashboard -> Icons.Default.Dashboard
                            BottomNavItem.Tasks -> Icons.Default.Task
                            BottomNavItem.Snippets -> Icons.Default.Code
                            BottomNavItem.Goals -> Icons.Default.Flag
                        }
                        NavigationBarItem(
                            icon = { Icon(icon, item.label) },
                            label = { Text(item.label) },
                            selected = currentRoute == item.screen.route,
                            onClick = { navController.navigateSingleTop(item.screen.route) }
                        )
                    }
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(padding)
        ) {
            composable(Screen.Login.route) {
                LoginScreen(
                    onNavigateToRegister = { navController.navigate(Screen.Register.route) },
                    onLoginSuccess = {
                        navController.navigate(Screen.Dashboard.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    }
                )
            }
            composable(Screen.Register.route) {
                RegisterScreen(
                    onNavigateToLogin = { navController.popBackStack() },
                    onRegisterSuccess = {
                        navController.navigate(Screen.Dashboard.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    }
                )
            }
            composable(Screen.Dashboard.route) {
                DashboardScreen(onLogout = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                })
            }
            composable(Screen.Tasks.route) { TasksScreen() }
            composable(Screen.Snippets.route) { SnippetsScreen() }
            composable(Screen.Goals.route) { GoalsScreen() }
        }
    }
}
