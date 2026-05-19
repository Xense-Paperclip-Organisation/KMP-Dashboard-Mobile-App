# WEA Dashboard Mobile App

Cross-platform wealth dashboard app. Single dashboard screen with donut chart, KPI tiles, and category grid.

## Stack

- Kotlin Multiplatform `shared/` — domain models, MVI store, use cases, DI (Koin)
- Android `androidApp/` — Jetpack Compose + Material 3
- iOS `iosApp/` — SwiftUI (native; SKIE bridge ready for shared store observation)

## Prerequisites

### Android

- macOS or Linux
- JDK 17+ (`JAVA_HOME` set)
- Android SDK 34 (`ANDROID_HOME` set, or `sdk.dir` in `gradle.properties`)

### iOS

- macOS only (Xcode 15+)

## Build

### Android APK

```bash
# Set JAVA_HOME and ANDROID_HOME (or add to gradle.properties)
export JAVA_HOME=/path/to/jdk17
export ANDROID_HOME=/path/to/android-sdk

./gradlew :androidApp:assembleDebug
# Output: androidApp/build/outputs/apk/debug/androidApp-debug.apk
```

Copy to canonical location:
```bash
mkdir -p build/output
cp androidApp/build/outputs/apk/debug/androidApp-debug.apk build/output/app.apk
```

Verify:
```bash
$ANDROID_HOME/build-tools/34.0.0/apksigner verify build/output/app.apk
```

### iOS (macOS only)

```bash
cd iosApp
xcodebuild -scheme iosApp -sdk iphonesimulator -configuration Debug \
  CONFIGURATION_BUILD_DIR=../build/output build
# Sign and export .ipa with your provisioning profile or run in Simulator directly
```

### Run shared tests

```bash
./gradlew :shared:jvmTest
```

## Design tokens

All visual constants (colours, spacing, typography) derive from `PLAN.md §1`. Android tokens are in `androidApp/src/main/kotlin/com/wea/dashboard/android/theme/`. iOS tokens are in `iosApp/iosApp/Theme/DashboardColors.swift`.

## Architecture

See `ARCHITECTURE.md` for module graph, Clean+MVI layer spec, threading model, DI graph, and navigation strategy.

## Decisions log

See `DECISIONS.md` for all architectural and dependency decisions, including the iOS unsigned-stub rationale (D-005) and Compose compiler version pin (D-013).
