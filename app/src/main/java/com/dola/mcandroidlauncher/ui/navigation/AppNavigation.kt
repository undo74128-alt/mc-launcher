package com.dola.mcandroidlauncher.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Style
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.dola.mcandroidlauncher.ui.screens.AccountsScreen
import com.dola.mcandroidlauncher.ui.screens.HomeScreen
import com.dola.mcandroidlauncher.ui.screens.ModLoadersScreen
import com.dola.mcandroidlauncher.ui.screens.SettingsScreen
import com.dola.mcandroidlauncher.ui.screens.VersionsScreen
import com.dola.mcandroidlauncher.ui.viewmodel.LauncherViewModel

private data class Destination(
    val route: String,
    val label: String,
    val icon: @Composable () -> Unit
)

@Composable
fun AppNavigation(viewModel: LauncherViewModel = viewModel()) {
    val navController = rememberNavController()
    val destinations = listOf(
        Destination("home", "Trang chủ") { Icon(Icons.Default.Home, contentDescription = null) },
        Destination("accounts", "Tài khoản") { Icon(Icons.Default.AccountCircle, contentDescription = null) },
        Destination("versions", "Phiên bản") { Icon(Icons.Default.Menu, contentDescription = null) },
        Destination("mods", "Mod") { Icon(Icons.Default.Style, contentDescription = null) },
        Destination("settings", "Cài đặt") { Icon(Icons.Default.Settings, contentDescription = null) }
    )
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    Scaffold(bottomBar = {
        NavigationBar {
            destinations.forEach { destination ->
                NavigationBarItem(
                    selected = currentRoute == destination.route,
                    onClick = {
                        navController.navigate(destination.route) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    icon = destination.icon,
                    label = { Text(destination.label) }
                )
            }
        }
    }) { padding ->
        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier.padding(padding)
        ) {
            composable("home") { HomeScreen(viewModel) }
            composable("accounts") { AccountsScreen(viewModel) }
            composable("versions") { VersionsScreen(viewModel) }
            composable("mods") { ModLoadersScreen(viewModel) }
            composable("settings") { SettingsScreen(viewModel) }
        }
    }
}
