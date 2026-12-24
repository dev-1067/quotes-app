# Quotes App (Android — Kotlin, Collections, Share Intent)

A Material 3 inspirational quotes application built in Kotlin featuring curated quote collections, non-repeating random quote selection, category filters, saved favorites, clipboard copy, and Android system Share Intent (`Intent.ACTION_SEND` + `Intent.createChooser`).

## Features Implemented
- **Curated Collection of 30 Quotes** across `Motivation`, `Mindset`, `Success`, `Creativity`, and `Wisdom`
- **Next, Previous & Random Quote Controls** with smooth text transitions and dynamic card colors
- **Android System Share Intent** (`Intent.ACTION_SEND` wrapped in `Intent.createChooser()`)
- **Favorites Persistence** via `SharedPreferences` + **Favorites Filter**
- **One-Tap Copy to Clipboard** with Snackbar confirmation

## Running the App
Open `quotes-app` in **Android Studio** (or run `./gradlew assembleDebug` with an Android SDK configured).
