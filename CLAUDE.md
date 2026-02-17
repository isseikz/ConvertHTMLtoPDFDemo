# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Build Commands

```bash
# Build debug APK
./gradlew assembleDebug

# Build release APK
./gradlew assembleRelease

# Run unit tests
./gradlew test

# Run a single test class
./gradlew test --tests "tokyo.isseikuzumaki.html2pdf.RegistryTest"

# Run instrumented tests (requires emulator/device)
./gradlew connectedAndroidTest

# Clean build
./gradlew clean
```

## Architecture

This is an Android app demonstrating HTML-to-PDF conversion using a **pluggable strategy pattern** with dependency inversion.

### Core Interface

All conversion implementations must implement `IHtmlPdfConvert`:

```kotlin
interface IHtmlPdfConvert {
    fun print(html: File, outputPath: String): Result<File>
}
```

### ConversionRegistry

The `ConversionRegistry` is the central service locator. Converters are registered by `ConversionStrategy` enum (WEBVIEW, NATIVE_CANVAS, THIRD_PARTY_LIB) and retrieved at runtime. The singleton instance is initialized in `MainActivity.onCreate()`.

### Converter Implementations

Located in `app/src/main/java/tokyo/isseikuzumaki/html2pdf/converters/`:

- **WebViewConverter**: Uses Android WebView + PrintDocumentAdapter (requires Context, runs on UI thread)
- **CanvasConverter**: Uses Android PdfDocument + Canvas (placeholder implementation)
- **LibConverter**: Uses iText html2pdf library

### Adding a New Converter

1. Implement `IHtmlPdfConvert` in a new class under `converters/`
2. Add enum value to `ConversionStrategy` if needed
3. Register in `MainActivity.onCreate()`: `registry.register(ConversionStrategy.NEW_STRATEGY, NewConverter())`
4. Add corresponding unit tests

## Tech Stack

- Kotlin 2.0.21, JVM target 11
- Android SDK 36 (minSdk 31)
- Jetpack Compose with TV Material3
- iText 6.3.1 (html2pdf)

## Constitution Principles

The project follows Dependency Inversion principles (see `.specify/memory/constitution.md`):
- All converters must implement `IHtmlPdfConvert`
- Solutions are registered via the Registry, not instantiated directly by consumers
- New implementations require conversion fidelity tests before acceptance
