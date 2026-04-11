# Pokedex Lite

A lightweight Android Pokemon encyclopedia app built with Kotlin and Jetpack Compose. Browse, search, and explore Pokemon data powered by [PokeAPI](https://pokeapi.co/). Features offline support with Couchbase Lite caching and local authentication with Room.

## Screenshots

| Register | Login | Home |
|----------|-------|------|
| ![Register](screenshots/register.png) | ![Login](screenshots/login.png) | ![Home](screenshots/home.png) |

| Detail | Profile |
|--------|---------|
| ![Detail](screenshots/detail.png) | ![Profile](screenshots/profile.png) |

## Tech Stack

- **Language:** Kotlin
- **UI:** Jetpack Compose + Material 3
- **Navigation:** Navigation3
- **Networking:** Retrofit + OkHttp + Gson
- **Local Database:** Room (auth), Couchbase Lite (Pokemon cache)
- **Session:** DataStore Preferences
- **DI:** Hilt
- **Async:** Coroutines + Flow
- **Architecture:** Clean Architecture (DDD) - Domain, Data, Feature layers
- **Build:** Gradle 9.3.1, AGP 9.1.0, Kotlin 2.3.20
- **Min SDK:** 24 | **Target/Compile SDK:** 36

## Getting Started

### Prerequisites

- Android Studio (latest stable)
- JDK 11+

### Run the project

1. Clone the repository:
   ```bash
   git clone https://github.com/juliorahman/Pokedex.git
   ```
2. Open the project in Android Studio.
3. Sync Gradle and let dependencies download.
4. Connect an emulator or physical device (API 24+).
5. Click **Run** or execute:
   ```bash
   ./gradlew assembleDebug
   ```

## Architecture

The project follows **Clean Architecture (DDD)** in a single-module setup under `com.juliorahman.pokedex`:

```
app/src/main/java/com/juliorahman/pokedex/
├── core/
│   ├── domain/          # Models, Repository interfaces, Use Cases, Result type
│   └── data/            # Retrofit API, Room DB, Couchbase cache, Repository impls
├── feature/
│   ├── auth/            # Login & Register screens
│   ├── home/            # Pokemon list with search & pagination
│   ├── detail/          # Pokemon detail view
│   └── profile/         # User profile & logout
├── navigation/          # Navigation3 routes & MainScreen with bottom tabs
└── di/                  # Hilt modules (Network, Database, Repository, Session)
```

**Data flow:** Network-first with offline fallback. Pokemon data is fetched from PokeAPI, cached in Couchbase Lite, and served from cache when the network is unavailable.
