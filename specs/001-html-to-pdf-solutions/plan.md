# Implementation Plan: HTML to PDF Conversion Solutions

**Branch**: `001-html-to-pdf-solutions` | **Date**: 2026-02-17 | **Spec**: [specs/001-html-to-pdf-solutions/spec.md](spec.md)
**Input**: Feature specification from `/specs/001-html-to-pdf-solutions/spec.md`

## Summary
Implement a multi-strategy HTML to PDF conversion system. The core architecture will use Dependency Inversion with a central Registry to manage different conversion implementations (WebView Printing, Native Canvas, and a 3rd party library).

## Technical Context

**Language/Version**: Kotlin 2.0.21 / JVM Target 11
**Primary Dependencies**: Android SDK (WebView, PdfDocument), Jetpack Compose (UI), iText 7 (Researching for 3rd party)
**Storage**: Local file system (HTML input / PDF export)
**Testing**: JUnit 4 (Unit), AndroidX Test (Integration)
**Target Platform**: Android (Min SDK 31)
**Project Type**: Mobile (Android)
**Performance Goals**: < 2s for 1-page conversion
**Constraints**: WebView operations must run on UI thread; Callers must invoke WebViewConverter from background thread to avoid ANR; WebView must be attached to Activity view hierarchy for off-screen rendering; Scoped storage for file exports.
**Scale/Scope**: Demo app with 3 swappable strategies.

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

- [x] **Dependency Inversion**: Does this solution implement `IHtmlPdfConvert`? (Yes, enforced via Registry)
- [x] **Pluggability**: Is the solution self-contained and swappable? (Yes, Registry allows runtime switching)
- [x] **Registry Integration**: Is the solution registered in the central Registry? (Yes, planned as central point)
- [x] **Testability**: Can this implementation be tested independently of the UI? (Yes, by mocking File I/O and interfaces)

## Project Structure

### Documentation (this feature)

```text
specs/001-html-to-pdf-solutions/
├── plan.md              
├── research.md          
├── data-model.md        
├── quickstart.md        
├── contracts/           
│   └── registry-service.md
└── tasks.md             
```

### Source Code (repository root)

```text
app/src/main/java/tokyo/isseikuzumaki/html2pdf/
├── IHtmlPdfConvert.kt     # Interface
├── Registry.kt            # Strategy Registry
├── converters/            # Implementations
│   ├── WebViewConverter.kt
│   ├── CanvasConverter.kt
│   └── LibConverter.kt
└── ui/
    └── ConversionScreen.kt # UI to trigger conversion
```

**Structure Decision**: Standard Android project structure with a dedicated `converters` package for implementations.

## Complexity Tracking

> **Fill ONLY if Constitution Check has violations that must be justified**

| Violation | Why Needed | Simpler Alternative Rejected Because |
|-----------|------------|-------------------------------------|
| None | N/A | N/A |