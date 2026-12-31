package com.tom.intentio.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.tom.intentio.data.TrackingRepository
import com.tom.intentio.ui.daily.DailyEntryScreen
import com.tom.intentio.ui.reports.ReportsScreen
import com.tom.intentio.ui.settings.SettingsScreen

private enum class AppDestination(val route: String, val label: String) {
    DAILY("daily", "Daily entry"),
    REPORTS("reports", "Progress"),
    SETTINGS("settings", "Settings")
}

@Composable
fun IntentioApp(repository: TrackingRepository) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 0.dp
            ) {
                AppDestination.entries.forEach { destination ->
                    NavigationBarItem(
                        selected = currentRoute == destination.route,
                        onClick = {
                            navController.navigate(destination.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = {
                            val image = when (destination) {
                                AppDestination.DAILY -> Icons.Outlined.CalendarToday
                                AppDestination.REPORTS -> Icons.Outlined.BarChart
                                AppDestination.SETTINGS -> Icons.Outlined.Settings
                            }
                            Icon(imageVector = image, contentDescription = destination.label)
                        },
                        label = { Text(destination.label) },
                        alwaysShowLabel = true,
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        modifier = Modifier.testTag("nav-${destination.route}")
                    )
                }
            }
        }
    ) { contentPadding ->
        NavHost(
            navController = navController,
            startDestination = AppDestination.DAILY.route,
            modifier = Modifier.padding(contentPadding)
        ) {
            composable(AppDestination.DAILY.route) { DailyEntryScreen(repository) }
            composable(AppDestination.REPORTS.route) { ReportsScreen(repository) }
            composable(AppDestination.SETTINGS.route) { SettingsScreen(repository) }
        }
    }
}