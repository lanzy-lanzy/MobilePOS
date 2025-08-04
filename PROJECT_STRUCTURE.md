# Jetzl POS System - Project Structure

## Architecture Overview

This project follows Clean Architecture principles with MVVM pattern:

```
app/src/main/java/com/ml/mobilepos/
├── data/                    # Data layer
│   ├── database/           # Room entities, DAOs, database config
│   └── repository/         # Repository implementations
├── domain/                 # Domain layer
│   ├── model/             # Domain models and data classes
│   ├── repository/        # Repository interfaces
│   └── usecase/           # Business logic use cases
├── presentation/          # Presentation layer
│   ├── screen/           # Compose screens and UI components
│   └── viewmodel/        # ViewModels for state management
├── di/                   # Dependency injection modules
└── util/                 # Utility classes and helpers
```

## Dependencies Added

### Core Dependencies
- **Room Database**: Local offline storage
- **Hilt**: Dependency injection
- **CameraX**: Camera integration for QR scanning
- **ZXing**: QR code generation and decoding
- **Navigation Compose**: Screen navigation
- **ViewModel Compose**: State management

### Build Configuration
- **KSP**: Kotlin Symbol Processing for annotation processing
- **Hilt Android Plugin**: Hilt code generation

## Key Features Setup

1. **Offline-First Architecture**: All data stored locally using Room Database
2. **Dependency Injection**: Hilt configured for clean dependency management
3. **Camera Integration**: CameraX ready for QR code scanning
4. **Modern UI**: Jetpack Compose with Material 3 design
5. **Clean Architecture**: Separation of concerns with data/domain/presentation layers

## Next Steps

The foundation is now ready for implementing:
- Database entities and DAOs
- Repository pattern implementation
- Use cases for business logic
- ViewModels and UI screens
- QR code functionality
- Camera integration