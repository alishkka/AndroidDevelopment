# FinTracker

FinTracker is a personal-finance app built with Kotlin and Jetpack Compose. It tracks income and expenses, shows transaction details, lets the user add an entry, and estimates the future value of monthly investments.

## Features

- Four screens, each built with `Scaffold` and `TopAppBar`
- A `LazyColumn` with 10 sample transactions and a `LazyRow` of filters
- Navigation Compose with a transaction ID route argument
- Working back navigation and an add-transaction flow
- Friendly empty state available through the **Housing** filter
- Custom light and dark color schemes
- Reusable top bar, section header, category chip, and transaction card components
- Resource image with meaningful accessibility descriptions
- Investment calculator with a Compose chart

## Screenshots

These screenshots document the SIS3 interface. SIS4 adds MVVM, search, loading/error states and a debug-only error test action.

| Screen | Light | Dark |
| --- | --- | --- |
| Transactions | <img src="screenshots/transactions-light.png" width="250" alt="Transactions screen in light mode"> | <img src="screenshots/transactions-dark.png" width="250" alt="Transactions screen in dark mode"> |
| Details | <img src="screenshots/detail-light.png" width="250" alt="Transaction details in light mode"> | <img src="screenshots/detail-dark.png" width="250" alt="Transaction details in dark mode"> |
| Add transaction | <img src="screenshots/add-light.png" width="250" alt="Add transaction form in light mode"> | <img src="screenshots/add-dark.png" width="250" alt="Add transaction form in dark mode"> |
| Investment calculator | <img src="screenshots/investment-light.png" width="250" alt="Investment calculator in light mode"> | <img src="screenshots/investment-dark.png" width="250" alt="Investment calculator in dark mode"> |

## Sketch-to-app comparison

The annotated reference sketch is stored in [`design/fintracker-annotated-wireframes.png`](design/fintracker-annotated-wireframes.png). The implementation keeps the same four-screen structure, green finance theme, summary cards, filter row, transaction list, form, and growth calculator.

The final app intentionally differs in a few details:

- Text actions replace some pictogram-only actions to keep the code easy to explain during the defense.
- The list includes a **Housing** filter with no matching sample records so the empty state can be demonstrated.
- The calculator graph is drawn with Compose `Canvas`, so it scales to the available width.
- Added transactions are stored in memory and reset when the app process restarts.

## Project structure

- `model/` - Kotlin data model and transaction type
- `data/` - sample list and categories
- `navigation/` - routes and `NavHost`
- `ui/components/` - reusable composables
- `ui/screens/` - the four screens
- `ui/theme/` - colors, typography, and spacing scale

## Run

Open the project in Android Studio and run the `app` configuration on an emulator or Android device (minimum SDK 24).

From the terminal on macOS with Android Studio installed:

```bash
JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home" ./gradlew :app:assembleDebug
```

The debug APK is generated at `app/build/outputs/apk/debug/app-debug.apk`.

## SIS4 architecture

The architecture plan and final diagram are in [design/sis4_architecture.md](design/sis4_architecture.md).

```mermaid
flowchart TD
    TS[TransactionsScreen] -->|search / category / retry| TV[TransactionsViewModel]
    TV -->|load / add| R[TransactionRepository]
    R -->|transactions / simulated error| TV
    TV -->|StateFlow| TR[TransactionsRoute]
    TR -->|UiState + callbacks| TS
    TV -->|detail Flow| DR[TransactionDetailRoute]
    DR -->|TransactionDetailUiState| DS[TransactionDetailScreen]
    AS[AddTransactionScreen] -->|input events| AV[AddTransactionViewModel]
    AV -->|StateFlow| AR[AddTransactionRoute]
    AR -->|UiState + callbacks| AS
    AR -->|validated transaction| TV
    CS[InvestmentCalculatorScreen] -->|input / calculate| CV[InvestmentCalculatorViewModel]
    CV -->|StateFlow| CR[InvestmentCalculatorRoute]
    CR -->|UiState + callbacks| CS
```

All screen composables receive immutable state and callbacks. Only Routes collect flows with `collectAsStateWithLifecycle()`. The transaction ViewModel is Activity-scoped and shared with the detail and add flow. The calculator and form ViewModels belong to their navigation destinations, survive rotation, and are cleared when their destinations are removed from the back stack.

`TransactionRepository` owns the in-memory data and uses `delay(1_000)` to simulate a server. It supports an artificial failure through `shouldFail`. The UI only reads sample data in previews. Process death and app restart reset the in-memory transactions; rotation does not. Room, network requests and process-death restoration are outside this implementation.

### Trace one click

When Food is tapped, `TransactionsScreen.kt` calls `onCategorySelected("Food")`. `TransactionsRoute.kt` forwards this event to `TransactionsViewModel.onCategorySelected()`. The ViewModel updates the private `MutableStateFlow` using `copy()`, and `updateVisibleTransactions()` applies the category and search query to the full list. The Route collects the public read-only `StateFlow` and supplies the new `TransactionsUiState` to the screen. The screen displays the three matching sample transactions without doing filtering itself.

### State and events

- `TransactionsUiState`: visible and full transaction lists, search query, selected category, income, expenses, loading flag, error. Events: search, category selection, retry, add and debug error simulation.
- `TransactionDetailUiState`: selected transaction, loading flag, error. `observeTransaction(id)` derives it in the ViewModel so lookup does not depend on the current filter.
- `AddTransactionUiState`: type, amount, category, date, note, amount validation and Save availability. Validation and transaction creation belong to `AddTransactionViewModel`.
- `InvestmentUiState`: monthly deposit, annual rate, years, result, normalized chart points, error and educational tip. Calculation uses monthly compounding and deposits at the end of each month, with an explicit zero-interest case.

### Four states and previews

`TransactionsScreen.kt` has `LoadingPreview`, `ContentPreview`, `EmptyPreview`, `ErrorPreview` and `DarkContentPreview`. They use fake UiState objects and do not instantiate a ViewModel. Search for `zzzz` or select Housing to demonstrate the empty state. In a debug build tap **Test loading error**, then **Retry** to demonstrate failure and recovery without editing code. Normal startup loads successfully.

### Rotation evidence

The following Activity messages are transcribed from the user's actual Logcat screenshot taken during this session (16 October 2026):

```text
03:08:32.668 MainActivity onPause
03:08:32.756 MainActivity onStop
03:08:32.952 MainActivity onDestroy
03:08:33.030 MainActivity onCreate
03:08:33.038 MainActivity onStart
03:08:33.039 MainActivity onResume
```

In a separate fresh-launch check, the log showed:

```text
03:10:29.916 TransactionsVM init: ViewModel создана
```

The user rotated the emulator and confirmed that this remained the only ViewModel initialization message. Search and category preservation were also checked interactively before the final calculator/form refactor.

Android recreates the Activity when the device orientation changes. The ViewModel is retained by the ViewModelStore across this configuration change, so its StateFlow retains the query, category and transaction data. The new screen collects the existing state instead of creating its own list with `remember`. `onCleared()` is called when the ViewModel is permanently released, not on a normal rotation.

### Verification

```bash
JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home" ./gradlew :app:assembleDebug :app:testDebugUnitTest
```

`FinanceViewModelTest` checks the zero-interest case, a known compound-interest result and chart endpoints, invalid calculator input, and transaction amount validation including decimal commas. After installing the APK, also check calculator/form rotation, add-and-detail navigation, previews, and error/retry in the debug build.

### Known limitations

- The existing **Edit** action opens an add form; it does not update the original transaction. Editing/deletion and persistent storage have not been implemented in SIS4.
- Git history was not rewritten to claim that the architecture plan was committed before the refactor. SIS4 changes were prepared together, so the assignment's separate-first-commit requirement is not fulfilled.
- `AI_USAGE.md` documents the AI assistance and was approved by the project author.
