# Quickstart: HTML to PDF Converter

## Development Workflow

### 1. Adding a New Conversion Strategy
1. Create a new class that implements `IHtmlPdfConvert`.
2. Implement the `print` method using your desired technology.
3. Add a new value to the `ConversionStrategy` enum if necessary.
4. Register your implementation in the `ConversionRegistry` during application startup or in the `MainActivity`.

### 2. Testing
- **Unit Tests**: Test the logic of your implementation by providing mock HTML files.
- **Integration Tests**: Verify that the `ConversionRegistry` correctly delegates calls to your implementation.

## Example Usage

```kotlin
val registry = ConversionRegistry()
registry.register(ConversionStrategy.WEBVIEW, WebViewConverter(context))

val result = registry.convert(ConversionStrategy.WEBVIEW, htmlFile, outputPath)
result.onSuccess { pdf ->
    // Handle success
}.onFailure { error ->
    // Handle failure
}
```
