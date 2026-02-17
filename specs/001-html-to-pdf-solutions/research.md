# Research: HTML to PDF Conversion Strategies

## 1. WebView Printing
- **Decision**: Use `PrintAttributes` and `WebView.createPrintDocumentAdapter()` for the system-based conversion.
- **Rationale**: This is the standard Android approach that handles complex CSS and layout similarly to how a user would print a webpage.
- **Alternatives considered**:
    - `WebView.draw()` to `Canvas`: Rejected as it doesn't handle multi-page layout and scaling as well as the print adapter.

### 1.1 Off-Screen WebView Rendering (Critical Finding)
- **Problem**: WebView requires attachment to the Activity's view hierarchy for `PrintDocumentAdapter` to work correctly. A detached WebView fails to render content properly, causing PDF generation timeouts.
- **Solution**:
    1. Create an invisible `FrameLayout` container (`visibility = View.INVISIBLE`)
    2. Attach container to Activity's root view (`android.R.id.content`)
    3. Add WebView to the container with A4 dimensions (595x842 points)
    4. Call `WebView.enableSlowWholeDocumentDraw()` before creation
    5. Clean up by removing container and destroying WebView after PDF generation
- **Threading Requirements**:
    - WebView operations MUST run on the main thread
    - Calling code MUST invoke `print()` from a background thread (e.g., `Dispatchers.IO`)
    - Use `CountDownLatch` to synchronize between main thread (WebView) and calling thread
    - Use `Handler(Looper.getMainLooper())` to post WebView operations to main thread
- **PrintDocumentAdapter Lifecycle**:
    - Must call `onStart()` before `onLayout()`
    - Must call `onFinish()` after `onWrite()` completes
    - Pass actual `CancellationSignal()` objects, not null
    - Pass `Bundle()` for extras parameter in `onLayout()`

## 2. PdfDocument + Canvas
- **Decision**: Use `android.graphics.pdf.PdfDocument` with `Canvas` for programmatic drawing.
- **Rationale**: Provides fine-grained control over PDF generation without launching a print UI. Ideal for custom layouts or metadata insertion.
- **Alternatives considered**:
    - `PdfRenderer`: This is for reading PDFs, not generating them.

## 3. 3rd Party Library (iText 7 / pdfHTML)
- **Decision**: Integrate `iText 7` with `pdfHTML` add-on (or a similar lightweight alternative like OpenHTMLtoPDF if license constraints apply).
- **Rationale**: iText is a industry standard for high-fidelity HTML to PDF conversion. 
- **Alternatives considered**:
    - `Android-HTML-to-PDF`: Often just a wrapper around WebView.
    - `IronPDF`: Requires a license and might be too heavy for a simple demo.

## 4. Registry & Dependency Inversion
- **Decision**: Implement a manual `ConversionRegistry` that holds a map of `IHtmlPdfConvert` implementations.
- **Rationale**: Avoids the overhead of heavy DI frameworks like Dagger/Hilt for a small demo, while strictly adhering to the project constitution.
