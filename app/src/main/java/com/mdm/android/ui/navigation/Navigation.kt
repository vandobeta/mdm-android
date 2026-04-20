package com.mdm.android.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.mdm.android.ui.screens.apps.AppsScreen
import com.mdm.android.ui.screens.apps.AppsViewModel
import com.mdm.android.ui.screens.dashboard.DashboardScreen
import com.mdm.android.ui.screens.dashboard.DashboardViewModel
import com.mdm.android.ui.screens.deviceinfo.DeviceInfoScreen
import com.mdm.android.ui.screens.deviceinfo.DeviceInfoViewModel
import com.mdm.android.ui.screens.settings.SettingsScreen
import com.mdm.android.ui.screens.settings.SettingsViewModel

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    object Dashboard : Screen("dashboard", "Dashboard", Icons.Default.Dashboard)
    object DeviceInfo : Screen("deviceinfo", "Device", Icons.Default.Info)
    object Apps : Screen("apps", "Apps", Icons.Default.Apps)
    object Settings : Screen("settings", "Settings", Icons.Default.Settings)
}

val bottomNavItems = listOf(
    Screen.Dashboard,
    Screen.DeviceInfo,
    Screen.Apps,
    Screen.Settings
)

@Composable
fun MDMNavHost() {
    val navController = rememberNavController()
    
    Scaffold(
        bottomBar = {
            NavigationBar {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination
                
                bottomNavItems.forEach { screen ->
                    NavigationBarItem(
                        icon = { Icon(screen.icon, contentDescription = screen.title) },
                        label = { Text(screen.title) },
                        selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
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
            startDestination = Screen.Dashboard.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Dashboard.route) { 
                val viewModel: DashboardViewModel = hiltViewModel()
                DashboardScreen(viewModel) 
            }
            composable(Screen.DeviceInfo.route) { 
                val viewModel: DeviceInfoViewModel = hiltViewModel()
                DeviceInfoScreen(viewModel) 
            }
            composable(Screen.Apps.route) { 
                val viewModel: AppsViewModel = hiltViewModel()
                AppsScreen(viewModel) 
            }
            composable(Screen.Settings.route) { 
                val viewModel: SettingsViewModel = hiltViewModel()
                SettingsScreen(viewModel) 
            }
        }
    }
}