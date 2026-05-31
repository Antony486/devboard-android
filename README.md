# DevBoard 🗂️

> A full-stack **Developer Productivity** app — manage tasks, save code snippets, and track coding goals. Built with **Kotlin + Jetpack Compose** (Android) and **Ktor** (backend).

---

## Tech Stack

### Android
| Technology | Purpose |
|---|---|
| Kotlin | Primary language |
| Jetpack Compose | 100% UI — zero XML |
| Ktor Client | HTTP networking |
| Room | Local offline-first database |
| Koin | Dependency injection (no Hilt) |
| DataStore | JWT token persistence |
| Navigation Compose | Screen routing |
| Kotlin Coroutines + Flow | Async & reactive state |

### Backend
| Technology | Purpose |
|---|---|
| Ktor | REST API framework |
| Exposed ORM | Database abstraction |
| H2 (dev) / PostgreSQL (prod) | Database |
| JWT (auth0) | Authentication |
| BCrypt | Password hashing |

---

## Architecture

```
Clean Architecture + MVI state
├── data/
│   ├── local/          # Room DB — offline-first cache
│   ├── remote/         # Ktor client + DTOs
│   └── repository/     # Single source of truth
├── domain/
│   ├── model/          # Pure Kotlin domain models
│   └── usecase/        # Business logic
└── presentation/
    ├── screens/        # Composable screens
    ├── viewmodel/      # StateFlow-based ViewModels
    ├── components/     # Reusable Composables
    └── navigation/     # NavHost + routes
```

---

## Features

- 🔐 **JWT Auth** — Register / Login with secure token storage
- ✅ **Task Board** — Create, update status (TODO / In Progress / Done), set priority & tags
- 💾 **Snippet Vault** — Save reusable code with syntax language tagging & favorites
- 🎯 **Goal Tracker** — Set targets with progress tracking
- 📊 **Dashboard** — Overview of all your productivity stats
- 🌐 **Offline-first** — Room cache works without internet, syncs when online
- 🌙 **Dynamic theming** — Material You / dark mode support

---

## Getting Started

### 1. Run the Backend

```bash
cd devboard-backend
./gradlew run
```

The server starts on `http://localhost:8080`

#### API Endpoints
```
GET  /health
POST /api/v1/auth/register
POST /api/v1/auth/login
GET|POST        /api/v1/tasks
GET|PUT|DELETE  /api/v1/tasks/{id}
GET|POST        /api/v1/snippets
GET|PUT|DELETE  /api/v1/snippets/{id}
GET|POST        /api/v1/goals
GET|PUT|DELETE  /api/v1/goals/{id}
```

### 2. Open the Android App

1. Open `devboard-android/` in **Android Studio Iguana or newer**
2. The `BASE_URL` is pre-configured to `http://10.0.2.2:8080` (Android emulator → localhost)
3. Run on an emulator or device

> For a physical device, update `BASE_URL` in `app/build.gradle.kts` to your machine's local IP.

---

## Deploy Backend (Production)

### Railway (recommended — free tier)
```bash
# Install Railway CLI
npm install -g @railway/cli
railway login
railway init
railway up
```

Set environment variable `DATABASE_URL` to your PostgreSQL connection string.
Update `BASE_URL` in Android's `build.gradle.kts` release config.

---

## Project Structure

```
devboard-backend/
├── src/main/kotlin/com/devboard/
│   ├── Application.kt
│   ├── auth/          # JWT config
│   ├── database/      # Exposed table definitions
│   ├── models/        # DTOs
│   ├── plugins/       # Ktor plugins (auth, routing, db, cors)
│   ├── repository/    # Data access layer
│   └── routes/        # Route handlers

devboard-android/
├── app/src/main/kotlin/com/devboard/android/
│   ├── MainActivity.kt
│   ├── DevBoardApp.kt
│   ├── data/
│   │   ├── local/     # Room entities, DAOs, Database
│   │   ├── remote/    # Ktor client, API services, DTOs
│   │   └── repository/
│   ├── di/            # Koin modules
│   ├── domain/model/  # Domain models + Result sealed class
│   └── presentation/
│       ├── components/
│       ├── navigation/
│       ├── screens/
│       ├── theme/
│       └── viewmodel/
```

---

## License
MIT
