package com.example.myapplication.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.List
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String, val title: String = "", val icon: ImageVector? = null) {
    object Splash : Screen("splash")
    object Auth : Screen("auth")
    
    // Bottom Nav Tabs
    object Budget : Screen("budget", "Home", Icons.Default.Home)
    object History : Screen("history", "History", Icons.Default.List)
    object Reports : Screen("reports", "Reports", Icons.Default.Info)
    object Profile : Screen("profile", "Profile", Icons.Default.AccountCircle)
    
    // Sub-screens
    object MonthlySummary : Screen("monthly_summary")

    companion object {
        val bottomNavItems = listOf(Budget, History, Reports, Profile)
    }
}
