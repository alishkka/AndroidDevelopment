# AI Usage

## Tools and purpose

I used ChatGPT/Codex to understand the assignment, explain Kotlin
and MVVM concepts, generate code, troubleshoot errors, and refactor
the application. I used Figma AI to help generate screen designs.

AI generated a substantial part of the implementation, including
Repository, ViewModels, UiState classes, Route composables, previews,
tests and documentation.

## Three useful prompts

The following prompts were edited for clarity while preserving
the meaning of my original requests.

1. "Explain each implementation step: what we are changing,
   why it is needed, and how to verify the result."
2. "Add clear, sequential comments explaining the purpose
   of each part of the ViewModel code."
3. "Explain the MVVM architecture using examples from my
   finance tracker before we start implementing it."

## Wrong layer and correction

The original TransactionsScreen filtered transactions and calculated
income and expenses inside the composable. The selected category
was stored with remember.

During the MVVM review, these responsibilities were identified as
belonging to the ViewModel. Filtering and totals were moved to
TransactionsViewModel, and the category and search query became
part of TransactionsUiState. TransactionsScreen now receives state
and callbacks through TransactionsRoute.

## Error encountered

While inserting generated code, I created TransactionsUiState as
a regular class with braces but kept commas between properties.
Android Studio showed syntax errors. With AI assistance, I changed
it to a data class with constructor parentheses.

## My contribution and verification

I chose the project idea and supplied the design reference.
During the guided steps, I inserted code into Android Studio,
reported errors, and tested the application on the emulator.

I checked search, category filtering, empty results, simulated
loading errors and Retry. I also rotated the emulator and checked
Logcat: the Activity was recreated while the ViewModel was retained.

The final calculator and form refactor, tests and documentation
were completed by Codex. The build and automated tests passed.
Manual verification of those final UI changes is still pending.
