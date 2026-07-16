package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.data.database.FinanceDatabase
import com.example.data.repository.FinanceRepository
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.ConnectAccountScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.ReportScreen
import com.example.ui.screens.TransactionScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.FinanceViewModel
import com.example.ui.viewmodel.FinanceViewModelFactory

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Initialize Room Database and Repository
        val database = FinanceDatabase.getDatabase(applicationContext)
        val repository = FinanceRepository(database.financeDao())

        setContent {
            MyApplicationTheme {
                val navController = rememberNavController()
                
                // Get or create ViewModel with Factory
                val viewModel: FinanceViewModel by viewModels {
                    FinanceViewModelFactory(repository)
                }

                val currentUser by viewModel.currentUser.collectAsState()

                // Safe session routing observer
                val startDestination = if (currentUser == null) "auth" else "dashboard"

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = startDestination,
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable("auth") {
                            AuthScreen(
                                viewModel = viewModel,
                                onAuthSuccess = {
                                    navController.navigate("dashboard") {
                                        popUpTo("auth") { inclusive = true }
                                    }
                                }
                            )
                        }

                        composable("dashboard") {
                            // Guard routing
                            if (currentUser == null) {
                                navController.navigate("auth") {
                                    popUpTo("dashboard") { inclusive = true }
                                }
                            } else {
                                DashboardScreen(
                                    viewModel = viewModel,
                                    onNavigateToConnect = { navController.navigate("connect_account") },
                                    onNavigateToReports = { navController.navigate("reports") },
                                    onNavigateToTransactions = { navController.navigate("transactions") },
                                    onLogout = {
                                        navController.navigate("auth") {
                                            popUpTo("dashboard") { inclusive = true }
                                        }
                                    }
                                )
                            }
                        }

                        composable("connect_account") {
                            ConnectAccountScreen(
                                viewModel = viewModel,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable("reports") {
                            ReportScreen(
                                viewModel = viewModel,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable("transactions") {
                            TransactionScreen(
                                viewModel = viewModel,
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }
}
