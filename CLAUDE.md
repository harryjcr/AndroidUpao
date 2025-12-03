# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

RegistroCriminal is an Android application for managing crime records. It's built with Kotlin and follows modern Android development practices using Jetpack components.

## Build Commands

```bash
# Build the project
./gradlew build

# Build debug APK
./gradlew assembleDebug

# Build release APK
./gradlew assembleRelease

# Run unit tests
./gradlew test

# Run instrumented tests (requires connected device/emulator)
./gradlew connectedAndroidTest

# Run specific test class
./gradlew test --tests com.cas_harry.registrocriminal.ExampleUnitTest

# Clean build artifacts
./gradlew clean
```

## Architecture

### Layer Structure

The application follows a clean architecture pattern with three main layers:

1. **data** - Data layer containing:
   - `data/modelo/` - Data models (Room entities)
   - `data/dao/` - Data Access Objects (Room DAOs)
   - `data/database/` - Room database configuration
   - `data/repositorio/` - Repository pattern implementation (singleton pattern with manual initialization)

2. **ui** - UI layer containing:
   - ViewModels for state management
   - `ui/adapter/` - RecyclerView adapters and ViewHolders

3. **control** - Presentation/Control layer containing:
   - Activities and Fragments
   - UI controllers

### Key Architectural Patterns

**Repository Singleton Pattern**: The `CrimenRepository` uses a singleton pattern with manual initialization. It MUST be initialized in the Application class (`RegistroCriminalApplication.onCreate()`) before any other components access it via `CrimenRepository.get()`.

**Room Database**:
- Database schemas are exported to `app/schemas/` directory (configured via KSP)
- Uses TypeConverters for Date and UUID types
- Database name: "crimen-database"

**ViewModel State Management**: ViewModels expose StateFlow for reactive UI updates, collecting from Room's Flow-based DAOs.

**View Binding**: Enabled project-wide. All fragments follow the nullable binding pattern with cleanup in `onDestroyView()`.

## Technology Stack

- **Language**: Kotlin 2.0.21
- **Build**: Gradle with Version Catalog (libs.versions.toml)
- **Min SDK**: 24, Target SDK: 35, Compile SDK: 35
- **Key Libraries**:
  - Room 2.6.1 (with KSP for annotation processing)
  - Kotlin Coroutines 1.9.0 (for async operations)
  - AndroidX Lifecycle 2.9.3 (ViewModel, StateFlow)
  - AndroidX Fragment/Activity KTX extensions
  - Material Design Components

## Package Structure

```
com.cas_harry.registrocriminal/
├── control/           # Activities and Fragments
├── data/
│   ├── dao/          # Room DAOs
│   ├── database/     # Room database classes
│   ├── modelo/       # Data models and type converters
│   └── repositorio/  # Repository layer
├── ui/
│   └── adapter/      # RecyclerView adapters
└── RegistroCriminalApplication.kt
```

Note: The AndroidManifest references `.presentacion.RegistroCriminalApplication` but the actual class is in the root package. This inconsistency should be verified.

## Important Development Notes

- **Application Initialization**: Repository must be initialized in Application.onCreate() before use
- **Room Schema Export**: Schema files are generated in `app/schemas/` - commit these for migration tracking
- **JVM Target**: Java 11 is required for both source and target compatibility
- **KSP**: Used instead of kapt for Room annotation processing (faster build times)
