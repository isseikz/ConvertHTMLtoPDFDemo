package tokyo.isseikuzumaki.html2pdf.ui

import androidx.compose.foundation.layout.*
import androidx.tv.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import tokyo.isseikuzumaki.html2pdf.ConversionRegistry
import tokyo.isseikuzumaki.html2pdf.ConversionStrategy
import tokyo.isseikuzumaki.html2pdf.FileUtil

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun ConversionScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var selectedStrategy by remember { mutableStateOf(ConversionStrategy.WEBVIEW) }
    var statusMessage by remember { mutableStateOf("Select a strategy and convert") }
    var isConverting by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(text = "HTML to PDF Converter", style = MaterialTheme.typography.headlineMedium)

        Text(text = "Selected: ${selectedStrategy.name}")

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ConversionStrategy.entries.forEach { strategy ->
                Button(
                    onClick = { selectedStrategy = strategy },
                    enabled = !isConverting
                ) {
                    Text(text = strategy.name)
                }
            }
        }

        Button(
            onClick = {
                isConverting = true
                statusMessage = "Converting using ${selectedStrategy.name}..."

                scope.launch {
                    val result = withContext(Dispatchers.IO) {
                        try {
                            val registry = ConversionRegistry.instance
                            val assetFile = FileUtil.copyAssetToFile(context, "chess.html")
                            val outputFile = FileUtil.getOutputPdfFile(context, "chess_${selectedStrategy.name}.pdf")
                            registry.convert(selectedStrategy, assetFile, outputFile.absolutePath)
                        } catch (e: Exception) {
                            Result.failure(e)
                        }
                    }

                    statusMessage = if (result.isSuccess) {
                        "Success: ${result.getOrNull()?.absolutePath}"
                    } else {
                        "Error: ${result.exceptionOrNull()?.message}"
                    }
                    isConverting = false
                }
            },
            enabled = !isConverting
        ) {
            Text(text = if (isConverting) "Converting..." else "Convert Chess HTML from Assets")
        }

        Text(text = statusMessage)
    }
}
