# DroidCon Global

DroidCon Global is a conference app for Android, iOS and desktop, built with Kotlin Multiplatform and Compose Multiplatform. It shows the schedule by day and the details of each session and its speaker. The schedule is saved on the device, so the app still works when the venue Wi-Fi is down.

## Screenshots

### Android

| Phone: schedule                                                        | Phone: session                                                       | Tablet: list + detail                                                  |
|------------------------------------------------------------------------|----------------------------------------------------------------------|------------------------------------------------------------------------|
| ![Android phone schedule](docs/screenshots/android-phone-schedule.png) | ![Android phone session](docs/screenshots/android-phone-session.png) | ![Android tablet list and detail](docs/screenshots/android-tablet.png) |

### iOS

| iPhone: schedule                                             | iPhone: session                                            | iPad: list + detail                                    |
|--------------------------------------------------------------|------------------------------------------------------------|--------------------------------------------------------|
| ![iPhone schedule](docs/screenshots/ios-iphone-schedule.png) | ![iPhone session](docs/screenshots/ios-iphone-session.png) | ![iPad list and detail](docs/screenshots/ios-ipad.png) |

### Desktop

![Desktop window](docs/screenshots/desktop.png)

## Features

- Schedule grouped by day with sticky headers, pull to refresh, and loading, error and empty states
- Session details with date, time, room, description and the speaker (name, company, bio and avatar)
- Offline first: the UI reads only from the local database, and the network only refreshes it. Opening the app without internet shows the saved schedule
- Background sync on Android with WorkManager every 6 hours when online
- Adaptive layout: a single pane on compact widths, list and detail side by side from 600dp (tablets, landscape phones, wide desktop windows)
- Light and dark theme, following the system setting

## Tech stack

| **Tech**        | **Lib**                                                                      |
|-----------------|------------------------------------------------------------------------------|
| UI              | Compose Multiplatform 1.9, Material 3, Material 3 adaptive (WindowSizeClass) |
| Networking      | Ktor 3 (OkHttp on Android and desktop, Darwin on iOS), kotlinx.serialization |
| Local database  | Room KMP + SQLite driver and KSP                                             |
| DI              | Koin                                                                         |
| Async           | Kotlin coroutines                                                            |
| Images          | Coil 3                                                                       |
| Background work | WorkManager (Android)                                                        |
| Tests           | kotlin-test, kotlinx-coroutines-test, Ktor MockEngine                        |

All the libraries are in `gradle/libs.versions.toml`.

## Architecture

```
composeApp/   UI and presentation (Compose, ViewModel, Koin presentation module)
  commonMain    screens, components, theme, SessionsViewModel
  androidMain   MainActivity, MyApplication (Koin start + sync scheduling)
  iosMain       MainViewController
  desktopMain   main.kt

shared/       domain and data, no UI
  commonMain    models, repositories, use cases, Ktor client, Room database and DAOs, Koin modules
  androidMain   OkHttp engine, database builder, SyncWorker and SyncScheduler
  iosMain       Darwin engine, database builder
  desktopMain   OkHttp engine, database builder

iosApp/       SwiftUI wrapper that hosts the shared Compose UI
```

`shared/commonMain` is pure Kotlin, and it compiles the same code for every target.

### Data flow

- `SessionRepository` and `SpeakerRepository` expose Room `Flow`s. The screen always shows what is in the database.
- `RefreshScheduleUseCase` fetches `/sessions` and then `/speakers` and writes them into Room in one transaction per table. If it fails, the saved data stays as it is.
- The ViewModel refreshes when it starts and on pull to refresh. With nothing saved, a failure shows a full error state with Retry. With saved data, it shows a snackbar instead ("You are offline. Showing the saved schedule.").
- `SyncWorker` runs the same use case in the background on Android.

### UI state

`SessionsViewModel` exposes one `StateFlow<SessionsViewState>`, takes `SessionsEvent`s and sends one-off `SessionsEffect`s for snack bars. The UI collects the state with `collectAsStateWithLifecycle()` and the effects only while the screen is started.

`SessionsMasterDetail` checks the window width class. Compact shows the list or the detail with a back arrow. Medium and wider shows both panes. The selection lives in the ViewModel, so rotating or resizing keeps the open session.

## API

Mock API: `https://694e2d80b5bc648a93bf8dd0.mockapi.io/api/v1/`

- `GET /sessions`
- `GET /speakers` (each speaker has a `sessionId`)

The instructions also list `/sessions/:id/speakers`. The app uses `/speakers` on the same base URL instead. Only sessions 1 to 50 have a speaker, so `/sessions/51…100/speakers` returns 404. One `/speakers` call stores every speaker in Room in a single refresh, so speakers are available offline even for sessions the user hasn't opened yet.

The base URL is in `shared/src/commonMain/kotlin/com/droidcon/global/core/data/network/Constants.kt`.

## Running the app

Requirements: Android Studio with the Kotlin Multiplatform plugin, JDK 17 or newer, and Xcode on macOS for iOS.

### Android

Run the `composeApp` configuration, or:

```bash
./gradlew :composeApp:installDebug
```

### iOS

Open `iosApp/iosApp.xcodeproj` in Xcode and run on a simulator with iOS 18.2 or newer, or pick the `iosApp` configuration in Android Studio.

### Desktop

```bash
./gradlew :composeApp:run
```

Make the window narrower than 600dp to see the single-pane layout.

## Tests

```bash
./gradlew :shared:allTests :composeApp:allTests :shared:testDebugUnitTest :composeApp:testDebugUnitTest
```

- `SessionRepositoryITest` and `SpeakerRepositoryITest`: cached data without network, refresh replaces the cache, no internet keeps the cache, server errors are mapped
- `SessionsViewModelTest`: loading, cached data, error state vs snackbar, retry, selecting a session and going back
- `GroupByDayTest`: sessions grouped by local day

They run on Android, iOS simulator and desktop.

