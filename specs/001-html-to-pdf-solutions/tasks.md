# Tasks: HTML to PDF Conversion Solutions

**Input**: Design documents from `/specs/001-html-to-pdf-solutions/`
**Prerequisites**: plan.md (required), spec.md (required for user stories), research.md, data-model.md, contracts/

**Tests**: Included as per "Independent Test" criteria in spec.md.

**Organization**: Tasks are grouped by user story to enable independent implementation and testing of each story.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies)
- **[Story]**: Which user story this task belongs to (e.g., US1, US2, US3)
- Include exact file paths in descriptions

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: Project initialization and basic structure

- [x] T001 Configure iText 7 and pdfHTML dependencies in `gradle/libs.versions.toml`
- [x] T002 Add iText 7 dependencies to `app/build.gradle.kts`
- [x] T003 Create directory for converters at `app/src/main/java/tokyo/isseikuzumaki/html2pdf/converters/`

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Core infrastructure that MUST be complete before ANY user story can be implemented

**⚠️ CRITICAL**: No user story work can begin until this phase is complete

- [x] T004 Create `ConversionStrategy` enum in `app/src/main/java/tokyo/isseikuzumaki/html2pdf/ConversionStrategy.kt`
- [x] T005 Implement `ConversionRegistry` in `app/src/main/java/tokyo/isseikuzumaki/html2pdf/Registry.kt`
- [x] T006 [P] Create unit test for `ConversionRegistry` in `app/src/test/java/tokyo/isseikuzumaki/html2pdf/RegistryTest.kt`
- [x] T007 Implement base error handling for conversion results in `app/src/main/java/tokyo/isseikuzumaki/html2pdf/ConversionResult.kt`
- [x] T008 [P] Add file utility for handling HTML input and PDF output paths in `app/src/main/java/tokyo/isseikuzumaki/html2pdf/FileUtil.kt`

**Checkpoint**: Foundation ready - user story implementation can now begin in parallel

---

## Phase 3: User Story 1 - WebView PDF Generation (Priority: P1) 🎯 MVP

**Goal**: Convert HTML to PDF using Android System Print WebView mechanism.

**Independent Test**: Select WebView solution in UI, convert a sample HTML, and verify PDF output.

### Tests for User Story 1

- [x] T009 [P] [US1] Create unit test for `WebViewConverter` in `app/src/test/java/tokyo/isseikuzumaki/html2pdf/converters/WebViewConverterTest.kt`

### Implementation for User Story 1

- [x] T010 [US1] Implement `WebViewConverter` using `PrintDocumentAdapter` in `app/src/main/java/tokyo/isseikuzumaki/html2pdf/converters/WebViewConverter.kt`
- [x] T011 [US1] Register `WebViewConverter` in `Registry.kt`
- [x] T012 [US1] Implement basic UI for file selection and WebView conversion in `app/src/main/java/tokyo/isseikuzumaki/html2pdf/ui/ConversionScreen.kt`

**Checkpoint**: User Story 1 (Baseline MVP) functional and testable.

---

## Phase 4: User Story 2 - PdfDocument & Canvas Generation (Priority: P2)

**Goal**: Convert HTML to PDF using native PdfDocument and Canvas drawing.

**Independent Test**: Select PdfDocument solution in UI and verify PDF content.

### Tests for User Story 2

- [x] T013 [P] [US2] Create unit test for `CanvasConverter` in `app/src/test/java/tokyo/isseikuzumaki/html2pdf/converters/CanvasConverterTest.kt`

### Implementation for User Story 2

- [x] T014 [US2] Implement `CanvasConverter` using `android.graphics.pdf.PdfDocument` in `app/src/main/java/tokyo/isseikuzumaki/html2pdf/converters/CanvasConverter.kt`
- [x] T015 [US2] Register `CanvasConverter` in `Registry.kt`
- [x] T016 [US2] Add Canvas option to strategy selector in `app/src/main/java/tokyo/isseikuzumaki/html2pdf/ui/ConversionScreen.kt`

**Checkpoint**: User Story 2 functional and testable independently.

---

## Phase 5: User Story 3 - 3rd Party Library Conversion (Priority: P3)

**Goal**: Use iText 7 for high-fidelity HTML to PDF conversion.

**Independent Test**: Select iText solution in UI and verify high-fidelity PDF output.

### Tests for User Story 3

- [x] T017 [P] [US3] Create unit test for `LibConverter` in `app/src/test/java/tokyo/isseikuzumaki/html2pdf/converters/LibConverterTest.kt`

### Implementation for User Story 3

- [x] T018 [US3] Implement `LibConverter` using iText 7/pdfHTML in `app/src/main/java/tokyo/isseikuzumaki/html2pdf/converters/LibConverter.kt`
- [x] T019 [US3] Register `LibConverter` in `Registry.kt`
- [x] T020 [US3] Add iText option to strategy selector in `app/src/main/java/tokyo/isseikuzumaki/html2pdf/ui/ConversionScreen.kt`

**Checkpoint**: User Story 3 functional and testable independently.

---

## Phase 6: Polish & Cross-Cutting Concerns

**Purpose**: Improvements that affect multiple user stories

- [x] T021 [P] Implement permission handling for file system access in `MainActivity.kt`
- [x] T022 [P] Add loading indicator during conversion process in `ConversionScreen.kt`
- [x] T023 [P] Implement conversion duration logging for performance comparison (SC-001)
- [x] T024 Add validation for HTML input file existence and read permissions
- [x] T025 Update `MainActivity.kt` to host `ConversionScreen` as primary entry point

---

## Phase 7: Bug Fixes - WebView PDF Generation

**Purpose**: Critical fixes for WebView-based PDF generation

### Issue: ANR on PDF Export
- [x] T026 [US1] Refactor `ConversionScreen.kt` to run conversion on `Dispatchers.IO` using coroutines
- [x] T027 [US1] Add `isConverting` state to disable UI during conversion

### Issue: PDF Generation Timeout
- [x] T028 [US1] Implement proper WebView attachment to Activity view hierarchy in `WebViewConverter.kt`
- [x] T029 [US1] Add `WebView.enableSlowWholeDocumentDraw()` for off-screen rendering
- [x] T030 [US1] Implement `CountDownLatch` synchronization for async PDF generation
- [x] T031 [US1] Add proper `PrintDocumentAdapter` lifecycle management (`onStart()`, `onFinish()`)
- [x] T032 [US1] Implement cleanup callback to remove WebView from hierarchy and destroy after use

**Checkpoint**: WebView PDF generation works correctly without ANR or timeout.

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: No dependencies.
- **Foundational (Phase 2)**: Depends on Phase 1 completion.
- **User Stories (Phase 3-5)**: All depend on Phase 2 completion.
- **Polish (Phase 6)**: Depends on at least one user story being complete.
- **Bug Fixes (Phase 7)**: Depends on Phase 3 (WebView implementation) completion.

### Story Completion Order
1. US1 (P1) -> Baseline MVP
2. US2 (P2)
3. US3 (P3)

### Parallel Opportunities

- T006, T008 (Foundational) can run in parallel with T005, T007.
- T009, T013, T017 (Tests) can run in parallel if infra is ready.
- Once Phase 2 is done, US1, US2, and US3 implementation can theoretically start in parallel if staffing allows.
- T021, T022, T023 (Polish) can run in parallel.

---

## Implementation Strategy

### MVP First (User Story 1 Only)

1. Complete Phase 1 & 2.
2. Complete Phase 3 (US1).
3. Validate with T009 and manual test.

### Incremental Delivery

1. Add US2 (Phase 4).
2. Add US3 (Phase 5).
3. Finalize with Polish (Phase 6).
