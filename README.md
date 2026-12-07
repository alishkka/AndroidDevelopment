# CapitalLog

CapitalLog is a personal-finance app for students, written in Kotlin with Jetpack Compose. You sign in with email and password, record income and expenses, see a spending report by category, check live exchange rates in tenge (they also work offline), and plan regular investments with a compound-interest calculator and a contribution reminder.

The app is the final project for the Android Development course (Fall 2026, KBTU SITE). It grew from the SIS2 prototype into a layered MVVM app with Firebase, Retrofit, Room and DataStore.

**Download:** the debug APK is attached to the [latest GitHub Release](https://github.com/alishkka/AndroidDevelopment/releases/latest).

**Demo video:** [CapitalLog_demo.mp4](https://github.com/alishkka/AndroidDevelopment/releases/download/v1.0.0/CapitalLog_demo.mp4) (screen recording of the main flow on the emulator, attached to the v1.0.0 release)

## Features

- **Account:** sign up, sign in and sign out with Firebase Authentication. The session survives an app restart.
- **Transactions (full CRUD):** add, view, edit and delete income and expenses. They are stored in Cloud Firestore under `users/{uid}/transactions`, sync live between devices, and are protected by owner-only security rules.
- **Home screen:** balance, income and expenses, a spending report for the top 5 categories, search, and category filters.
- **Exchange rates:** Retrofit loads rates from [open.er-api.com](https://open.er-api.com) and caches them in Room. Without internet the screen shows the last saved rates with an offline banner.
- **Investment calculator:** future value with monthly compounding and a growth chart drawn on a Compose `Canvas`.
- **Contribution reminder:** a timer that posts a notification. It asks for the `POST_NOTIFICATIONS` runtime permission and explains what to do if the user denies it.
- **Push notifications:** a `FirebaseMessagingService` receives FCM messages. The device token is saved in `users/{uid}`.
- **Settings:** light or dark theme and three languages (English, Russian, Kazakh). Both choices are saved in DataStore.
- **Analytics:** screen views and add/update/delete events go to Firebase Analytics, with no personal data.
- **States everywhere:** each data screen has Loading, Empty and Error + Retry states. The layout works in portrait and landscape, with screen transitions and list animations.

## Screenshots

<!-- TODO (author): replace with fresh screenshots of the final app (4–6, at least one dark). Suggested: sign in, home, details, add/edit, exchange rates offline, calculator. -->

| Screen | Light | Dark |
| --- | --- | --- |
| Transactions | <img src="screenshots/transactions-light.png" width="220" alt="Transactions screen in light mode"> | <img src="screenshots/transactions-dark.png" width="220" alt="Transactions screen in dark mode"> |
| Details | <img src="screenshots/detail-light.png" width="220" alt="Transaction details in light mode"> | <img src="screenshots/detail-dark.png" width="220" alt="Transaction details in dark mode"> |
| Add transaction | <img src="screenshots/add-light.png" width="220" alt="Add transaction form in light mode"> | <img src="screenshots/add-dark.png" width="220" alt="Add transaction form in dark mode"> |
| Investment calculator | <img src="screenshots/investment-light.png" width="220" alt="Investment calculator in light mode"> | <img src="screenshots/investment-dark.png" width="220" alt="Investment calculator in dark mode"> |

## Setup

Requirements: Android Studio (recent stable), JDK 17+ (the one bundled with Android Studio works), and an emulator or device with Android 7.0 (API 24) or newer.

1. Clone the repository and open it in Android Studio.
2. **Firebase.** The repository already contains `app/google-services.json` for the course Firebase project, so the app builds and runs as is. To use your own Firebase project instead:
   1. Create a project at <https://console.firebase.google.com> and add an Android app with the package name `com.example.capitallog`.
   2. Download `google-services.json` and replace `app/google-services.json` with it.
   3. **Authentication → Sign-in method:** enable **Email/Password**.
   4. **Firestore Database:** create a database in **production mode**, then open **Rules**, paste the contents of [`firestore.rules`](firestore.rules) and click **Publish**.
   5. Optional, for push: **Messaging → Send test message**, using the FCM token that the app prints to Logcat with the `FCM` tag after sign-in.
3. **API key.** None is needed: open.er-api.com is free and keyless.
4. Run the `app` configuration, or build from the terminal:

```bash
JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home" ./gradlew :app:assembleDebug
```

The APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

Run the unit tests and lint:

```bash
JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home" ./gradlew :app:testDebugUnitTest :app:lintDebug
```

## Libraries

| Library | Used for |
| --- | --- |
| Jetpack Compose + Material 3 (BOM 2026.02.01) | The whole UI, custom theme, dark mode |
| Navigation Compose 2.10 | Single-Activity navigation with route arguments |
| Lifecycle ViewModel + `collectAsStateWithLifecycle` | MVVM, state that survives rotation |
| Kotlin Coroutines + Flow | Async work, `StateFlow`, `stateIn`, `catch` |
| Koin 4.0 | Dependency injection (`di/` modules) |
| Retrofit 2.11 + Gson converter, OkHttp logging | REST API for exchange rates |
| Room 2.8 (KSP) | Local database, offline cache of exchange rates |
| DataStore Preferences 1.1 | Theme and language settings |
| Firebase Auth, Firestore, Cloud Messaging, Analytics (BoM 34.4) | Accounts, cloud data, push, events |
| JUnit 4 + kotlinx-coroutines-test | ViewModel and use case unit tests |

## Architecture

The app follows Clean Architecture with MVVM and unidirectional data flow:

- **presentation:** Compose screens, ViewModels and UI state. Screens only receive state and send events up; they never touch a repository, DAO, API or Firebase.
- **domain:** pure Kotlin models, repository interfaces and use cases. There are no `android.*`, Room, Retrofit or Firebase imports.
- **data:** repository implementations, Retrofit API and DTOs, Room entities and DAO, DataStore, Firestore documents, and mappers to domain models.
- **di:** Koin modules that build everything above; no class is constructed manually in UI code.

```mermaid
flowchart TD
    subgraph presentation
        S[Compose screens] -- events --> VM[ViewModels]
        VM -- "StateFlow&lt;UiState&gt;" --> S
    end
    subgraph domain
        UC[Use cases]
        RI[Repository interfaces]
        M[Models]
    end
    subgraph data
        RImpl[Repository implementations]
        API[Retrofit ExchangeRateApi]
        DB[(Room: exchange_rates)]
        DS[(DataStore: settings)]
        FS[(Firestore: users/uid/transactions)]
        FA[Firebase Auth]
    end
    DI[di: Koin modules] -. provides .-> VM
    DI -. provides .-> UC
    DI -. provides .-> RImpl
    VM --> UC --> RI
    RImpl -. implements .-> RI
    RImpl --> API
    RImpl --> DB
    RImpl --> DS
    RImpl --> FS
    RImpl --> FA
```

### Trace one tap: saving a new expense

1. `AddTransactionScreen` calls `onSave()`. `AddTransactionViewModel.createTransaction()` builds a `Transaction` from the validated form state.
2. The navigation graph passes it to `TransactionsViewModel.onAddTransaction()`, which launches a coroutine in `viewModelScope`.
3. `AddTransactionUseCase` trims and validates the transaction, then calls `TransactionRepository.addTransaction()`.
4. `TransactionRepositoryImpl` maps it to a `TransactionDocument` and writes it to `users/{uid}/transactions` in Firestore.
5. The Firestore `snapshots()` Flow emits the new list. `TransactionsViewModel` combines it with the filters into `TransactionsUiState` through `stateIn`, and the list screen recomposes. `SummarizeTransactionsUseCase` recalculates the balance and the report.

### Offline cache for exchange rates

`ExchangeRatesViewModel` observes Room through `ObserveExchangeRatesUseCase` and asks `RefreshExchangeRatesUseCase` to download fresh rates. The repository fetches from Retrofit on `Dispatchers.IO` and replaces the rows in one Room transaction, so the screen always reads the local cache. If the request fails, cached rates stay on screen with an offline banner; with an empty cache the screen shows Error + Retry.

### Package tree

```text
app/src/main/java/com/example/capitallog/
├── CapitalLogApp.kt              Application: starts Koin, creates the notification channel
├── MainActivity.kt               Single Activity: applies theme/language, hosts the NavHost
├── data/
│   ├── analytics/                FirebaseAnalyticsTracker
│   ├── local/                    Room database, ExchangeRateEntity + DAO, settings DataStore
│   ├── notification/             PushService (FCM), AndroidReminderNotifier, notification channel
│   ├── remote/                   ExchangeRateApi + DTO (Retrofit), TransactionDocument (Firestore)
│   └── repository/               Auth, ExchangeRate, Settings, Transaction repository implementations
├── di/                           AppModule, DatabaseModule, FirebaseModule, NetworkModule (Koin)
├── domain/
│   ├── analytics/                AnalyticsTracker interface, screen names
│   ├── model/                    Transaction, ExchangeRate, AppSettings, AuthError, TransactionSummary
│   ├── notification/             ReminderNotifier interface
│   ├── repository/               Repository interfaces
│   └── usecase/                  Add/Update/Delete/Get/Observe/Summarize transactions, exchange rates
└── presentation/
    ├── auth/                     Sign-in screen, AuthViewModel, error messages
    ├── components/               Shared composables: top bar, panels, chips, cards, empty state
    ├── localization/             AppLanguage, in-app language switching
    ├── navigation/               NavHost with routes and transitions
    ├── preview/                  Sample data for @Preview only
    ├── rates/                    Exchange rates screen + ViewModel
    ├── screens/                  Transactions, details, add/edit, calculator, reminder
    ├── settings/                 SettingsViewModel (theme, language)
    └── theme/                    Colors, typography, spacing scale, Material 3 theme
```

## Requirements map

Where each **Must** requirement of the final-project rubric is implemented (paths are relative to `app/src/main/java/com/example/capitallog/` unless they start with `app/` or are in the repository root).

| ID | Requirement | Where |
| --- | --- | --- |
| AR-1 | `presentation/`, `domain/`, `data/`, `di/` packages | see the package tree above |
| AR-2 | Clean `domain/` (no Android, Room, Retrofit, Firebase) | `domain/**` |
| AR-3 | Repository interfaces in domain, implementations in data | `domain/repository/*`, `data/repository/*Impl.kt` |
| AR-4 *(Should)* | Use cases called by ViewModels | `domain/usecase/*`, `presentation/screens/TransactionsViewModel.kt` |
| AR-5 | One ViewModel per screen, private `MutableStateFlow`, public `StateFlow` | `TransactionsViewModel`, `TransactionDetailViewModel`, `AddTransactionViewModel`, `ExchangeRatesViewModel`, `InvestmentCalculatorViewModel`, `AuthViewModel`, `SettingsViewModel` |
| AR-6 | UDF: screens get state, send events up | `presentation/screens/TransactionsRoute.kt`, `presentation/rates/ExchangeRatesScreen.kt` |
| AR-7 | All dependencies from Koin | `di/AppModule.kt`, `di/DatabaseModule.kt`, `di/FirebaseModule.kt`, `di/NetworkModule.kt`, `CapitalLogApp.kt` |
| AR-8 *(Should)* | DTO/entity → domain mappers | `data/remote/TransactionDocument.kt`, `data/local/ExchangeRateEntity.kt`, `data/repository/ExchangeRateRepositoryImpl.kt` |
| AR-9 | Single Activity, no business logic | `MainActivity.kt`, `presentation/navigation/FinTrackerApp.kt` |
| AR-10 *(Should)* | Service in the manifest | `data/notification/PushService.kt`, `app/src/main/AndroidManifest.xml` |
| FN-2 | Full CRUD | `data/repository/TransactionRepositoryImpl.kt`, `domain/usecase/*TransactionUseCase.kt` |
| FN-3 | 4+ screens, route with an argument | `presentation/navigation/FinTrackerApp.kt` (`detail/{transactionId}`, `edit/{transactionId}`, `add/{type}`) |
| FN-4 | Retrofit + JSON parsing | `data/remote/ExchangeRateApi.kt`, `data/remote/ExchangeRatesDto.kt`, `di/NetworkModule.kt` |
| FN-5 | Loading / Empty / Error + Retry | `presentation/screens/TransactionsScreen.kt`, `presentation/rates/ExchangeRatesScreen.kt`, `presentation/screens/TransactionDetailScreen.kt` |
| FN-6 | Room entity, DAO with Flow, database | `data/local/ExchangeRateEntity.kt`, `data/local/ExchangeRateDao.kt`, `data/local/CapitalLogDatabase.kt` |
| FN-7 | DataStore setting | `data/local/SettingsDataStore.kt`, `data/repository/SettingsRepositoryImpl.kt`, `presentation/settings/SettingsViewModel.kt` |
| FN-8 *(Should)* | API data cached in Room, shown offline | `data/repository/ExchangeRateRepositoryImpl.kt`, `presentation/rates/ExchangeRatesViewModel.kt` |
| FN-9 | State survives rotation | ViewModels + `stateIn`; `rememberSaveable` in `TransactionDetailScreen.kt` and `presentation/auth/AuthScreen.kt` |
| FN-10 | `viewModelScope`, `Dispatchers.IO`, no `GlobalScope`/`runBlocking` | all ViewModels, `data/repository/ExchangeRateRepositoryImpl.kt` |
| FN-11 | `stateIn` + `catch` | `TransactionsViewModel.kt`, `ExchangeRatesViewModel.kt`, `TransactionDetailViewModel.kt`, `SettingsViewModel.kt` |
| FN-12 | Notifications with runtime permission | `presentation/screens/InvestmentReminderCard.kt`, `data/notification/ReminderNotifier.kt` |
| FN-13 | Firebase Auth, session kept | `data/repository/AuthRepositoryImpl.kt`, `presentation/auth/*` |
| FN-14 | Firestore `users/{uid}` + owner-only rules | `data/repository/TransactionRepositoryImpl.kt`, [`firestore.rules`](firestore.rules) |
| UI-1 | Compose only | `presentation/**` |
| UI-2 | `LazyColumn`/`LazyRow` with keys, `Scaffold` + top bar | `TransactionsScreen.kt`, `AddTransactionScreen.kt`, `ExchangeRatesScreen.kt` |
| UI-3 | Custom Material 3 theme | `presentation/theme/*` |
| UI-10 | Local UI state only in `remember`, state hoisted | all screens |
| CQ-1 | data classes, sealed UI state, collection operators | `ExchangeRatesUiState`, `SettingsUiState`, `LoadState`, `SummarizeTransactionsUseCase.kt` |
| CQ-2 | No `!!` on network, database or Firebase data | whole `app/src/main` |
| DD-1…DD-6 | Commits, README, diagram, APK | this file, git history, GitHub Releases |

## Tests

`app/src/test/` contains JVM unit tests with fake repositories, so no device or Firebase is needed:

- `TransactionsViewModelTest`: live list updates, CRUD and analytics events, Flow errors and Retry, rejection of invalid transactions.
- `TransactionDetailViewModelTest`: detail by id, edit form pre-fill.
- `TransactionUseCasesTest`: validation and the income/expense summary.
- `ExchangeRatesViewModelTest`: online, offline with and without cache, Retry.
- `SettingsViewModelTest`, `InvestmentReminderViewModelTest`, `FinanceViewModelTest`: settings, reminder timer, calculator and form validation.
