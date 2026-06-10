package com.deepfocus.app.ui.screens.main

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.deepfocus.app.ui.screens.tabs.BlockAppsScreen
import com.deepfocus.app.ui.screens.tabs.HomeScreen
import com.deepfocus.app.ui.screens.tabs.SimpleModeScreen
import com.deepfocus.app.ui.screens.tabs.TasksScreen

@Composable
fun MainScreen() {
    val navController = rememberNavController()
    val items = listOf(
        Screen.Home,
        Screen.Block,
        Screen.Tasks,
        Screen.Simple
    )

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = androidx.compose.ui.graphics.Color(0xFF1A1A1C)
            ) {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination
                items.forEach { screen ->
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
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = androidx.compose.ui.graphics.Color(0xFF1D5D8B),
                            selectedTextColor = androidx.compose.ui.graphics.Color(0xFFF4F4F5),
                            unselectedIconColor = androidx.compose.ui.graphics.Color(0xFFA1A1AA),
                            unselectedTextColor = androidx.compose.ui.graphics.Color(0xFFA1A1AA),
                            indicatorColor = androidx.compose.ui.graphics.Color.Transparent
                        )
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
            composable(Screen.Home.route) { HomeScreen() }
            composable(Screen.Block.route) { BlockAppsScreen() }
            composable(Screen.Tasks.route) { TasksScreen() }
            composable(Screen.Simple.route) { SimpleModeScreen() }
        }
    }
}

sealed class Screen(val route: String, val title: String, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    object Home : Screen("home", "Home", Icons.Filled.Home)
    object Block : Screen("block", "Block", Icons.Filled.Block)
    object Tasks : Screen("tasks", "Tasks", Icons.Filled.List)
    object Simple : Screen("simple", "Simple", Icons.Filled.Phone)
}