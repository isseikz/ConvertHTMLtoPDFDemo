package tokyo.isseikuzumaki.html2pdf

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.tv.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.tooling.preview.Preview
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.Surface
import tokyo.isseikuzumaki.html2pdf.converters.CanvasConverter
import tokyo.isseikuzumaki.html2pdf.converters.LibConverter
import tokyo.isseikuzumaki.html2pdf.converters.WebViewConverter
import tokyo.isseikuzumaki.html2pdf.ui.ConversionScreen
import tokyo.isseikuzumaki.html2pdf.ui.theme.HTMLToPDFConverterTheme

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalTvMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Initialize Registry
        val registry = ConversionRegistry.instance
        registry.register(ConversionStrategy.WEBVIEW, WebViewConverter(this))
        registry.register(ConversionStrategy.NATIVE_CANVAS, CanvasConverter())
        registry.register(ConversionStrategy.THIRD_PARTY_LIB, LibConverter())

        setContent {
            HTMLToPDFConverterTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    shape = RectangleShape
                ) {
                    ConversionScreen()
                }
            }
        }
    }
}