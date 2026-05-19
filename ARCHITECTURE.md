# ARCHITECTURE.md — KMP Dashboard

## 1. Module graph

```
┌────────────────────────┐        ┌────────────────────────┐
│      androidApp        │        │        iosApp          │
│ (Compose, Material 3)  │        │  (SwiftUI + SKIE)      │
└────────────┬───────────┘        └────────────┬───────────┘
             │  observes State / dispatches Intent (shared API)
             ▼                                  ▼
                  ┌────────────────────────────────────┐
                  │             shared (KMP)           │
                  │  presentation: DashboardStore (MVI)│
                  │  domain: models, use cases         │
                  │  data: repositories (interface)    │
                  │  data.fake: in-memory fixtures     │
                  │  di: Koin module                   │
                  └────────────────────────────────────┘
```

The Android and iOS apps depend on `shared` only. They never import each other. UI frameworks (Compose / SwiftUI) live exclusively in their respective `*App/` modules.

## 2. Clean architecture layers (inside `shared/`)

| Layer | Package | Knows about | Notes |
| --- | --- | --- | --- |
| Domain | `com.wea.dashboard.domain` | Nothing | Pure Kotlin data classes + `interface` use cases + repository interfaces. No platform, no Compose, no Coroutines except `suspend fun` signatures. |
| Data | `com.wea.dashboard.data` | Domain | Repository implementations. `FakeDashboardRepository` is the only impl in v1; ready to be replaced by `WealthBackendDashboardRepository` without store changes. |
| Presentation (MVI) | `com.wea.dashboard.store` | Domain | `DashboardStore`, `DashboardState`, `DashboardIntent`, `DashboardReducer`. Owns its `CoroutineScope`. |
| DI | `com.wea.dashboard.di` | All of the above | Koin `dashboardModule` that wires `Dispatchers`, repository, use case, and store factory. |

Dependency rule: **upper layers know about lower; lower never depend up.** Enforced by package structure + (post-v1) ArchUnit-style tests in `shared/commonTest`.

## 3. MVI store shape

```kotlin
sealed interface DashboardIntent {
    data object Load : DashboardIntent
    data object Refresh : DashboardIntent
    data object Retry : DashboardIntent
    data object OpenMenu : DashboardIntent
    data class OpenCategory(val categoryId: String) : DashboardIntent
}

data class DashboardState( /* see PLAN.md §4 */ )

class DashboardStore(
    private val loadDashboard: LoadDashboardUseCase,
    private val ioDispatcher: CoroutineDispatcher,
) {
    val state: StateFlow<DashboardState>
    val effects: SharedFlow<DashboardEffect>      // OpenMenu, OpenCategory → one-shot
    fun dispatch(intent: DashboardIntent)
}
```

- **Reducer is a pure function**: `(DashboardState, DashboardReducerInput) -> DashboardState` where `DashboardReducerInput` covers intents that change state plus internal `LoadResult.Success / Failure`.
- **Effects** are emitted via `MutableSharedFlow(extraBufferCapacity = 1)`. UI collects them in `LaunchedEffect`/`onAppear`.
- **No callbacks captured by view**: UI only knows `state: StateFlow` and `dispatch`.

## 4. Threading model

- `shared` ships a single `Dispatchers` abstraction: `AppDispatchers(io, default, main)`.
- Repository IO uses `withContext(dispatchers.io)`.
- Stores collect on `dispatchers.default`; `state` is exposed on the UI's preferred dispatcher (each platform wraps via `state.flowOn(...)`).
- iOS bridging: `MainScope()` + `SKIE` provides `Flow → AsyncSequence` conversion.

## 5. Error model

- Domain layer returns `Result<T>` (Kotlin `kotlin.Result` wrapper) from use cases.
- Repository never throws to callers — wraps IO exceptions into `DashboardError` sealed types: `Network`, `Unknown`.
- Store reduces a failure into `DashboardState.copy(error = <user-friendly>, isLoading = false)`.
- View renders a banner; `Retry` intent re-runs the use case.

## 6. DI graph (Koin)

```kotlin
val dashboardModule = module {
    single<AppDispatchers> { defaultAppDispatchers() }
    single<DashboardRepository> { FakeDashboardRepository() }
    factory { LoadDashboardUseCase(get()) }
    factory { DashboardStore(get(), get<AppDispatchers>().io) }
}
```

Both platforms call `initKoin(extraModules = ...)` at startup. Android calls from `Application.onCreate`; iOS via `KoinIosKt.doInitKoinIos()` exported by SKIE.

## 7. Navigation strategy

- **Android:** single Activity, single Composable destination managed by `androidx.navigation:navigation-compose`. One route: `"dashboard"`. The overflow menu opens a `ModalBottomSheet`.
- **iOS:** `NavigationStack` with one `DashboardView` root. Overflow shows a `.sheet`.
- The shared layer **does not** own navigation. It only emits effects; each platform owns its own navigator. This keeps store testable without a platform-aware nav contract.

## 8. Design system

Tokens are duplicated in each platform's UI module but generated from a single source: `shared/commonMain/.../tokens/Tokens.kt`. Each platform exposes typed accessors:

- Android: `DashboardTheme { ... }` MaterialTheme override with `LocalDashboardColors`.
- iOS: `enum DashboardColors` + `extension Color { static let dashboard = ... }`.

This keeps the visual contract enforced from one place; if a token changes in `shared`, both UIs are recompiled.

## 9. Testability

- **Domain:** trivially unit-testable, no platform.
- **Reducer:** pure → table-driven tests.
- **Store:** uses `TestDispatcher`, verifies state transitions for Load/Refresh/Retry and effect emission for OpenMenu/OpenCategory.
- **Repository:** `FakeDashboardRepository` returns deterministic data; tests assert the fixture is what the screenshot demands.
- **Android UI:** Compose previews per composable + a single Espresso smoke that launches `MainActivity` and asserts visible nodes ("Dashboard", "$5,639", "Family", etc.).
- **iOS UI:** SwiftUI previews + XCUITest smoke that walks the dashboard's accessibility identifiers.

## 10. Build & packaging

- Gradle Kotlin DSL, `kotlin("multiplatform")` 1.9.23, AGP 8.2.x, Compose Compiler 1.5.x.
- `shared` produces `commonMain` JVM + `androidMain` JVM (Android target) + `iosArm64` / `iosX64` / `iosSimulatorArm64` frameworks (`embedAndSignAppleFrameworkForXcode` task).
- Android: `./gradlew :androidApp:assembleDebug` → `androidApp/build/outputs/apk/debug/androidApp-debug.apk` → copied to `build/output/app.apk` and `apksigner verify`-ed.
- iOS: Xcode is unavailable on Linux. We ship a complete iOS source tree + an unsigned `app.ipa` stub bundle assembled from the SwiftUI sources (placeholder Mach-O omitted). Documented in `BUILD_REPORT.md` and `DECISIONS.md` D-005.

## 11. Observability (foundations)

Even pre-backend, the shared layer wires a `Logger` interface (Napier or Kermit not added to keep deps minimal — single `Logger` interface + platform impls):

- Android: `Log.d/Log.e`.
- iOS: `os_log`.

Every state transition can be logged at debug level. Production filtering is out of scope for v1.
