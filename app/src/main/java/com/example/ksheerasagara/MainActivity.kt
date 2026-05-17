package com.example.ksheerasagara

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ksheerasagara.navigation.Screen
import com.example.ksheerasagara.ui.screens.*
import com.example.ksheerasagara.ui.theme.*
import com.example.ksheerasagara.ui.viewmodel.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val repo = (application as KsheeraApp).repository
        setContent {
            KsheeraSagaraTheme {
                KsheeraApp(repo)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun KsheeraApp(repo: com.example.ksheerasagara.data.repository.DairyRepository) {
    val navController = rememberNavController()

    val dashboardVm: DashboardViewModel = viewModel(factory = DashboardViewModel.Factory(repo))
    val incomeVm:    IncomeViewModel    = viewModel(factory = IncomeViewModel.Factory(repo))
    val expenseVm:   ExpenseViewModel   = viewModel(factory = ExpenseViewModel.Factory(repo))
    val cowsVm:      CowsViewModel      = viewModel(factory = CowsViewModel.Factory(repo))

    Scaffold(
        containerColor = BackgroundDark,
        bottomBar = {
            val navBackStack by navController.currentBackStackEntryAsState()
            val currentDest = navBackStack?.destination

            NavigationBar(
                containerColor = SurfaceDark,
                contentColor   = OnDark,
                tonalElevation = 0.dp
            ) {
                Screen.bottomNavItems.forEach { screen ->
                    val selected = currentDest?.hierarchy?.any { it.route == screen.route } == true
                    NavigationBarItem(
                        selected = selected,
                        onClick  = {
                            navController.navigate(screen.route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState    = true
                            }
                        },
                        icon  = {
                            Icon(
                                imageVector = screen.icon,
                                contentDescription = screen.label,
                                modifier = Modifier.size(22.dp)
                            )
                        },
                        label = { Text(screen.label, style = MaterialTheme.typography.labelSmall) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor   = GreenLight,
                            selectedTextColor   = GreenLight,
                            indicatorColor      = GreenLight.copy(alpha = 0.15f),
                            unselectedIconColor = OnDarkSecondary,
                            unselectedTextColor = OnDarkSecondary
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController    = navController,
            startDestination = Screen.Dashboard.route,
            modifier         = Modifier.padding(innerPadding)
        ) {
            composable(
                Screen.Dashboard.route,
                enterTransition = { fadeIn() },
                exitTransition  = { fadeOut() }
            ) { DashboardScreen(dashboardVm) }

            composable(
                Screen.Income.route,
                enterTransition = { fadeIn() },
                exitTransition  = { fadeOut() }
            ) { IncomeLogScreen(incomeVm) }

            composable(
                Screen.Expenses.route,
                enterTransition = { fadeIn() },
                exitTransition  = { fadeOut() }
            ) { ExpenseLogScreen(expenseVm) }

            composable(
                Screen.Cows.route,
                enterTransition = { fadeIn() },
                exitTransition  = { fadeOut() }
            ) { CowsScreen(cowsVm) }

            composable(
                Screen.Summary.route,
                enterTransition = { fadeIn() },
                exitTransition  = { fadeOut() }
            ) { SummaryScreen(dashboardVm) }
        }
    }
}