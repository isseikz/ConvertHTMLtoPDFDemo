package tokyo.isseikuzumaki.html2pdf

import java.io.File

data class ConversionResult(
    val isSuccess: Boolean,
    val outputFile: File? = null,
    val error: Throwable? = null
) {
    companion object {
        fun success(file: File) = ConversionResult(true, outputFile = file)
        fun failure(error: Throwable) = ConversionResult(false, error = error)
    }
}
