package com.example.capitallog.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.capitallog.ui.screens.AddTransactionRoute
import com.example.capitallog.ui.screens.InvestmentCalculatorRoute
import com.example.capitallog.ui.screens.TransactionDetailRoute
import com.example.capitallog.ui.screens.TransactionsRoute
import com.example.capitallog.ui.screens.TransactionsViewModel

// Названия маршрутов между экранами.
private object Routes {
    const val Transactions = "transactions"
    const val Add = "add"
    const val Investment = "investment"

    // Имя аргумента, который передаём экрану деталей.
    const val DetailArgument = "transactionId"
    const val Detail = "detail/{$DetailArgument}"

    // Собираем маршрут для конкретной операции.
    fun detail(id: String) = "detail/$id"
}

@Composable
fun FinTrackerApp() {
    // Управляет переходами и историей экранов.
    val navController = rememberNavController()

    // Получаем одну общую ViewModel для этих экранов.
    // viewModel() сохраняет её при повороте Activity.
    // При перерисовке Compose новый экземпляр не создаётся.
    val transactionsViewModel: TransactionsViewModel = viewModel()

    NavHost(
        navController = navController,
        startDestination = Routes.Transactions,
    ) {
        composable(Routes.Transactions) {
            // Route получает состояние из ViewModel
            // и передаёт его вместе с событиями в экран.
            TransactionsRoute(
                viewModel = transactionsViewModel,
                onTransactionClick = { id ->
                    navController.navigate(Routes.detail(id))
                },
                onAddClick = {
                    navController.navigate(Routes.Add)
                },
                onInvestmentClick = {
                    navController.navigate(Routes.Investment)
                },
            )
        }

        composable(
            route = Routes.Detail,
            arguments = listOf(
                navArgument(Routes.DetailArgument) {
                    type = NavType.StringType
                }
            ),
        ) { backStackEntry ->
            // Получаем ID из адреса экрана.
            val id = backStackEntry.arguments
                ?.getString(Routes.DetailArgument)

            TransactionDetailRoute(
                viewModel = transactionsViewModel,
                transactionId = id,

                onBack = {
                    navController.popBackStack()
                },

                // Пока сохраняем существующее поведение:
                // кнопка Edit открывает форму добавления.
                onEdit = {
                    navController.navigate(Routes.Add)
                },
            )
        }

        composable(Routes.Add) {
            AddTransactionRoute(
                onBack = {
                    navController.popBackStack()
                },
                onSave = { transaction ->
                    // Передаём новую операцию во ViewModel.
                    // Она добавит её через Repository
                    // и обновит состояние списка.
                    transactionsViewModel.onAddTransaction(transaction)

                    // Возвращаемся к списку операций.
                    navController.popBackStack(
                        Routes.Transactions,
                        inclusive = false,
                    )
                },
            )
        }

        composable(Routes.Investment) {
            InvestmentCalculatorRoute(
                onBack = {
                    navController.popBackStack()
                },
            )
        }
    }
}
