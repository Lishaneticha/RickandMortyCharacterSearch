# Rick & Morty Character Search

A native Kotlin / Jetpack Compose app built for the Android code challenge. Everything stays local; no repository, release, or submission has been published.

## Run

Open this folder in Android Studio, sync Gradle, and run the `app` configuration on an Android device or emulator (Android 7.0 / API 24 or newer). Internet access is required for live results and images. No API key is needed.

```sh
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest :app:lintDebug
./gradlew :app:connectedDebugAndroidTest
```

The debug APK is generated at `app/build/outputs/apk/debug/app-debug.apk`. The connected tests require a running emulator or attached device.

## Behavior

- Search updates on every text change; an empty name browses all characters.
- A progress bar displays while requests run, without blocking typing.
- Each new search cancels the previous request. A generation guard also rejects stale responses.
- Status filters use the API, with a load-more button for additional result pages.
- Character cards open a detail screen with a full-width portrait, name, species, status, origin, optional type, and formatted creation date.
- Empty results, failed requests, failed images, and pagination failures have distinct states. Failed requests can be retried.
- Uses an adaptive grid, system light/dark theme, accessible image descriptions, text status labels, and standard Material controls.
- Search and filter survive process recreation through SavedStateHandle; the ViewModel also preserves results and the open detail through rotation. The in-memory grid remains composed beneath details to preserve scroll position.

## Code guide

- `data/CharacterRepository.kt`: models, repository interface, API query encoding, JSON parsing, and cancellable asynchronous OkHttp calls. API 404 responses represent no matching characters; other failures surface as errors.
- `CharacterViewModel.kt`: immutable UI state, request cancellation, paging, selection, and date formatting. Dates use the device locale and the UTC calendar date from the API.
- `MainActivity.kt`: Compose search, grid, loading/error/empty states, and detail screen.
- `ui/theme`: Material 3 colors and typography.

OkHttp handles networking on its worker threads; JSON parsing runs in its callback. Coil loads and caches images. A ViewModel exposes StateFlow, collected with the screen lifecycle. These keep the app small enough to explain in a code review without adding a dependency injection framework or a navigation framework for two screens.

## Verification

Unit tests cover query encoding, JSON mapping, pagination, API 404/server-error behavior, cancellation on new keystrokes, retry, filter resets, and date formatting. Compose tests cover typing, opening details, optional type visibility, and returning to the grid.

Live data comes from the public [Rick and Morty API](https://rickandmortyapi.com/documentation/). There is no offline database; previously loaded images may be cached by Coil. No optional sharing or shared-image transition is implemented.
