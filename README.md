# Cerulian - Your AI Personal Stylist

A Kotlin Multiplatform wardrobe app that acts as your AI personal stylist, helping you digitize your clothing, understand what you own, and create outfits that fit your body, occasion, and mood.

## Features

- 🎨 **Private & Offline**: All data stays on your device, no cloud dependency
- 📸 **Smart Photo Management**: Multi-tier storage strategy for optimal performance
- 👔 **Body Profile**: Track measurements, sizes, and body photos for perfect fit recommendations
- 🔒 **Privacy First**: Optional face blurring, complete data deletion control
- 🌐 **Cross-Platform**: Android, iOS, and Web support

## Architecture

### Clean Architecture with SOLID Principles

```
Presentation Layer (composeApp)
    ├─ ViewModels: State management
    ├─ UI: Compose Multiplatform screens
    └─ Navigation: Type-safe navigation

Domain Layer (shared/domain)
    ├─ Models: Business entities
    ├─ Use Cases: Business logic
    └─ Repository Interfaces: Abstractions

Data Layer (shared/data)
    ├─ Repositories: Data access implementations
    ├─ Database: SQLDelight
    ├─ Preferences: DataStore
    └─ Storage: Platform-specific image handling
```

### Tech Stack

- **Language**: Kotlin 2.2.20
- **UI**: Compose Multiplatform 1.9.1
- **Navigation**: Navigation Compose 2.9.0-alpha08
- **Database**: SQLDelight 2.0.2
- **Preferences**: DataStore 1.1.1
- **DI**: Koin 4.1.0
- **Image Loading**: Coil 3.1.0
- **Coroutines**: Kotlinx Coroutines 1.10.1
- **Testing**: Kotlin Test, Turbine 1.2.0

## Project Structure

```
cerulian/
├── shared/                    # Shared business logic
│   ├── domain/               # Domain models, use cases, interfaces
│   │   ├── model/           # Business entities
│   │   ├── repository/      # Repository interfaces
│   │   └── usecase/         # Business logic
│   ├── data/                # Implementations
│   │   ├── database/        # SQLDelight drivers
│   │   ├── mapper/          # Domain ↔ Data mapping
│   │   ├── preferences/     # DataStore
│   │   ├── repository/      # Repository implementations
│   │   └── storage/         # Image storage (expect/actual)
│   └── di/                  # Dependency injection modules
│
├── composeApp/              # UI layer
│   ├── presentation/        # ViewModels & UI state
│   ├── ui/                  # Compose screens & navigation
│   └── di/                  # Presentation DI
│
└── iosApp/                  # iOS native wrapper
```

## Image Storage Strategy

### Multi-Tier Approach

- **Body Photos**: High quality JPEG (95%), ~2-5MB
- **Wardrobe Items**:
  - Thumbnail (200x200): ~10-20KB - Grid views
  - Medium (800x800): ~100-150KB - Detail views
  - Large (1200x1200): ~200-300KB - Full screen/AI
  - Original: ~800KB-2MB - Re-processing

**Storage Estimate**: ~50-150MB for 100 items

## Getting Started

### Prerequisites

- JDK 17 or higher
- Android Studio (for Android development)
- Xcode (for iOS development, macOS only)

### Build & Run

```bash
# Android
./gradlew :composeApp:assembleDebug

# iOS (macOS only)
# Open iosApp in Xcode and run

# Web (WebAssembly - faster, modern browsers)
./gradlew :composeApp:wasmJsBrowserDevelopmentRun

# Web (JavaScript - slower, older browsers)
./gradlew :composeApp:jsBrowserDevelopmentRun

# Run tests
./gradlew test
```

## Onboarding Flow

1. **Welcome** - Introduction to the app
2. **Body Setup** - Measurements, photo, and sizes
3. **Privacy Notice** - Data privacy explanation
4. **Complete** - Ready to use

## Testing

### Unit Tests

```bash
# Run all tests
./gradlew test

# Run specific module tests
./gradlew :shared:test
```

Example test:
```kotlin
@Test
fun `updating valid measurements succeeds`() = runTest {
    val measurements = BodyMeasurements(heightCm = 170)
    val result = useCase(measurements)
    assertTrue(result.isSuccess)
}
```

## Development Principles

### SOLID Principles

- ✅ **Single Responsibility**: Each class has one reason to change
- ✅ **Open/Closed**: Extensible without modification
- ✅ **Liskov Substitution**: Interfaces can be swapped
- ✅ **Interface Segregation**: Clients depend only on what they use
- ✅ **Dependency Inversion**: Depend on abstractions, not concretions

### Key Patterns

- **Repository Pattern**: Abstraction over data sources
- **Use Case Pattern**: Encapsulated business logic
- **MVVM**: Clear separation of concerns
- **Expect/Actual**: Platform-specific implementations

## Privacy & Security

- 🔒 All data stored in app-private storage
- 🙈 Optional face blurring for body photos
- 🗑️ Complete data deletion available
- 📱 No network requests (offline-first)
- 🔐 No analytics or tracking

## Documentation

- [IMPLEMENTATION_SUMMARY.md](./IMPLEMENTATION_SUMMARY.md) - Detailed architecture documentation

## Roadmap

- [ ] Complete UI implementation with Compose
- [ ] Image picker integration
- [ ] Face blurring with ML Kit
- [ ] Wardrobe management screens
- [ ] Outfit creation engine
- [ ] AI-powered styling suggestions
- [ ] Export/backup functionality
- [ ] Dark theme support

## Contributing

This is a personal project for demonstration purposes. Feel free to fork and adapt for your own use.

## License

Copyright © 2025. All rights reserved.

---

**Note**: This is the foundational architecture implementing clean code principles, KMP best practices, and comprehensive testing support. The UI screens and image processing features are ready for completion based on this solid foundation.
