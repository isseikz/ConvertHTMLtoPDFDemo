# Registry Service Contract

## Service: `ConversionRegistry`

The `ConversionRegistry` serves as the orchestration point for selecting and executing conversion strategies.

### Methods

#### `convert(strategy: ConversionStrategy, input: File, output: String): Result<File>`
- **Description**: Delegates the conversion to the implementation registered for the given strategy.
- **Parameters**:
    - `strategy`: The desired conversion method.
    - `input`: The source HTML file.
    - `output`: The target file path for the PDF.
- **Returns**: `Result<File>` containing the generated PDF file or an error.

#### `getAvailableStrategies(): List<ConversionStrategy>`
- **Description**: Returns all currently registered strategies.
- **Returns**: `List<ConversionStrategy>`
