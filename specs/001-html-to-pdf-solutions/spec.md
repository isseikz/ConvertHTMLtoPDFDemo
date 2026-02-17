# Feature Specification: HTML to PDF Conversion Solutions

**Feature Branch**: `001-html-to-pdf-solutions`  
**Created**: 2026-02-17  
**Status**: Draft  
**Input**: User description: "A demo app to convert HTML to PDF file with several solutions: 1. Print WebView to PDF, 2. PdfDocument + Canvas, 3. 3rd party lib. Each solution can be injected separately to Registry with Dependency inversion principle."

## User Scenarios & Testing *(mandatory)*

### User Story 1 - WebView PDF Generation (Priority: P1)

As a user, I want to convert an HTML file to PDF using the Android System Print WebView mechanism so that I can see how standard system printing handles the conversion.

**Why this priority**: This is a standard Android approach and serves as the baseline implementation.

**Independent Test**: Can be fully tested by selecting the WebView solution in the UI and converting a sample HTML file.

**Acceptance Scenarios**:

1. **Given** a valid HTML file, **When** the WebView conversion solution is selected and triggered, **Then** a PDF file is generated at the specified output path.
2. **Given** an invalid HTML path, **When** conversion is triggered, **Then** the system returns an error result.

---

### User Story 2 - PdfDocument & Canvas Generation (Priority: P2)

As a user, I want to convert HTML to PDF using native PdfDocument and Canvas drawing so that I can have more control over the PDF layout without relying on the system print dialog.

**Why this priority**: Provides a more programmatic and customizable alternative to system printing.

**Independent Test**: Can be fully tested by selecting the PdfDocument solution and verifying the generated PDF content.

**Acceptance Scenarios**:

1. **Given** a valid HTML file, **When** the PdfDocument conversion solution is selected, **Then** a PDF file is created using native drawing APIs.

---

### User Story 3 - 3rd Party Library Conversion (Priority: P3)

As a user, I want to use a 3rd party library for HTML to PDF conversion so that I can compare its performance and output quality against native solutions.

**Why this priority**: Demonstrates the extensibility of the architecture and allows for high-fidelity conversion if native tools are insufficient.

**Independent Test**: Can be fully tested by injecting a 3rd party library implementation into the registry.

**Acceptance Scenarios**:

1. **Given** the 3rd party library is registered, **When** it is selected for conversion, **Then** it successfully processes the HTML to PDF.

### Edge Cases

- **Large HTML Files**: How does the system handle multi-megabyte HTML files?
- **Missing Permissions**: What happens if the app lacks write access to the output directory?
- **Network Resources in HTML**: How are external CSS/Images handled in the WebView vs. Native Canvas?
- **Off-Screen WebView Rendering**: WebView must be attached to the Activity's view hierarchy for PrintDocumentAdapter to work. Detached WebViews fail to render.
- **Threading Constraints**: WebView operations require the main thread, but blocking the main thread causes ANR. Callers must invoke conversion from a background thread.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: Solution MUST implement `tokyo.isseikuzumaki.html2pdf.IHtmlPdfConvert` interface.
- **FR-002**: Solution MUST be compatible with the project's dependency injection Registry.
- **FR-003**: The system MUST allow the user to select an existing HTML file as input.
- **FR-004**: The system MUST export the converted result as a PDF file to a user-specified location.
- **FR-005**: The system MUST allow switching between at least three conversion strategies at runtime.
- **FR-006**: The system MUST provide a clear success or failure result for each conversion attempt.

### Key Entities

- **ConversionRegistry**: A central registry that holds all available `IHtmlPdfConvert` implementations.
- **HtmlSource**: Represents the input HTML (file path or raw string).
- **PdfOutput**: Represents the resulting PDF file.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: Conversion of a standard 1-page HTML document completes in under 2 seconds across all solutions.
- **SC-002**: 100% of valid HTML files result in a readable PDF file.
- **SC-003**: Switching between different conversion strategies takes less than 100ms UI response time.
- **SC-004**: The application binary size increase from adding a 3rd party library is clearly documented.