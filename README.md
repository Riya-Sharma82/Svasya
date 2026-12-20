# Svasya

Android health and wellness app, built in Kotlin with Jetpack Compose.

### What is in this repository

- Clean Architecture across three layers: `data`, `domain`, `presentation`
- Room database for offline-first storage, with DAOs returning `Flow`
- Hilt for dependency injection, including the ViewModel
- A dashboard screen: 2x2 health metrics grid (steps, sleep, heart rate, medications), mood selector, weekly steps bar chart, time-aware greeting, bottom navigation
- Coroutines and StateFlow streams that the UI collects
- A six-hour cache for the daily AI insight, with the remote call behind an interface

### What is not here yet

- The Gradle build files and application module, so this is a source slice rather than a project that opens in Android Studio
- Google Fit sync: the health data model and the Room cache are here, the sync itself is not
- The Supabase backend and Ktor client: `AiRemoteDataSource` is implemented as a stub that returns a fixed insight

**Stack:** Kotlin, Jetpack Compose, MVVM, Clean Architecture, Hilt, Room, Coroutines, StateFlow
