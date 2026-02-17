package tokyo.isseikuzumaki.html2pdf

import java.io.File

class ConversionRegistry {
    companion object {
        val instance = ConversionRegistry()
    }
    
    private val strategies = mutableMapOf<ConversionStrategy, IHtmlPdfConvert>()

    fun register(strategy: ConversionStrategy, implementation: IHtmlPdfConvert) {
        strategies[strategy] = implementation
    }

    fun get(strategy: ConversionStrategy): IHtmlPdfConvert? {
        return strategies[strategy]
    }

    fun convert(strategy: ConversionStrategy, input: File, output: String): Result<File> {
        val implementation = get(strategy) ?: return Result.failure(
            IllegalArgumentException("No implementation registered for strategy: $strategy")
        )
        return implementation.print(input, output)
    }

    fun getAvailableStrategies(): List<ConversionStrategy> {
        return strategies.keys.toList()
    }
}
