package tokyo.isseikuzumaki.html2pdf.converters

import com.itextpdf.html2pdf.HtmlConverter
import tokyo.isseikuzumaki.html2pdf.IHtmlPdfConvert
import java.io.File
import java.io.FileOutputStream

class LibConverter : IHtmlPdfConvert {

    override fun print(html: File, outputPath: String): Result<File> {
        return try {
            val outputFile = File(outputPath)
            HtmlConverter.convertToPdf(html, outputFile)
            Result.success(outputFile)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
