# 🎬 Movie Orbit

**Movie Orbit** is a modern Android movie application built to demonstrate clean and scalable Android development practices. The project uses **MVVM architecture** and modern Android technologies such as Kotlin, Coroutines, Flow, StateFlow, Retrofit, Room, and Hilt.

The application allows users to discover movies, search for movies, view movie details, and manage their favorite movies.

---

## 📱 Features

* 🎬 Browse popular movies
* 🔍 Search movies
* 📄 View movie details
* ❤️ Add/remove movies from favorites
* 📦 Local data storage using Room
* 🌐 Fetch movie data from REST API
* 🔄 Pull to refresh
* 📚 Pagination for movie lists
* ⚡ Loading, Success, and Error UI states
* 📡 Network error handling
* 🌙 Dark mode
* 📱 Offline movie access
* 🔗 Movie navigation
* 🧪 Unit testing

---

## 🏗️ Architecture

The project follows **MVVM architecture** with Repository Pattern.

```text
                    ┌──────────────────────┐
                    │         UI           │
                    │ Activity / Fragment  │
                    └──────────┬───────────┘
                               │
                               ▼
                    ┌──────────────────────┐
                    │      ViewModel       │
                    │   StateFlow / Flow   │
                    └──────────┬───────────┘
                               │
                               ▼
                    ┌──────────────────────┐
                    │      Repository      │
                    └──────────┬───────────┘
                               │
                    ┌──────────┴───────────┐
                    ▼                      ▼
             ┌─────────────┐       ┌─────────────┐
             │   Retrofit  │       │    Room     │
             │     API     │       │  Database   │
             └─────────────┘       └─────────────┘
```

### Architecture Flow

```text
UI
 ↓
ViewModel
 ↓
Repository
 ↓
 ┌───────────────┐
 │               │
 ▼               ▼
Remote API     Local DB
Retrofit       Room
```

The UI does not directly communicate with Retrofit or Room. The Repository handles data operations and provides data to the ViewModel.

---

## 🧱 Project Structure

```text
com.example.movieorbit

├── data
│   ├── local
│   │   ├── dao
│   │   ├── database
│   │   └── entity
│   │
│   ├── remote
│   │   ├── api
│   │   └── response
│   │
│   └── repository
│
├── domain
│   ├── model
│   └── repository
│
├── presentation
│   ├── home
│   ├── search
│   ├── details
│   └── favorites
│
├── di
│   └── AppModule
│
└── utils
```

---

## 🛠️ Tech Stack

| Technology               | Usage                        |
| ------------------------ | ---------------------------- |
| **Kotlin**               | Primary programming language |
| **MVVM**                 | Application architecture     |
| **Coroutines**           | Asynchronous programming     |
| **Flow**                 | Reactive data streams        |
| **StateFlow**            | UI state management          |
| **Retrofit**             | REST API communication       |
| **Room**                 | Local database               |
| **Hilt**                 | Dependency Injection         |
| **Navigation Component** | Screen navigation            |
| **RecyclerView**         | Movie list display           |
| **Git / GitHub**         | Version control              |

---

## 🌐 API

Movie data is fetched from **TMDb (The Movie Database)**.

API documentation:

[TMDb API Documentation](https://developer.themoviedb.org/?utm_source=chatgpt.com)

The application uses APIs for:

* Popular movies
* Movie search
* Movie details
* Movie genres
* Pagination
* Movie images

> **Note:** An API key is required to use the TMDb API.

---

## 🔄 Data Flow

### Movie List

```text
User opens app
      ↓
ViewModel
      ↓
Repository
      ↓
TMDb API
      ↓
Response
      ↓
ViewModel
      ↓
StateFlow
      ↓
UI
```

### Offline Data

```text
             Repository
             /        \
            /          \
       Remote API      Room
            \          /
             \        /
                UI
```

The application can use locally cached data when network connectivity is unavailable.

---

## 🔍 Search

Search uses Kotlin Flow operators to avoid unnecessary API requests.

```kotlin
searchQuery
    .debounce(500)
    .distinctUntilChanged()
```

### Why `debounce()`?

It waits until the user stops typing before making the API request.

### Why `distinctUntilChanged()`?

It prevents duplicate requests when the search query has not changed.

---

## 📄 Pagination

The application supports pagination to avoid loading the complete movie dataset at once.

```text
Page 1
 ↓
Page 2
 ↓
Page 3
 ↓
Page 4
```

New results are appended to the existing movie list.

Pagination also improves:

* Performance
* Memory usage
* Network usage
* User experience

---

## 🔄 UI State Management

The application represents UI states using a sealed class.

```kotlin
sealed class MovieUiState {
    data object Loading : MovieUiState()

    data class Success(
        val movies: List<Movie>
    ) : MovieUiState()

    data class Error(
        val message: String
    ) : MovieUiState()
}
```

The ViewModel exposes the state using `StateFlow`.

```text
Loading
   ↓
API Request
   ↓
 ┌───────────────┐
 ▼               ▼
Success         Error
```

---

## 💉 Dependency Injection

Hilt is used for dependency injection.

Dependencies include:

* Retrofit
* OkHttp
* Room Database
* DAO
* Repository
* ViewModel dependencies

This reduces tight coupling and improves testability.

---

## 💾 Local Database

Room is used for local persistence.

The database stores information such as:

* Favorite movies
* Cached movie data

Room components:

```text
Room Database
      ↓
     DAO
      ↓
   Entity
```

---

## 🧪 Testing

The project includes testing for important application logic.

### Unit Tests

* ViewModel
* Repository
* Use Cases
* UI state handling

### Testing Technologies

* JUnit
* MockK / Mockito
* Kotlin Coroutines Test

---

## 🧠 Android Concepts Demonstrated

This project demonstrates practical knowledge of:

* MVVM
* SOLID principles
* Repository Pattern
* Dependency Injection
* Hilt
* Kotlin Coroutines
* Flow
* StateFlow
* Retrofit
* Room
* Pagination
* Debouncing
* Offline caching
* Lifecycle-aware components
* Error handling
* Configuration changes
* Unit testing

---

## 🚀 Future Improvements

Planned improvements include:

* [ ] Jetpack Compose migration
* [ ] Clean Architecture with Use Cases
* [ ] UI tests
* [ ] GitHub Actions CI/CD
* [ ] Improved offline-first architecture
* [ ] Movie recommendations
* [ ] Watchlist
* [ ] Advanced filtering and sorting

---

## 📸 Screenshots

Add screenshots of the following screens:

```text
Home Screen
Search Screen
Movie Details
Favorites
Dark Mode
Offline Mode
```

Example:

```text
screenshots/
├── home.png
├── search.png
├── details.png
├── favorites.png
└── dark_mode.png
```

---

## 📌 Why I Built This Project

Movie Orbit was created as a practical Android project to demonstrate modern Android development, architectural patterns, asynchronous programming, API integration, local persistence, and testable code.

The primary goal is to build a maintainable application rather than just a basic API demonstration.

---

## 👩‍💻 Developer

**Payal Goswami**

Android Developer

### Skills Demonstrated

`Kotlin` `Android` `MVVM` `Coroutines` `Flow` `StateFlow` `Retrofit` `Room` `Hilt`

---

## 📄 License

This project is created for learning, portfolio, and demonstration purposes.
