# FinTracker

FinTracker is a small personal-finance app built with Kotlin and Jetpack Compose. It tracks income and expenses, shows transaction details, lets the user add an entry, and estimates the future value of monthly investments.

## Features

- Four screens, each built with `Scaffold` and `TopAppBar`
- A `LazyColumn` with 10 sample transactions and a `LazyRow` of filters
- Navigation Compose with a transaction ID route argument
- Working back navigation and a real add-transaction flow
- Friendly empty state (select the empty **Housing** filter)
- Custom light and dark color schemes
- Reusable top bar, section header, category chip, and transaction card components
- Resource image with meaningful accessibility descriptions
- Investment calculator with an interactive Compose chart

## Screenshots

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
- The add screen saves a transaction into in-memory state; data resets when the app process restarts.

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
