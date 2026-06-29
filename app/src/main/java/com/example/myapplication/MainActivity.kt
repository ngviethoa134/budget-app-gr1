package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.myapplication.navigation.Screen
import com.example.myapplication.ui.*
import com.example.myapplication.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Request SMS permissions
        val permissions = arrayOf(
            android.Manifest.permission.RECEIVE_SMS,
            android.Manifest.permission.READ_SMS
        )
        androidx.core.app.ActivityCompat.requestPermissions(this, permissions, 101)

        setContent {
            MyApplicationTheme {
                AppNavigation()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    // Logic to show/hide bottom bar and top bar
    val currentRoute = currentDestination?.route
    val isBottomNavItem = Screen.bottomNavItems.any { it.route == currentRoute }
    val showNavigationBars = isBottomNavItem

    // Shared state for screens that need the FAB
    var showBudgetAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            if (showNavigationBars) {
                TopAppBar(
                    title = { 
                        val title = Screen.bottomNavItems.find { it.route == currentRoute }?.title ?: "Budget Tracker"
                        Text(title) 
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        titleContentColor = MaterialTheme.colorScheme.primary,
                    )
                )
            }
        },
        bottomBar = {
            if (showNavigationBars) {
                NavigationBar {
                    Screen.bottomNavItems.forEach { screen ->
                        NavigationBarItem(
                            icon = { Icon(screen.icon!!, contentDescription = null) },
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
        },
        floatingActionButton = {
            if (currentRoute == Screen.Budget.route) {
                FloatingActionButton(onClick = { showBudgetAddDialog = true }) {
                    Icon(Icons.Default.Add, contentDescription = "Add Transaction")
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController, 
            startDestination = Screen.Splash.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Splash.route) {
                SplashScreen(onNavigate = { route ->
                    navController.navigate(route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                })
            }
            composable(Screen.Auth.route) { 
                AuthScreen(onAuthSuccess = { 
                    navController.navigate(Screen.Budget.route) {
                        popUpTo(Screen.Auth.route) { inclusive = true }
                    }
                }) 
            }
            composable(Screen.Budget.route) { 
                BudgetScreen(
                    showAddDialog = showBudgetAddDialog,
                    onDismissDialog = { showBudgetAddDialog = false }
                ) 
            }
            composable(Screen.History.route) { HistoryScreen() }
            composable(Screen.Reports.route) { 
                ReportScreen(
                    onNavigateToSummary = { navController.navigate(Screen.MonthlySummary.route) }
                ) 
            }
            composable(Screen.Profile.route) { 
                ProfileScreen(onLogout = {
                    navController.navigate(Screen.Auth.route) {
                        popUpTo(0) { inclusive = true }
                    }
                })
            }
            composable(Screen.MonthlySummary.route) {
                MonthlySummaryScreen(onBack = { navController.popBackStack() })
            }
        }
    }
}
