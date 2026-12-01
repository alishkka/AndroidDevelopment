package com.example.capitallog.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.capitallog.presentation.auth.LoginRoute
import com.example.capitallog.presentation.auth.AuthViewModel
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.capitallog.domain.model.TransactionType
import com.example.capitallog.presentation.localization.AppLanguage
import com.example.capitallog.presentation.rates.ExchangeRatesRoute
import com.example.capitallog.presentation.screens.AddTransactionRoute
import com.example.capitallog.presentation.screens.InvestmentCalculatorRoute
import com.example.capitallog.presentation.screens.TransactionDetailRoute
import com.example.capitallog.presentation.screens.TransactionsRoute
import com.example.capitallog.presentation.screens.TransactionsViewModel
import org.koin.androidx.compose.koinViewModel

// Названия маршрутов между экранами.
private object Routes {
    const val Login = "login"
    const val Transactions = "transactions"
    // Тип операции передаём аргументом: плитки «Расход» и «Доход» открывают одну форму.
    const val AddArgument = "type"
    const val Add = "add/{$AddArgument}"
    const val Investment = "investment"
    const val Rates = "rates"
    const val EditArgument = "transactionId"
    const val Edit = "edit/{$EditArgument}"
    fun edit(id: String) = "edit/$id"

    // Имя аргумента, который передаём экрану деталей.
    const val DetailArgument = "transactionId"
    const val Detail = "detail/{$DetailArgument}"

    // Собираем маршрут для конкретной операции.
    fun detail(id: String) = "detail/$id"

    fun add(type: TransactionType) = "add/${type.name.lowercase()}"
}

@Composable
fun FinTrackerApp(
    language: AppLanguage,
    onLanguageChange: (AppLanguage) -> Unit,
    isDarkTheme: Boolean,
    onThemeToggle: () -> Unit,
    transactionsViewModel: TransactionsViewModel = koinViewModel(),
    authViewModel: AuthViewModel = koinViewModel(),
) {
    // Управляет переходами и историей экранов.
    val navController = rememberNavController()
    // Берём owner Activity до NavHost: внутри destination Compose подставляет owner экрана.
    val activityViewModelStoreOwner: ViewModelStoreOwner =
        checkNotNull(LocalViewModelStoreOwner.current)

    // Получаем одну общую ViewModel для этих экранов.
    // viewModel() сохраняет её при повороте Activity.
    // При перерисовке Compose новый экземпляр не создаётся.

    NavHost(
        navController = navController,
        // Firebase хранит сессию: вошедший пользователь сразу попадает на главный экран.
        startDestination = if (authViewModel.isSignedIn) Routes.Transactions else Routes.Login,
    ) {
        composable(Routes.Login) {
            LoginRoute(
                viewModel = authViewModel,
                onSignedIn = {
                    navController.navigate(Routes.Transactions) {
                        popUpTo(Routes.Login) { inclusive = true }
                    }
                },
            )
        }

        composable(Routes.Transactions) {
            // Route получает состояние из ViewModel
            // и передаёт его вместе с событиями в экран.
            TransactionsRoute(
                viewModel = transactionsViewModel,
                language = language,
                onLanguageChange = onLanguageChange,
                isDarkTheme = isDarkTheme,
                onThemeToggle = onThemeToggle,
                onTransactionClick = { id ->
                    navController.navigate(Routes.detail(id))
                },
                onAddClick = { type ->
                    navController.navigate(Routes.add(type))
                },
                onInvestmentClick = {
                    navController.navigate(Routes.Investment)
                },
                onRatesClick = {
                    navController.navigate(Routes.Rates)
                },
                onSignOut = {
                    authViewModel.signOut()
                    navController.navigate(Routes.Login) {
                        popUpTo(0) { inclusive = true }
                    }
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

                // Edit открывает ту же форму, заполненную данными операции.
                onEdit = { transaction ->
                    navController.navigate(Routes.edit(transaction.id))
                },
                // Удаляем из Firestore и возвращаемся к списку — он обновится сам.
                onDelete = { transaction ->
                    transactionsViewModel.onDeleteTransaction(transaction)
                    navController.popBackStack()
                },
            )
        }

        composable(
            route = Routes.Add,
            arguments = listOf(
                navArgument(Routes.AddArgument) {
                    type = NavType.StringType
                }
            ),
        ) { backStackEntry ->
            val initialType =
                if (backStackEntry.arguments?.getString(Routes.AddArgument) == "income") {
                    TransactionType.Income
                } else {
                    TransactionType.Expense
                }

            AddTransactionRoute(
                initialType = initialType,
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

        composable(
            route = Routes.Edit,
            arguments = listOf(
                navArgument(Routes.EditArgument) {
                    type = NavType.StringType
                }
            ),
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getString(Routes.EditArgument)
            val listState by transactionsViewModel.uiState.collectAsStateWithLifecycle()
            val editing = listState.allTransactions.find { it.id == id }

            AddTransactionRoute(
                initialType = editing?.type ?: TransactionType.Expense,
                editing = editing,
                isEditMode = true,
                onBack = {
                    navController.popBackStack()
                },
                onSave = { transaction ->
                    // update() в Firestore; экран деталей обновится сам.
                    transactionsViewModel.onUpdateTransaction(transaction)
                    navController.popBackStack()
                },
            )
        }

        composable(Routes.Rates) {
            ExchangeRatesRoute(onBack = { navController.popBackStack() })
        }

        composable(Routes.Investment) {
            InvestmentCalculatorRoute(
                reminderViewModelStoreOwner = activityViewModelStoreOwner,
                onBack = {
                    navController.popBackStack()
                },
            )
        }
    }
}

