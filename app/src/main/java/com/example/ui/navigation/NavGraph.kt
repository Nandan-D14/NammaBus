package com.example.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assistant
import androidx.compose.material.icons.filled.Commute
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.Report
import androidx.compose.material.icons.outlined.Assistant
import androidx.compose.material.icons.outlined.Commute
import androidx.compose.material.icons.outlined.Leaderboard
import androidx.compose.material.icons.outlined.Report
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ui.screens.AssistantScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ReportsScreen

sealed class Screen(val route: String, val title: String, val icon: ImageVector, val activeIcon: ImageVector) {
    object Home : Screen("home", "Live Tracking", Icons.Outlined.Commute, Icons.Filled.Commute)
    object Assistant : Screen("assistant", "AI Copilot", Icons.Outlined.Assistant, Icons.Filled.Assistant)
    object Reports : Screen("reports", "Reports", Icons.Outlined.Report, Icons.Filled.Report)
    object Profile : Screen("profile", "Community", Icons.Outlined.Leaderboard, Icons.Filled.Leaderboard)
}

val bottomNavItems = listOf(
    Screen.Home,
    Screen.Assistant,
    Screen.Reports,
    Screen.Profile
)

@Composable
fun MainAppGraph() {
    val navController = rememberNavController()

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = com.example.ui.theme.BackgroundLight
            ) {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination
                bottomNavItems.forEach { screen ->
                    val selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true
                    NavigationBarItem(
                        icon = { Icon(if (selected) screen.activeIcon else screen.icon, contentDescription = screen.title) },
                        label = { Text(screen.title) },
                        selected = selected,
                        colors = androidx.compose.material3.NavigationBarItemDefaults.colors(
                            selectedIconColor = com.example.ui.theme.NavSelectedIcon,
                            unselectedIconColor = com.example.ui.theme.TextSecondary,
                            selectedTextColor = com.example.ui.theme.TextPrimary,
                            unselectedTextColor = com.example.ui.theme.TextSecondary,
                            indicatorColor = com.example.ui.theme.NavIndicator
                        ),
                        onClick = {
                            navController.navigate(screen.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Home.route) { 
                HomeScreen(
                    onNavigateToAssistant = {
                        navController.navigate(Screen.Assistant.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
            composable(Screen.Assistant.route) { AssistantScreen() }
            composable(Screen.Reports.route) { ReportsScreen() }
            composable(Screen.Profile.route) { ProfileScreen() }
        }
    }
}
