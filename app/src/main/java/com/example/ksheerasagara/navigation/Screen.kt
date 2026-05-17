package com.example.ksheerasagara.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String, val label: String, val icon: ImageVector) {
    object Dashboard : Screen("dashboard", "Dashboard", Icons.Filled.Dashboard)
    object Income    : Screen("income",    "Income",    Icons.Filled.WaterDrop)
    object Expenses  : Screen("expenses",  "Expenses",  Icons.Filled.Receipt)
    object Cows      : Screen("cows",      "Cows",      Icons.Filled.Pets)
    object Summary   : Screen("summary",   "Summary",   Icons.Filled.Summarize)

    companion object {
        val bottomNavItems = listOf(Dashboard, Income, Expenses, Cows, Summary)
    }
}
