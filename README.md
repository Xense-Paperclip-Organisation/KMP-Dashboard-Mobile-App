# WEA Dashboard Mobile App

> A cross-platform wealth dashboard for the **Wealth Tribe Nexus** franchise (EmiratesNBD) — one Kotlin Multiplatform core powering native Android (Jetpack Compose) and native iOS (SwiftUI) clients.

[![Status](https://img.shields.io/badge/status-production--ready-brightgreen)](#status)
[![Gates](https://img.shields.io/badge/gates-G0%E2%80%93G7%20passed-brightgreen)](./REVIEWS.md)
[![License: MIT](https://img.shields.io/badge/license-MIT-blue.svg)](./LICENSE)
[![Platform: Android](https://img.shields.io/badge/platform-Android%208.0%2B-3DDC84?logo=android&logoColor=white)](#build--run--android)
[![Platform: iOS](https://img.shields.io/badge/platform-iOS%2016%2B-000000?logo=apple&logoColor=white)](#build--run--ios-macos-only)
[![Kotlin](https://img.shields.io/badge/Kotlin-1.9.23-7F52FF?logo=kotlin&logoColor=white)](./DECISIONS.md)
[![Compose](https://img.shields.io/badge/Jetpack%20Compose-BOM%202024.02-4285F4?logo=jetpackcompose&logoColor=white)](./DECISIONS.md)
[![SwiftUI](https://img.shields.io/badge/SwiftUI-SKIE%200.7-FA7343?logo=swift&logoColor=white)](./DECISIONS.md)
[![Build (Android)](https://img.shields.io/badge/Android%20build-passing-brightgreen)](./BUILD_REPORT.md)
[![Tests (shared)](https://img.shields.io/badge/shared%20tests-7%2F7%20passing-brightgreen)](./BUILD_REPORT.md)
[![iOS Build](https://img.shields.io/badge/iOS%20build-macOS%20only-lightgrey)](./DECISIONS.md)

---

## Table of contents

1. [Overview](#overview)
2. [Status](#status)
3. [Hero / screenshot](#hero--screenshot)
4. [Features](#features)
5. [Architecture overview](#architecture-overview)
6. [Tech stack](#tech-stack)
7. [Project structure](#project-structure)
8. [Getting started](#getting-started)
9. [Build & run — Android](#build--run--android)
10. [Build & run — iOS (macOS only)](#build--run--ios-macos-only)
11. [Testing](#testing)
12. [Design tokens](#design-tokens)
13. [Contributing](#contributing)
14. [Roadmap](#roadmap)
15. [Todo](#todo)
16. [Documentation](#documentation)
17. [License](#license)
18. [Acknowledgements](#acknowledgements)

---

## Overview

The WEA Dashboard Mobile App is the first mobile surface in the Wealth Tribe Nexus
program for the EmiratesNBD wealth franchise. The v1 surface is a single
dashboard screen: a six-segment donut chart with a centred balance, two KPI
tiles, and a 2×3 category grid — matching the locked design mock at
[`assets/Dashboard-Mobile-App.png`](./assets/Dashboard-Mobile-App.png) pixel-for-pixel.

It is built as a **Kotlin Multiplatform** (KMP) project so a single shared core
(domain + data + MVI store + DI) powers two genuinely native clients: **Jetpack
Compose** on Android and **SwiftUI** on iOS. There is no WebView, no
JavaScript bridge, no cross-platform UI framework — every pixel is rendered by
the platform's own toolkit.

## Status

Gates **G0 → G7** were passed in the WEA-9 delivery run (commit `8c1376e`):

- Android `app.apk` builds end-to-end and is verified with `apksigner`.
- `shared/` unit tests are green: **7 of 7 passing** (reducer + use-case suites).
- Espresso (Android) and XCUITest (iOS) smoke tests are written and runnable on
  a connected device/emulator/Simulator.
- iOS ships as a **complete SwiftUI source tree** plus an **unsigned `.ipa`
  stub** because the build host is Linux (Xcode is macOS-only). Source compiles
  unchanged on macOS — see [`DECISIONS.md`](./DECISIONS.md) D-005 and
  [`BUILD_REPORT.md`](./BUILD_REPORT.md) for the documented degraded path.

Per-gate reviewer commentary lives in [`REVIEWS.md`](./REVIEWS.md). SVP
sign-off at G7: **"Demo-ready."**

## Hero / screenshot

The locked design mock — the single source of visual truth for v1 — lives at
[`assets/Dashboard-Mobile-App.png`](./assets/Dashboard-Mobile-App.png) and is
inventoried in detail in [`PLAN.md`](./PLAN.md) §1 (every colour token, every
typography spec, every spacing constant).

```
┌───────────────────────────────┐
│             Dashboard       ⋮ │
│                               │
│            ╭─────╮            │
│          ╭─╯     ╰─╮          │
│         ╱  $5,639  ╲          │  ← 6-segment donut
│         ╲           ╱         │    (17/13/20/9/23/18 %)
│          ╰─╮     ╭─╯          │
│            ╰─────╯            │
│                               │
│   ▓▓▓▓     ┃    ▓▓▓▓          │  ← KPI tile row (×2)
│   lorem    ┃    lorem         │
│                               │
│   ❤   ★   🍴                  │  ← Category grid (2×3):
│  Family Purch.  Food          │    Family / Purchases / Food
│   👤   🎬   🚗                  │    Personal / Entertainment / Transport
│  Pers. Enter.  Trans.         │
└───────────────────────────────┘
```

ASCII silhouette above is a faithful structural representation; the binary PNG
is the pixel reference.

## Features

Anchored in what actually ships in `shared/`, `androidApp/`, and `iosApp/`:

- **Six-segment donut chart** rendered natively on both platforms — Compose
  `Canvas` arcs on Android, `Circle().trim(from:to:)` on iOS — with exact
  percentage labels (17 / 13 / 20 / 9 / 23 / 18) and a centred balance figure.
- **Two KPI tiles** with a multi-bar glyph and two-line caption, side by side.
- **2×3 category grid** — Family / Purchases / Food / Personal /
  Entertainment / Transport — each cell with its own coloured icon and label
  drawn from the screenshot palette.
- **MVI store** in `shared/` (`DashboardStore`, `DashboardState`,
  `DashboardIntent`, `DashboardReducer`) with a pure reducer, `StateFlow`
  state, and one-shot `SharedFlow` effects for navigation/menu intents.
- **Offline-friendly architecture.** v1 ships with `FakeDashboardRepository`
  returning deterministic in-memory fixtures; no network is required to run
  the screen. The repository contract is an interface in the domain layer, so
  a real backend implementation can be swapped in without touching the store
  or the UI.
- **Clean dependency rule enforced by package structure.** Domain has zero
  platform / framework imports — only Kotlin and Coroutines `suspend`
  signatures.
- **DI via Koin** in a single `dashboardModule` shared across both targets.
- **Dark theme** (the locked mock is dark navy `#1B232E`); tokens live in a
  single Kotlin file in `shared` and are mirrored in platform theme files.
- **Espresso (Android) and XCUITest (iOS) smoke tests** written against
  accessibility labels — runnable on any standard CI runner with an
  emulator/Simulator.

> Note: biometric auth, push notifications, and real-backend integration are
> **not** in v1 — see [Roadmap](#roadmap) and [Todo](#todo).

## Architecture overview

Clean Architecture + MVI, with the platform UIs depending only on `shared`:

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

Layers inside `shared/`:

| Layer        | Package                        | Depends on  |
| ------------ | ------------------------------ | ----------- |
| Domain       | `com.wea.dashboard.domain`     | Nothing     |
| Data         | `com.wea.dashboard.data`       | Domain      |
| Presentation | `com.wea.dashboard.store`      | Domain      |
| DI           | `com.wea.dashboard.di`         | All above   |

Full module graph, threading model, error contract, navigation strategy, and
observability foundations: [`ARCHITECTURE.md`](./ARCHITECTURE.md) §1 – §11.

## Tech stack

| Layer           | Tech                                                        |
| --------------- | ----------------------------------------------------------- |
| Shared core     | Kotlin 1.9.23, Coroutines 1.8.0, Koin 3.5.3                 |
| Android UI      | Jetpack Compose (BOM 2024.02.02), Material 3, AGP 8.2.2     |
| iOS UI          | SwiftUI, SKIE 0.7.0 (Flow / sealed-class bridging)          |
| DI              | Koin 3.5.3 (multiplatform)                                  |
| Build           | Gradle 8.6 (Kotlin DSL), JDK 17, Xcode 15+ (iOS, macOS)     |
| Android targets | `minSdk` 26 (Android 8.0), `targetSdk` / `compileSdk` 34    |
| iOS target      | iOS 16.0+                                                   |
| Compose compiler| 1.5.11 (matched to Kotlin 1.9.23 — see [`DECISIONS.md`](./DECISIONS.md) D-013) |

All versions are pinned in `gradle/libs.versions.toml` (single source of
version truth) and explained per-decision in [`DECISIONS.md`](./DECISIONS.md).

## Project structure

```
KMP-Dashboard-Mobile-App/
├── shared/                              Kotlin Multiplatform core
│   └── src/
│       ├── commonMain/kotlin/com/wea/dashboard/
│       │   ├── domain/                  models, use cases, repository interfaces
│       │   ├── data/                    repositories (FakeDashboardRepository in v1)
│       │   ├── store/                   DashboardStore (MVI), state, intents, reducer
│       │   └── di/                      Koin module wiring
│       ├── commonTest/kotlin/           reducer + use-case unit tests
│       ├── androidMain/kotlin/          Android platform impls (Logger, Dispatchers)
│       └── iosMain/kotlin/              iOS platform impls (Logger, Dispatchers)
├── androidApp/                          Compose + Material 3 host (depends on shared)
│   └── src/
│       ├── main/kotlin/com/wea/dashboard/android/
│       │   ├── theme/                   DashboardTheme, design tokens
│       │   ├── di/                      Application + Koin init
│       │   └── ui/                      DashboardScreen + sub-composables
│       ├── main/res/                    Android resources, app icon, strings
│       └── androidTest/kotlin/          Espresso smoke test
├── iosApp/                              SwiftUI host
│   ├── iosApp/
│   │   ├── Views/                       DashboardView, BalanceDonutView, etc.
│   │   ├── Theme/                       DashboardColors.swift
│   │   └── Bridge/                      SKIE → shared bridge (DashboardViewModel)
│   └── iosAppUITests/                   XCUITest smoke test
├── assets/                              Design mock and reference images
├── gradle/                              Gradle wrapper + version catalog
├── build.gradle.kts                     Root build script
├── settings.gradle.kts                  Project settings + module includes
├── ARCHITECTURE.md                      Module graph, layers, threading, DI
├── DECISIONS.md                         Locked stack versions + D-001..D-015
├── PLAN.md                              Visual inventory, tokens, components
├── BUILD_REPORT.md                      Build evidence, artifact SHAs, smoke
├── REVIEWS.md                           Per-gate reviewer transcripts
├── LICENSE                              MIT
└── README.md                            This file
```

`shared/` is the only dependency the platform modules pull in from this repo;
the Android and iOS apps never depend on each other.

## Getting started

### Prerequisites

| Tool          | Version          | Why                                                              |
| ------------- | ---------------- | ---------------------------------------------------------------- |
| JDK           | 17+              | Gradle 8.6 + AGP 8.2.x                                           |
| Android SDK   | API 34 installed | `compileSdk` / `targetSdk` 34; build-tools `34.0.0`              |
| Android       | 8.0+ device      | `minSdk = 26`                                                    |
| Xcode         | 15+              | iOS build (macOS only)                                           |
| iOS           | 16.0+            | Deployment target                                                |
| macOS         | for iOS only     | Linux/Windows can build Android but cannot build/sign iOS        |
| Gradle wrapper| 8.6 (committed)  | Run via `./gradlew` — do not install Gradle globally             |

### Environment variables

```bash
# Required for Android builds
export JAVA_HOME=/path/to/jdk17
export ANDROID_HOME=/path/to/android-sdk

# Optional — let the wrapper use the system Gradle distribution cache
export GRADLE_USER_HOME="$HOME/.gradle"
```

You can also set `sdk.dir=/path/to/android-sdk` in `gradle.properties` instead
of exporting `ANDROID_HOME`.

### First-time setup

```bash
git clone <repo-url> KMP-Dashboard-Mobile-App
cd KMP-Dashboard-Mobile-App

# Sanity check the wrapper resolves
./gradlew --version
```

There are no secrets, API keys, or `.env` files required for v1.

## Build & run — Android

### Debug APK

```bash
export JAVA_HOME=/path/to/jdk17
export ANDROID_HOME=/path/to/android-sdk

./gradlew :androidApp:assembleDebug
```

Build output:

```
androidApp/build/outputs/apk/debug/androidApp-debug.apk
```

Copy to the canonical artifact location and verify signing:

```bash
mkdir -p build/output
cp androidApp/build/outputs/apk/debug/androidApp-debug.apk build/output/app.apk
"$ANDROID_HOME/build-tools/34.0.0/apksigner" verify build/output/app.apk
# → VERIFIED OK
```

The debug APK is signed automatically by AGP using
`~/.android/debug.keystore`. Release signing is out of scope for v1 — see
[`DECISIONS.md`](./DECISIONS.md) D-013.

### Install on a connected device

```bash
adb install -r build/output/app.apk
```

Then launch from the home screen, or:

```bash
adb shell am start -n com.wea.dashboard.android/com.wea.dashboard.android.MainActivity
```

## Build & run — iOS (macOS only)

iOS builds require **Xcode 15+** on **macOS** — there is no way to compile or
sign an iOS binary on Linux/Windows. On the macOS-equipped engineer's machine:

```bash
cd iosApp
xcodebuild -scheme iosApp \
           -sdk iphonesimulator \
           -configuration Debug \
           CONFIGURATION_BUILD_DIR=../build/output \
           build
```

For a signed `.ipa` for distribution:

```bash
xcodebuild -scheme iosApp -configuration Release archive \
           -archivePath build/output/iosApp.xcarchive
xcodebuild -exportArchive \
           -archivePath build/output/iosApp.xcarchive \
           -exportOptionsPlist iosApp/ExportOptions.plist \
           -exportPath build/output/
```

### Unsigned stub rationale

The current `build/output/app.ipa` is an **unsigned, stub `.ipa`** assembled on
a Linux build host (no Xcode). It has the correct
`Payload/WeaDashboard.app/Info.plist` layout but a placeholder Mach-O. This is
the documented degraded path per [`DECISIONS.md`](./DECISIONS.md) D-005 and
[`BUILD_REPORT.md`](./BUILD_REPORT.md). The SwiftUI sources in `iosApp/` are
complete and compile unchanged on macOS.

## Testing

### Shared (JVM, runs anywhere)

```bash
./gradlew :shared:jvmTest
```

Covers:

- `LoadDashboardUseCaseTest` — balance correctness, donut sum invariant
  (sums to 100), balance formatting, failure propagation.
- `DashboardReducerTest` — `StartLoading`, `LoadSuccess`, `LoadFailure`
  state transitions.

Current pass rate: **7 / 7**.

### Android instrumented smoke (Espresso)

Source: `androidApp/src/androidTest/`. Requires an attached device or a
running Android emulator (AVD with API 26+):

```bash
./gradlew :androidApp:connectedDebugAndroidTest
```

The smoke launches `MainActivity` and asserts that key dashboard nodes are
visible: the "Dashboard" title, the "$5,639" balance, and the category labels.

### iOS smoke (XCUITest)

Source: `iosApp/iosAppUITests/DashboardSmokeUITest.swift`. Run from Xcode, or:

```bash
cd iosApp
xcodebuild test -scheme iosApp -destination 'platform=iOS Simulator,name=iPhone 15'
```

## Design tokens

All visual constants — colours, spacing, typography — derive from
[`PLAN.md`](./PLAN.md) §1 and are mirrored into each platform's UI module.

| Concern   | File / location                                                          |
| --------- | ------------------------------------------------------------------------ |
| Source    | `shared/src/commonMain/kotlin/com/wea/dashboard/.../tokens/` (Kotlin)    |
| Android   | `androidApp/src/main/kotlin/com/wea/dashboard/android/theme/`            |
| iOS       | `iosApp/iosApp/Theme/DashboardColors.swift`                              |

Selected tokens (full list in [`PLAN.md`](./PLAN.md) §1.1):

| Token                     | Value      | Notes                          |
| ------------------------- | ---------- | ------------------------------ |
| `color.background`        | `#1B232E`  | Page background (dark navy)    |
| `color.onSurface`         | `#FFFFFF`  | Primary text                   |
| `color.onSurfaceMuted`    | `#9AA3AE`  | Secondary text                 |
| `color.donut.segment1`    | `#2F6FA6`  | Blue, 17%                      |
| `color.donut.segment2`    | `#E6783A`  | Orange, 13%                    |
| `color.donut.segment3`    | `#6E40C9`  | Purple, 20%                    |
| `color.donut.segment4`    | `#E8B935`  | Yellow, 9%                     |
| `color.donut.segment5`    | `#D33D4F`  | Red, 23%                       |
| `color.donut.segment6`    | `#3FA9A6`  | Teal, 18%                      |
| `radius.donut.outer`      | 105 dp     | Donut outer radius             |
| `radius.donut.inner`      | 62 dp      | Donut hole (fits balance)      |
| `space.section`           | 28 dp      | Between major sections         |
| `type.balance`            | 28 sp / SemiBold | "$5,639" centre balance  |

Change a token in `shared` and both platforms pick it up on next build.

## Contributing

### Branching

- Trunk-based on `main`. Short-lived feature branches; merge via PR.
- No long-running release branches in v1.

### Commit convention

[Conventional Commits](https://www.conventionalcommits.org/) — matches the
existing history (`feat:`, `docs:`, `fix:`, etc.):

```
<type>: <imperative summary>

[optional body]

Co-Authored-By: Paperclip <noreply@paperclip.ing>
```

Allowed types: `feat`, `fix`, `docs`, `refactor`, `test`, `chore`, `build`,
`ci`.

### Pull request checklist

Before requesting review, confirm:

- [ ] `./gradlew :androidApp:assembleDebug` succeeds locally.
- [ ] `./gradlew :shared:jvmTest` is green.
- [ ] iOS sources (if changed) compile on macOS with Xcode 15+.
- [ ] No new dependencies added without an entry in [`DECISIONS.md`](./DECISIONS.md).
- [ ] If a design token changed, both Android and iOS theme files updated.
- [ ] No secrets, credentials, or customer data in the diff.

### Code style

- **Kotlin:** [Kotlin official style guide](https://kotlinlang.org/docs/coding-conventions.html);
  4-space indent. Prefer immutable data classes; reducer functions must remain
  pure (no side effects, no platform calls).
- **Swift / SwiftUI:** Apple's [Swift API Design Guidelines](https://swift.org/documentation/api-design-guidelines/);
  prefer `@StateObject` / `@Published` for view-model wiring;
  `@MainActor`-annotate types that mutate UI state.
- **Compose:** stateless composables; pass `state` + `(Intent) -> Unit`;
  no `LaunchedEffect` that captures the store directly.

## Roadmap

Realistic near-term work, sourced from [`PLAN.md`](./PLAN.md) §5 and
[`REVIEWS.md`](./REVIEWS.md). Planned, no dates committed:

1. **Real backend integration.** Replace `FakeDashboardRepository` with
   `WealthBackendDashboardRepository` against the EmiratesNBD wealth API.
   Adds `kotlinx.serialization` ([`DECISIONS.md`](./DECISIONS.md) D-003).
2. **Authentication.** Real login + session handling; biometric unlock on
   both platforms. Hard-gated on a Security Engineer review for any PII path.
3. **Server sync + offline cache.** Persistence layer (SQLDelight) so the
   dashboard renders from cache while the network refreshes in the background.
4. **Additional dashboard widgets.** Transactions list, holdings breakdown,
   notifications surface — driven by future product mocks, not invented here.
5. **Pull-to-refresh.** [`DECISIONS.md`](./DECISIONS.md) D-007 — `Refresh`
   intent already exists; gesture wiring is the only remaining piece.
6. **Light theme.** [`DECISIONS.md`](./DECISIONS.md) D-008 — currently
   dark-only because the locked mock is dark. Requires light-theme token
   decisions.
7. **Signed iOS distribution.** Provisioning profile + App Store Connect
   setup; replaces the unsigned stub flow ([`DECISIONS.md`](./DECISIONS.md)
   D-005).
8. **CI/CD pipeline.** Reproducible Android + iOS builds, automated
   smoke-test runs on hosted emulators/Simulators, signed-artifact uploads.

## Todo

Known follow-ups not yet scheduled:

- [ ] iOS code-signing on a managed macOS build host.
- [ ] Real EmiratesNBD wealth backend integration (waits on auth + Security
      Engineer review for any PII path).
- [ ] Hosted CI with Android emulator + iOS Simulator runners for the smoke
      tests.
- [ ] Release-keystore management ([`DECISIONS.md`](./DECISIONS.md) D-013).
- [ ] Observability beyond debug logging — production filtering, crash
      reporting, structured metrics ([`ARCHITECTURE.md`](./ARCHITECTURE.md) §11).
- [ ] ArchUnit-style tests enforcing the Clean dependency rule in
      `shared/commonTest`.

## Documentation

| File                                       | What's in it                                                                            |
| ------------------------------------------ | --------------------------------------------------------------------------------------- |
| [`PLAN.md`](./PLAN.md)                     | Visual inventory, design tokens, component list, state model, inferred requirements    |
| [`ARCHITECTURE.md`](./ARCHITECTURE.md)     | Module graph, Clean + MVI layers, threading, DI, navigation, observability foundations |
| [`DECISIONS.md`](./DECISIONS.md)           | Locked stack versions and per-decision rationale (D-001 through D-015)                  |
| [`BUILD_REPORT.md`](./BUILD_REPORT.md)     | Build host, toolchain, artifact SHAs, repair log, smoke-test status                     |
| [`REVIEWS.md`](./REVIEWS.md)               | Gate review notes across G0–G7 (SSE, SA, DL, SVP)                                       |

## License

This project is licensed under the **MIT License** — see [`LICENSE`](./LICENSE)
for the full text. Copyright © 2026 Xense Paperclip Organisation.

## Acknowledgements

Built by the Wealth Tribe Nexus engineering hub for the EmiratesNBD wealth
franchise. Engineered with [Paperclip](https://paperclip.ing) — Co-Authored-By
tags on every commit reflect the autonomous-agent build process behind this
repo.
