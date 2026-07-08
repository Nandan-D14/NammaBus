package com.example.ui.navigation

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
    object Home : Screen("home", "Tracking", Icons.Outlined.Commute, Icons.Filled.Commute)
    object Assistant : Screen("assistant", "Copilot", Icons.Outlined.Assistant, Icons.Filled.Assistant)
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
            // Elegant floating nav dock layout with generous side padding
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.Transparent)
                    .padding(horizontal = 20.dp, vertical = 14.dp)
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(
                            elevation = 16.dp,
                            shape = RoundedCornerShape(24.dp),
                            clip = false,
                            ambientColor = Color.Black.copy(alpha = 0.25f),
                            spotColor = com.example.ui.theme.ThemeSecondary.copy(alpha = 0.35f)
                        ),
                    shape = RoundedCornerShape(24.dp),
                    color = Color.White.copy(alpha = 0.92f), // Glass translucent white base
                    border = BorderStroke(
                        width = 1.dp,
                        color = Color.White.copy(alpha = 0.6f)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val navBackStackEntry by navController.currentBackStackEntryAsState()
                        val currentDestination = navBackStackEntry?.destination
                        bottomNavItems.forEach { screen ->
                            val selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true
                            CustomNavDockItem(
                                screen = screen,
                                selected = selected,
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
                    onNavigateToReports = { navController.navigate(Screen.Reports.route) { launchSingleTop = true; restoreState = true } },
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

@Composable
fun RowScope.CustomNavDockItem(
    screen: Screen,
    selected: Boolean,
    onClick: () -> Unit
) {
    val haptic = LocalHapticFeedback.current

    // Spring interpolation for background color transitions
    val backgroundColor by animateColorAsState(
        targetValue = if (selected) com.example.ui.theme.NavIndicator else Color.Transparent,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "bg_color"
    )

    // Smooth color change for icons and text
    val contentColor by animateColorAsState(
        targetValue = if (selected) com.example.ui.theme.NavSelectedIcon else com.example.ui.theme.TextSecondary,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "content_color"
    )

    // Bouncy scale feedback when selected
    val scale by animateFloatAsState(
        targetValue = if (selected) 1.06f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "scale"
    )

    Box(
        modifier = Modifier
            .weight(1f)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(18.dp))
            .background(backgroundColor)
            .clickable {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            }
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = if (selected) screen.activeIcon else screen.icon,
                contentDescription = screen.title,
                tint = contentColor,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = screen.title,
                color = contentColor,
                fontSize = 11.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1
            )
        }
    }
}
