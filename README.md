# Rick & Morty Character Search

A native Kotlin / Jetpack Compose app for searching Rick and Morty characters, browsing paginated results, and viewing character details.

## Screenshots

Captured on a Pixel 6a emulator running Android 14, using live API data.

| Character search | Character details |
| --- | --- |
| <img src="docs/screenshots/character-search.png" alt="Character search with status filters and a two-column grid of character portraits" width="300"> | <img src="docs/screenshots/character-detail.png" alt="Rick Sanchez details showing his portrait, status, species, origin, and creation date" width="300"> |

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

## Technology stack

| Technology | Purpose |
| --- | --- |
| Jetpack Compose / Material 3 | Search and detail screens, adaptive grid, and light/dark themes. |
| ViewModel / StateFlow | Own immutable UI state and expose updates to Compose. |
| Hilt | Inject the repository, network dependencies, and saved state. |
| Retrofit / OkHttp | Define suspend API calls and perform cancellable HTTP requests. |
| Moshi / KSP | Generate JSON adapters and Hilt dependency wiring at build time. |
| Coil | Load and cache character portraits. |
| JUnit / coroutine test utilities / MockWebServer | Test state transitions, formatting, and repository behavior. |
| Compose UI tests | Verify screen interactions and production Hilt startup. |

## Code architecture

The app uses MVVM with a repository interface and unidirectional data flow. Its package and application ID are `com.lishangeleta.rickandmorty`.

```mermaid
flowchart TD
    Activity[MainActivity] --> Route[CharacterRoute]
    Route -->|State and callbacks| Views[CharacterApp, SearchScreen, DetailScreen]
    Views -->|User actions| VM[CharacterViewModel]
    VM -->|SearchUiState via StateFlow| Route
    VM --> Repo[CharacterRepository]
    Repo --> Impl[CharacterRepositoryImpl]
    Impl --> API[Retrofit CharacterApi]
    API -->|Shared CharacterResponse model| Impl
```

### Source layout

Paths below are relative to `app/src/main/java/com/lishangeleta/rickandmorty/`.

```text
RickAndMortyApplication.kt        @HiltAndroidApp
MainActivity.kt                  @AndroidEntryPoint and Compose host
di/
  NetworkModule.kt               Singleton OkHttp, Moshi, Retrofit, and API
  RepositoryModule.kt            Binds the repository interface to its implementation
data/
  remote/
    CharacterApi.kt              Retrofit suspend search endpoint
  model/
    Character.kt                 Shared Character and CharacterOrigin models
    CharacterResponse.kt         Pagination wrapper and PageInfo
  repository/
    CharacterRepository.kt       Data access contract
    CharacterRepositoryImpl.kt   API calls and HTTP error handling
ui/
  navigation/
    CharacterRoute.kt            Lifecycle-aware ViewModel connection
    CharacterApp.kt              Search/detail composition and back handling
  search/
    SearchScreen.kt              Search form, grid, and result states
    CharacterViewModel.kt        @HiltViewModel; search, paging, selection, and retry
    SearchUiState.kt             Immutable screen state
  detail/
    DetailScreen.kt              Full-width portrait and character metadata
  components/
    CharacterComponents.kt       Shared portrait and status components
  theme/                          Material 3 light/dark colors and typography
util/
  CharacterDateFormatter.kt      Localized creation date using the UTC calendar date
```

Date-formatting tests live under `test/.../util/CharacterDateFormatterTest.kt`. ViewModel tests live under `app/src/test/java/com/lishangeleta/rickandmorty/ui/search/CharacterViewModelTest.kt`. Repository tests live under `test/.../data/repository/`; Compose and Hilt startup tests live under `androidTest/.../`.

### Responsibilities and dependency injection

| Component | Responsibility |
| --- | --- |
| `SearchScreen` / `DetailScreen` | Render state and send user actions through callbacks. |
| `CharacterViewModel` | Manage search, filters, loading, pagination, selection, and retries. |
| `SearchUiState` | Represent the current screen data, loading flag, and error message. |
| `CharacterRepository` | Define the data contract consumed by the ViewModel. |
| `CharacterRepositoryImpl` | Call Retrofit and handle HTTP responses, including empty search results. |
| `CharacterApi` | Declare the endpoint and query parameters. |
| `data/model` | Provide shared JSON and application models. |
| `util` | Hold stateless helpers independent of screens and ViewModels. |

Hilt initializes through `RickAndMortyApplication`. `NetworkModule` provides singleton network objects, and `RepositoryModule` binds `CharacterRepository` to `CharacterRepositoryImpl`. Hilt injects the repository and `SavedStateHandle` into `CharacterViewModel`; the Activity retrieves it through the standard lifecycle API.

`CharacterRoute` collects the read-only `StateFlow` with `collectAsStateWithLifecycle` and supplies state and callbacks to `CharacterApp`. Stateless screens render state and report user actions. `CharacterApp` displays details when a character is selected and handles back navigation. The search grid remains composed beneath details, preserving its scroll position; its accessibility semantics are hidden while details are open. This uses the original state-based screen switching, without an additional navigation dependency.

Models live in `data/model` and are shared by Retrofit, the repository, ViewModel, and UI. Moshi decodes `CharacterResponse.results` directly into `Character` objects, with no separate DTOs or mapping functions. `Character.origin` matches the API object and the detail screen reads `origin.name`. Pagination uses `info.count` and `info.next`. Essential fields are required; an omitted type defaults to an empty string.

Utility functions that do not own UI state live in `util/`. `CharacterDateFormatter.kt` exposes a pure Kotlin function with no Android, ViewModel, repository, or Hilt dependency. Its tests live in the matching `util` test package.

### Design decisions

- **Shared models:** This small app uses the same models for JSON decoding and display, avoiding a separate DTO layer and mapping code. The tradeoff is that the UI consumes the API's model shape.
- **Repository interface and implementation:** The ViewModel depends on `CharacterRepository`. Hilt supplies `CharacterRepositoryImpl` in the app; unit tests supply fake repositories.
- **One ViewModel:** Details display an already-loaded character and handle back navigation, so they do not need a separate ViewModel or network request.
- **Focused utility functions:** Date formatting stays in `util/CharacterDateFormatter.kt`, with its existing filename and a matching unit test package. It does not need dependency injection.

### Search lifecycle and errors

1. Every text or filter change immediately updates state and requests page one.
2. The ViewModel cancels the previous coroutine. Retrofit cancels its underlying OkHttp call, and a generation counter rejects stale responses.
3. Loading state appears without blocking input. Networking and Moshi decoding run through OkHttp worker callbacks.
4. The repository returns the decoded models, which update the UI state.
5. Additional pages append results, removing duplicate IDs. Pagination failures preserve loaded results and offer retry.

The production endpoint uses HTTPS and a 20-second total call timeout. API 404 responses become empty results; other HTTP, connection, empty-body, or parsing failures become retryable errors. Coil independently loads and caches portraits, with loading and error placeholders. There is no offline database.

`SavedStateHandle` stores the query, status, and selected character ID. Loaded results and selection survive configuration changes in the ViewModel. After process recreation, results are refetched and selection is restored when its character appears in a loaded page; result lists and fetched page history are not persisted.

## Verification

Unit tests cover query encoding, shared-model decoding, optional fields, pagination, HTTP errors, malformed and empty responses, request cancellation, retries, filter resets, and dates. Compose tests cover typing, opening details, optional type visibility, and returning to search. An Activity test exercises the production Hilt graph and query retention through Activity recreation.

The latest checks passed: debug APK build, 9 unit tests, 3 emulator tests, and lint with no errors. The commands in the Run section reproduce these checks; emulator tests require a connected device or emulator.

## Potential improvements

These are follow-up ideas, not implemented features:

- Represent errors with explicit types and resolve localized messages in the UI. The current ViewModel uses one generic error message.
- Fetch a saved character ID directly to restore details after process recreation, even when that character belongs to a later search page.
- Track the failed page explicitly and guard retries while another request is running.

Live data comes from the public [Rick and Morty API](https://rickandmortyapi.com/documentation/). Optional sharing and shared-image transitions are not implemented.
