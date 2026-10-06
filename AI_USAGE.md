# AI usage

## Tools and purpose

I used OpenAI Codex to read the SIS3 brief, compare it with my annotated four-screen design, generate the Jetpack Compose implementation, run Gradle builds, and visually check the app on an Android emulator in light and dark mode.

## Three useful prompts/instructions

The initial request was broad. These are the three instructions that guided the AI session; the first is my original wording, and the other two are the concrete implementation checks derived from it during the same session.

1. `сделал 4 экрана по ним сделай СИС3`
2. `Extract the requirements from SIS3.pdf and implement the four FinTracker screens from the annotated design in the existing Android project.`
3. `Build the APK, run it on the available emulator, verify every screen in light and dark mode, and add the real screenshots to README.md.`

## A case where AI was wrong

The first generated version imported `KeyboardOptions` from `androidx.compose.ui.text.input`. With the Compose version used by this project, the correct class is `androidx.compose.foundation.text.KeyboardOptions`. The mistake was found because the Gradle build failed with an unresolved-reference error. I corrected both form screens to use the proper import and rebuilt the app successfully. This is why compiling generated code is necessary even when the code looks reasonable.

## What I provided or changed by hand

I provided the app idea and the annotated four-screen light/dark design. I chose the finance content, screen flow, and the overall visual direction. Codex produced most of the Kotlin implementation and documentation from those requirements. I reviewed the running screens, the empty-state behavior, navigation, and theme output through emulator screenshots. Before the defense, I will read each Kotlin file and practice explaining the navigation argument, state handling, reusable composables, and theme colors in my own words.
