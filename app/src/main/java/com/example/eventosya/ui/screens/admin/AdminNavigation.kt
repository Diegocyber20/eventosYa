package com.example.eventosya.ui.screens.admin

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Event
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.eventosya.data.preferences.ThemePreferences

sealed class AdminScreen(val route: String, val title: String, val icon: ImageVector) {
    object Home : AdminScreen("admin_home", "Eventos", Icons.Default.Event)
    object Tickets : AdminScreen("admin_tickets", "Tickets", Icons.Default.ConfirmationNumber)
    object Profile : AdminScreen("admin_profile", "Perfil", Icons.Default.AccountCircle)
}

@Composable
fun AdminNavigation(onLogout: () -> Unit) {
    val navController = rememberNavController()
    val items = listOf(AdminScreen.Home, AdminScreen.Tickets, AdminScreen.Profile)
    val context = LocalContext.current
    val prefs = remember { ThemePreferences(context) }

    BoxWithConstraints {
        val useRail = maxWidth >= 600.dp
        
        Row(modifier = Modifier.fillMaxSize()) {
            if (useRail) {
                AdminNavRail(navController, items)
            }
            
            Scaffold(
                bottomBar = {
                    if (!useRail) {
                        AdminBottomBar(navController, items)
                    }
                }
            ) { padding ->
                NavHost(
                    navController = navController,
                    startDestination = AdminScreen.Home.route,
                    modifier = Modifier.padding(padding)
                ) {
                    composable(AdminScreen.Home.route) { 
                        val homeViewModel: AdminHomeViewModel = viewModel()
                        AdminHomeScreen(viewModel = homeViewModel)
                    }
                    composable(AdminScreen.Tickets.route) { 
                        val ticketsViewModel: AdminTicketsViewModel = viewModel()
                        AdminTicketsScreen(viewModel = ticketsViewModel)
                    }
                    composable(AdminScreen.Profile.route) { 
                        AdminProfileScreen(prefs = prefs, onLogout = onLogout)
                    }
                }
            }
        }
    }
}

@Composable
fun AdminBottomBar(navController: androidx.navigation.NavHostController, items: List<AdminScreen>) {
    NavigationBar {
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentDestination = navBackStackEntry?.destination
        items.forEach { screen ->
            NavigationBarItem(
                icon = { Icon(screen.icon, contentDescription = null) },
                label = { Text(screen.title) },
                selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                onClick = {
                    navController.navigate(screen.route) {
                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }
    }
}

@Composable
fun AdminNavRail(navController: androidx.navigation.NavHostController, items: List<AdminScreen>) {
    NavigationRail {
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentDestination = navBackStackEntry?.destination
        items.forEach { screen ->
            NavigationRailItem(
                icon = { Icon(screen.icon, contentDescription = null) },
                label = { Text(screen.title) },
                selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                onClick = {
                    navController.navigate(screen.route) {
                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }
    }
}
