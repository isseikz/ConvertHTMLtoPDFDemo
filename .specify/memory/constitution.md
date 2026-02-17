<!--
Sync Impact Report
- Version change: N/A → 1.0.0
- List of modified principles: Initialized with 5 principles focused on Dependency Inversion and Pluggability.
- Added sections: Technical Constraints, Quality Gates.
- Removed sections: None.
- Templates requiring updates:
    - .specify/templates/plan-template.md: ✅ updated
    - .specify/templates/spec-template.md: ✅ updated
    - .specify/templates/tasks-template.md: ✅ updated
- Follow-up TODOs: None.
-->

# HTMLtoPDFconverter Constitution

## Core Principles

### I. Dependency Inversion
Every HTML to PDF conversion solution must implement the `IHtmlPdfConvert` interface. Solutions must be registered and injected into a Registry, ensuring that the core logic is decoupled from specific implementations (WebView, PdfDocument, or 3rd party libs).

### II. Pluggable Solutions
The system must support multiple conversion strategies (e.g., Print WebView to PDF, PdfDocument + Canvas, 3rd party libraries). Each solution should be self-contained and easily swappable without modifying the consumer code.

### III. Interface-Driven Development
All new conversion features must be defined by the `tokyo.isseikuzumaki.html2pdf.IHtmlPdfConvert` interface. Concrete implementations must adhere strictly to this contract to maintain consistency and testability.

### IV. Testable Implementations
Each conversion solution must be independently testable. Mocking or double-testing the `IHtmlPdfConvert` interface should be used to verify the registry and injection logic.

### V. Modular Registry
The Registry is the single point of truth for available conversion solutions. Adding a new solution should only require implementing the interface and registering it, minimizing changes to the application's bootstrapping logic.

## Technical Constraints

Android platform-specific constraints apply. WebView-based solutions must handle UI thread requirements. 3rd party libraries must be evaluated for license compatibility and size impact.

## Quality Gates

Every new implementation of `IHtmlPdfConvert` must pass a suite of conversion fidelity tests (e.g., comparing generated PDF metadata or layout) before being accepted into the registry.

## Governance

All architectural changes that deviate from Dependency Inversion must be justified. Updates to the `IHtmlPdfConvert` interface require a version bump and migration plan for all existing implementations.

**Version**: 1.0.0 | **Ratified**: 2026-02-17 | **Last Amended**: 2026-02-17