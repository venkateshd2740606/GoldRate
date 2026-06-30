package com.goldrate.presentation.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.goldrate.presentation.ui.screens.*

sealed class GoldRateRoute(val route: String, val label: String) {
    data object Dashboard : GoldRateRoute("dashboard", "Rates")
    data object Calculator : GoldRateRoute("calculator", "Calculator")
    data object History : GoldRateRoute("history", "History")
    data object Settings : GoldRateRoute("settings", "Settings")
}

@Composable
fun GoldRateNavHost() {
    val navController = rememberNavController()
    val items = listOf(
        GoldRateRoute.Dashboard,
        GoldRateRoute.Calculator,
        GoldRateRoute.History,
        GoldRateRoute.Settings
    )
    val backStack by navController.currentBackStackEntryAsState()
    val current = backStack?.destination?.route

    Scaffold(
        bottomBar = {
            NavigationBar {
                items.forEach { route ->
                    NavigationBarItem(
                        selected = current == route.route,
                        onClick = {
                            navController.navigate(route.route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = {
                            Icon(
                                when (route) {
                                    GoldRateRoute.Dashboard -> Icons.Default.TrendingUp
                                    GoldRateRoute.Calculator -> Icons.Default.Calculate
                                    GoldRateRoute.History -> Icons.Default.History
                                    GoldRateRoute.Settings -> Icons.Default.Settings
                                },
                                route.label
                            )
                        },
                        label = { Text(route.label) }
                    )
                }
            }
        }
    ) { padding ->
        NavHost(
            navController,
            startDestination = GoldRateRoute.Dashboard.route,
            Modifier.padding(padding)
        ) {
            composable(GoldRateRoute.Dashboard.route) { RatesDashboardScreen() }
            composable(GoldRateRoute.Calculator.route) { GoldCalculatorScreen() }
            composable(GoldRateRoute.History.route) { PriceHistoryScreen() }
            composable(GoldRateRoute.Settings.route) { GoldRateSettingsScreen() }
        }
    }
}
