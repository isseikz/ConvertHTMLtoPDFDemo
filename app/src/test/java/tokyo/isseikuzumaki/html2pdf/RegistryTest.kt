package tokyo.isseikuzumaki.html2pdf

import org.junit.Assert.*
import org.junit.Test
import java.io.File

class RegistryTest {

    private class MockConverter(private val success: Boolean) : IHtmlPdfConvert {
        override fun print(html: File, outputPath: String): Result<File> {
            return if (success) {
                Result.success(File(outputPath))
            } else {
                Result.failure(Exception("Conversion failed"))
            }
        }
    }

    @Test
    fun testRegisterAndGet() {
        val registry = ConversionRegistry()
        val converter = MockConverter(true)
        registry.register(ConversionStrategy.WEBVIEW, converter)
        
        assertEquals(converter, registry.get(ConversionStrategy.WEBVIEW))
    }

    @Test
    fun testConvertSuccess() {
        val registry = ConversionRegistry()
        val converter = MockConverter(true)
        registry.register(ConversionStrategy.WEBVIEW, converter)
        
        val result = registry.convert(ConversionStrategy.WEBVIEW, File("test.html"), "test.pdf")
        assertTrue(result.isSuccess)
        assertEquals("test.pdf", result.getOrNull()?.name)
    }

    @Test
    fun testConvertFailure() {
        val registry = ConversionRegistry()
        val converter = MockConverter(false)
        registry.register(ConversionStrategy.WEBVIEW, converter)
        
        val result = registry.convert(ConversionStrategy.WEBVIEW, File("test.html"), "test.pdf")
        assertTrue(result.isFailure)
    }

    @Test
    fun testUnregisteredStrategy() {
        val registry = ConversionRegistry()
        val result = registry.convert(ConversionStrategy.WEBVIEW, File("test.html"), "test.pdf")
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is IllegalArgumentException)
    }

    @Test
    fun testGetAvailableStrategies() {
        val registry = ConversionRegistry()
        registry.register(ConversionStrategy.WEBVIEW, MockConverter(true))
        registry.register(ConversionStrategy.NATIVE_CANVAS, MockConverter(true))
        
        val available = registry.getAvailableStrategies()
        assertEquals(2, available.size)
        assertTrue(available.contains(ConversionStrategy.WEBVIEW))
        assertTrue(available.contains(ConversionStrategy.NATIVE_CANVAS))
    }
}
