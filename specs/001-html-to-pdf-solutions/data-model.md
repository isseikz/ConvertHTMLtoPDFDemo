# Data Model: HTML to PDF Conversion

## Entities

### `IHtmlPdfConvert` (Interface)
- **Method**: `print(html: File, outputPath: String): Result<File>`
- **Purpose**: Defines the contract for all conversion strategies.

### `ConversionStrategy` (Enum/Type)
- **Values**: `WEBVIEW`, `NATIVE_CANVAS`, `THIRD_PARTY_LIB`
- **Purpose**: Identifies the different available strategies.

### `ConversionRegistry`
- **Fields**:
    - `strategies`: Map<ConversionStrategy, IHtmlPdfConvert>
- **Methods**:
    - `register(strategy: ConversionStrategy, implementation: IHtmlPdfConvert)`
    - `get(strategy: ConversionStrategy): IHtmlPdfConvert`
- **Purpose**: Centralized storage and retrieval of conversion implementations.

### `ConversionResult`
- **Fields**:
    - `isSuccess`: Boolean
    - `outputFile`: File?
    - `error`: Throwable?
- **Purpose**: Encapsulates the outcome of a conversion attempt.
