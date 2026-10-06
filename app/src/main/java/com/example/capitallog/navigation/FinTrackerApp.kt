package com.example.capitallog.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.capitallog.data.sampleTransactions
import com.example.capitallog.ui.screens.AddTransactionScreen
import com.example.capitallog.ui.screens.InvestmentCalculatorScreen
import com.example.capitallog.ui.screens.TransactionDetailScreen
import com.example.capitallog.ui.screens.TransactionsScreen

private object Routes {
    const val Transactions = "transactions"
    const val Add = "add"
    const val Investment = "investment"
    const val DetailArgument = "transactionId"
    const val Detail = "detail/{$DetailArgument}"

    fun detail(id: String) = "detail/$id"
}

@Composable
fun FinTrackerApp() {
    val navController = rememberNavController()
    // This observable list is the single source of truth for the current session.
    var transactions by remember { mutableStateOf(sampleTransactions) }

    NavHost(navController = navController, startDestination = Routes.Transactions) {
        composable(Routes.Transactions) {
            TransactionsScreen(
                transactions = transactions,
                // The selected transaction ID becomes part of the detail route.
                onTransactionClick = { id -> navController.navigate(Routes.detail(id)) },
                onAddClick = { navController.navigate(Routes.Add) },
                onInvestmentClick = { navController.navigate(Routes.Investment) },
            )
        }
        composable(
            route = Routes.Detail,
            arguments = listOf(navArgument(Routes.DetailArgument) { type = NavType.StringType }),
        ) { backStackEntry ->
            // Read the ID from navigation and find the matching transaction.
            val id = backStackEntry.arguments?.getString(Routes.DetailArgument)
            TransactionDetailScreen(
                transaction = transactions.find { it.id == id },
                onBack = { navController.popBackStack() },
                onEdit = { navController.navigate(Routes.Add) },
            )
        }
        composable(Routes.Add) {
            AddTransactionScreen(
                onBack = { navController.popBackStack() },
                onSave = { transaction ->
                    // Replacing the list value triggers Compose recomposition.
                    transactions = listOf(transaction) + transactions
                    navController.popBackStack(Routes.Transactions, inclusive = false)
                },
            )
        }
        composable(Routes.Investment) {
            InvestmentCalculatorScreen(onBack = { navController.popBackStack() })
        }
    }
}
