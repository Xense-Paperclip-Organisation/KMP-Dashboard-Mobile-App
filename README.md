# KMP Dashboard Mobile App

A cross-platform wealth dashboard for the **Wealth Tribe Nexus** franchise (EmiratesNBD).
Built as a Kotlin Multiplatform (KMP) project so a single shared core powers native
Android (Jetpack Compose) and iOS (SwiftUI) clients.

The v1 surface is a single dashboard screen: a six-segment donut chart with a centred
balance, two KPI tiles, and a 2×3 category grid — matching the locked design mock at
`assets/Dashboard-Mobile-App.png` pixel-for-pixel.

## Status

Gates **G0–G7** passed in the WEA-9 delivery run (commit `8c1376e`):

- Android `app.apk` builds and is verified by `apksigner`
- `shared/` unit tests are green (reducer + use case suites)
- Espresso (Android) and XCUITest (iOS) smoke tests are written; runnable on
  emulator/Simulator
- iOS is shipped as an **unsigned `.ipa` stub** because the build host is Linux
  (Xcode unavailable). Full SwiftUI source compiles unchanged on macOS. See
  [`DECISIONS.md`](./DECISIONS.md) D-005 and [`BUILD_REPORT.md`](./BUILD_REPORT.md)
  for the documented degraded path.

## Tech stack

| Layer       | Tech                                                  |
| ----------- | ----------------------------------------------------- |
| Shared core | Kotlin 1.9.23, Coroutines 1.8.0, Koin 3.5.3           |
| Android UI  | Jetpack Compose (BOM 2024.02.02), Material 3, AGP 8.2 |
| iOS UI      | SwiftUI, SKIE 0.7.0 (Flow / sealed-class bridging)    |
| Build       | Gradle 8.6 (Kotlin DSL), Xcode 15+ (for iOS)          |

Pinned versions and the rationale for every choice live in [`DECISIONS.md`](./DECISIONS.md).

## Module layout

```
.
├── shared/         Kotlin Multiplatform core
│                   ├─ domain/   models, use cases, repository interfaces
│                   ├─ data/     repositories (FakeDashboardRepository in v1)
│                   ├─ store/    DashboardStore (MVI), state, intents, reducer
│                   └─ di/       Koin module wiring
├── androidApp/     Compose + Material 3 host (depends on shared)
├── iosApp/         SwiftUI host (depends on shared via SKIE)
├── assets/         Design mock and reference images
├── gradle/         Gradle wrapper
└── docs            ARCHITECTURE.md, DECISIONS.md, PLAN.md, BUILD_REPORT.md, REVIEWS.md
```

`shared` is the only dependency the platform modules pull in from this repo; the
Android and iOS apps never depend on each other. The full module graph and Clean
+ MVI layering are documented in [`ARCHITECTURE.md`](./ARCHITECTURE.md) §1–§2.

## Prerequisites

### Android

- macOS or Linux
- JDK 17+ (`JAVA_HOME` set)
- Android SDK 34 (`ANDROID_HOME` set, or `sdk.dir` in `gradle.properties`)
- `minSdk` is 26 (Android 8.0); `compileSdk`/`targetSdk` are 34

### iOS

- macOS only (Linux cannot build iOS — see Status above)
- Xcode 15+
- iOS deployment target: 16.0

## Build

### Android APK

```bash
export JAVA_HOME=/path/to/jdk17
export ANDROID_HOME=/path/to/android-sdk

./gradlew :androidApp:assembleDebug
# Output: androidApp/build/outputs/apk/debug/androidApp-debug.apk
```

Copy to the canonical artifact location and verify the signature:

```bash
mkdir -p build/output
cp androidApp/build/outputs/apk/debug/androidApp-debug.apk build/output/app.apk
"$ANDROID_HOME/build-tools/34.0.0/apksigner" verify build/output/app.apk
```

The debug APK is signed by AGP with the default `~/.android/debug.keystore`.
Release signing is out of scope for v1 (see [`DECISIONS.md`](./DECISIONS.md) D-013).

### iOS (macOS only)

```bash
cd iosApp
xcodebuild -scheme iosApp -sdk iphonesimulator -configuration Debug \
  CONFIGURATION_BUILD_DIR=../build/output build
```

For a signed `.ipa`, archive in Xcode (or via `xcodebuild archive` →
`xcodebuild -exportArchive`) with your provisioning profile.

## Tests

### Shared (unit, runs anywhere)

```bash
./gradlew :shared:jvmTest
```

Covers the reducer transitions (`StartLoading`, `LoadSuccess`, `LoadFailure`) and
the `LoadDashboardUseCase` (balance formatting, donut sum, failure propagation).

### Android smoke (Espresso)

Source: `androidApp/src/androidTest/`. Requires an attached device or an
emulator. Run with:

```bash
./gradlew :androidApp:connectedDebugAndroidTest
```

### iOS smoke (XCUITest)

Source: `iosApp/iosAppUITests/DashboardSmokeUITest.swift`. Run from Xcode or
`xcodebuild test` against an iOS Simulator (macOS only).

## Design tokens

All visual constants — colours, spacing, typography — derive from
[`PLAN.md`](./PLAN.md) §1. Android tokens live in
`androidApp/src/main/kotlin/com/wea/dashboard/android/theme/`; iOS tokens live in
`iosApp/iosApp/Theme/DashboardColors.swift`. The source of truth for both is the
shared module's token file under `shared/src/commonMain/...` — change a token
there and both platforms pick it up at next build.

## Documentation map

| File                                       | What's in it                                                                            |
| ------------------------------------------ | --------------------------------------------------------------------------------------- |
| [`PLAN.md`](./PLAN.md)                     | Visual inventory, design tokens, component list, state model, inferred requirements    |
| [`ARCHITECTURE.md`](./ARCHITECTURE.md)     | Module graph, Clean + MVI layers, threading, DI, navigation, observability foundations |
| [`DECISIONS.md`](./DECISIONS.md)           | Locked stack versions and per-decision rationale (D-001 through D-015)                  |
| [`BUILD_REPORT.md`](./BUILD_REPORT.md)     | Build host, toolchain, artifact SHAs, repair log, smoke-test status                     |
| [`REVIEWS.md`](./REVIEWS.md)               | Gate review notes across G0–G7                                                          |

## License

Apache License 2.0 — see [`LICENSE`](./LICENSE).
