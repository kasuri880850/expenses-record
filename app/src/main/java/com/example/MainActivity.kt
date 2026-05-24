package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import androidx.compose.ui.unit.dp
import com.example.ui.ExpenseViewModel
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val navController = rememberNavController()
                val currentBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = currentBackStackEntry?.destination?.route

                // Instantiate ExpenseViewModel
                val expenseViewModel: ExpenseViewModel = viewModel()

                // Only show bottom navigation on main, standard flow destinations
                val showBottomBar = currentRoute in listOf("dashboard", "history", "reports", "settings")

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        if (showBottomBar) {
                            NavigationBar(
                                modifier = Modifier.testTag("app_bottom_bar")
                            ) {
                                NavigationBarItem(
                                    selected = currentRoute == "dashboard",
                                    onClick = {
                                        navController.navigate("dashboard") {
                                            popUpTo("dashboard") { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    icon = { Icon(Icons.Rounded.Home, contentDescription = "Home") },
                                    label = { Text("Home") },
                                    modifier = Modifier.testTag("nav_btn_home")
                                )
                                NavigationBarItem(
                                    selected = currentRoute == "history",
                                    onClick = {
                                        navController.navigate("history") {
                                            popUpTo("dashboard") { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    icon = { Icon(Icons.Rounded.ListAlt, contentDescription = "Ledger") },
                                    label = { Text("Ledger") },
                                    modifier = Modifier.testTag("nav_btn_ledger")
                                )
                                NavigationBarItem(
                                    selected = currentRoute == "add_expense",
                                    onClick = {
                                        navController.navigate("add_expense") // Open in-focus full form
                                    },
                                    icon = { Icon(Icons.Rounded.AddCircle, contentDescription = "Record") },
                                    label = { Text("Record") },
                                    modifier = Modifier.testTag("nav_btn_record")
                                )
                                NavigationBarItem(
                                    selected = currentRoute == "reports",
                                    onClick = {
                                        navController.navigate("reports") {
                                            popUpTo("dashboard") { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    icon = { Icon(Icons.Rounded.PieChart, contentDescription = "Reports") },
                                    label = { Text("Reports") },
                                    modifier = Modifier.testTag("nav_btn_reports")
                                )
                                NavigationBarItem(
                                    selected = currentRoute == "settings",
                                    onClick = {
                                        navController.navigate("settings") {
                                            popUpTo("dashboard") { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    icon = { Icon(Icons.Rounded.Settings, contentDescription = "Settings") },
                                    label = { Text("Settings") },
                                    modifier = Modifier.testTag("nav_btn_settings")
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = "splash",
                        modifier = Modifier.padding(
                            top = innerPadding.calculateTopPadding(),
                            bottom = if (showBottomBar) innerPadding.calculateBottomPadding() else 0.dp
                        )
                    ) {
                        composable("splash") {
                            SplashScreen(navController = navController)
                        }
                        composable("dashboard") {
                            DashboardScreen(
                                navController = navController,
                                viewModel = expenseViewModel
                            )
                        }
                        composable("add_expense") {
                            AddExpenseScreen(
                                navController = navController,
                                viewModel = expenseViewModel
                            )
                        }
                        composable(
                            route = "edit_expense/{transactionId}",
                            arguments = listOf(
                                navArgument("transactionId") { type = NavType.IntType }
                            )
                        ) { backStackEntry ->
                            val txId = backStackEntry.arguments?.getInt("transactionId") ?: 0
                            EditExpenseScreen(
                                navController = navController,
                                viewModel = expenseViewModel,
                                transactionId = txId
                            )
                        }
                        composable("history") {
                            HistoryScreen(
                                navController = navController,
                                viewModel = expenseViewModel
                            )
                        }
                        composable("reports") {
                            ReportsScreen(
                                navController = navController,
                                viewModel = expenseViewModel
                            )
                        }
                        composable("settings") {
                            SettingsScreen(
                                navController = navController,
                                viewModel = expenseViewModel
                            )
                        }
                    }
                }
            }
        }
    }
}
