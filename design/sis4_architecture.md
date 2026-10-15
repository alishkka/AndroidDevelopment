# FinTracker MVVM architecture plan

## Layers

TransactionsScreen → user events → TransactionsViewModel
TransactionsViewModel → requests → TransactionRepository
TransactionRepository → data → TransactionsViewModel
TransactionsViewModel → UiState → TransactionsScreen

TransactionsRoute connects the ViewModel to TransactionsScreen.
The screen receives UiState and event callbacks.

## Screens

- TransactionsScreen: transaction list, search and category filter.
- TransactionDetailScreen: selected transaction information.
- AddTransactionScreen: income or expense form.
- InvestmentCalculatorScreen: savings calculation and financial tip.

## ViewModels

- TransactionsViewModel: transactions, loading, errors, search,
  category selection and adding transactions.
- InvestmentCalculatorViewModel: calculator inputs and result.

TransactionDetailScreen and AddTransactionScreen use the shared
TransactionsViewModel through their Route composables.

## TransactionsUiState fields

All properties use val.

- transactions: List<Transaction>
- searchQuery: String
- selectedCategory: String
- income: Double
- expenses: Double
- isLoading: Boolean
- error: String?

Loading: isLoading is true.
Content: transactions contains items.
Empty: transactions is empty and there is no error.
Error: error contains a message.

## User events

- onSearchChange(query)
- onCategorySelected(category)
- onRetry()
- onAddTransaction(transaction)

## Repository

TransactionRepository owns the transaction list.
It provides loading and adding operations.
Loading uses delay() and can simulate an error.
Screens never access sampleTransactions directly.

## Trace one click

The user selects Food.
TransactionsScreen calls onCategorySelected("Food").
TransactionsViewModel updates selectedCategory and filters the data.
It publishes a new UiState through StateFlow.
TransactionsRoute collects the state and passes it to the screen.
The screen displays only matching transactions.

## Calculator state

InvestmentCalculatorViewModel stores monthly deposit,
annual interest rate, years, calculated result and financial tip.
The screen sends input changes and the Calculate event.

## Final implementation diagram

```mermaid
flowchart LR
    TransactionRepository --> TransactionsViewModel
    TransactionsViewModel -->|StateFlow| TransactionsRoute
    TransactionsRoute -->|UiState and callbacks| TransactionsScreen
    TransactionsScreen -->|events| TransactionsViewModel
    TransactionsViewModel -->|detail Flow| TransactionDetailRoute
    TransactionDetailRoute -->|UiState and callbacks| TransactionDetailScreen
    AddTransactionViewModel -->|StateFlow| AddTransactionRoute
    AddTransactionRoute -->|UiState and callbacks| AddTransactionScreen
    AddTransactionScreen -->|input events| AddTransactionViewModel
    AddTransactionRoute -->|createTransaction then onAddTransaction| TransactionsViewModel
    InvestmentCalculatorViewModel -->|StateFlow| InvestmentCalculatorRoute
    InvestmentCalculatorRoute -->|UiState and callbacks| InvestmentCalculatorScreen
    InvestmentCalculatorScreen -->|input and calculate| InvestmentCalculatorViewModel
```

The final implementation uses a separate AddTransactionViewModel for form input
and validation. TransactionDetailRoute observes a derived state from the shared
TransactionsViewModel. TransactionsUiState also contains allTransactions so that
detail lookup observes reloads and does not depend on search or category filters.

InvestmentUiState fields: monthlyDeposit, annualInterest, years, result, growth,
error and tip. Events: onMonthlyChange, onInterestChange, onYearsChange, onCalculate.

AddTransactionUiState fields: type, amount, category, date, note, amountError and
canSave. Events: onTypeChange, onAmountChange, onCategoryChange, onDateChange,
onNoteChange. createTransaction validates the state before creating a model.

TransactionDetailUiState fields: transaction, isLoading and error.

Git note: the plan was created before these final edits but was not committed
separately before refactoring. The final diagram documents actual file names.
