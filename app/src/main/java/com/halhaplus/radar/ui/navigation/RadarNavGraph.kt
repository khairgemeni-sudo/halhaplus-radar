package com.halhaplus.radar.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Rule
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.halhaplus.radar.di.AppContainer
import com.halhaplus.radar.ui.screens.DashboardScreen
import com.halhaplus.radar.ui.screens.HuntLogScreen
import com.halhaplus.radar.ui.screens.RulesScreen
import com.halhaplus.radar.ui.screens.SettingsScreen
import com.halhaplus.radar.ui.theme.RadarBackground
import com.halhaplus.radar.ui.theme.RadarPrimary
import com.halhaplus.radar.ui.theme.RadarPrimaryContainer
import com.halhaplus.radar.ui.theme.RadarSurface
import com.halhaplus.radar.ui.theme.RadarTextSecondary
import com.halhaplus.radar.ui.viewmodel.DashboardViewModel
import com.halhaplus.radar.ui.viewmodel.HuntLogViewModel
import com.halhaplus.radar.ui.viewmodel.RulesViewModel
import com.halhaplus.radar.ui.viewmodel.SettingsViewModel

sealed class RadarDestination(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    data object Dashboard : RadarDestination("dashboard", "لوحة التحكم", Icons.Rounded.Dashboard)
    data object HuntLog : RadarDestination("hunt_log", "سجل الصيد", Icons.Rounded.History)
    data object Rules : RadarDestination("rules", "القواعد", Icons.Rounded.Rule)
    data object Settings : RadarDestination("settings", "الإعدادات", Icons.Rounded.Settings)
}

@Composable
fun HalhaPlusRadarApp(appContainer: AppContainer) {
    val navController = rememberNavController()
    val destinations = listOf(
        RadarDestination.Dashboard,
        RadarDestination.HuntLog,
        RadarDestination.Rules,
        RadarDestination.Settings
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    Scaffold(
        containerColor = RadarBackground,
        bottomBar = {
            NavigationBar(containerColor = RadarSurface) {
                destinations.forEach { destination ->
                    val selected = currentRoute == destination.route
                    NavigationBarItem(
                        selected = selected,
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
                            Icon(
                                imageVector = destination.icon,
                                contentDescription = destination.label
                            )
                        },
                        label = { Text(text = destination.label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = RadarPrimary,
                            selectedTextColor = RadarPrimary,
                            indicatorColor = RadarPrimaryContainer,
                            unselectedIconColor = RadarTextSecondary,
                            unselectedTextColor = RadarTextSecondary
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = RadarDestination.Dashboard.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(RadarDestination.Dashboard.route) {
                val vm: DashboardViewModel = viewModel(
                    factory = DashboardViewModel.factory(appContainer.repository)
                )
                DashboardScreen(
                    viewModel = vm,
                    actionExecutor = appContainer.actionExecutor
                )
            }
            composable(RadarDestination.HuntLog.route) {
                val vm: HuntLogViewModel = viewModel(
                    factory = HuntLogViewModel.factory(appContainer.repository)
                )
                HuntLogScreen(
                    viewModel = vm,
                    actionExecutor = appContainer.actionExecutor
                )
            }
            composable(RadarDestination.Rules.route) {
                val vm: RulesViewModel = viewModel(
                    factory = RulesViewModel.factory(appContainer.repository)
                )
                RulesScreen(viewModel = vm)
            }
            composable(RadarDestination.Settings.route) {
                val vm: SettingsViewModel = viewModel(
                    factory = SettingsViewModel.factory(
                        repository = appContainer.repository,
                        alertDispatcher = appContainer.alertDispatcher
                    )
                )
                SettingsScreen(viewModel = vm)
            }
        }
    }
}
