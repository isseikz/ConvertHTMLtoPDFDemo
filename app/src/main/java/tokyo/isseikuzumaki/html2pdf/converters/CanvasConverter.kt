package tokyo.isseikuzumaki.html2pdf.converters

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import tokyo.isseikuzumaki.html2pdf.IHtmlPdfConvert
import java.io.File
import java.io.FileOutputStream

class CanvasConverter : IHtmlPdfConvert {

    override fun print(html: File, outputPath: String): Result<File> {
        return try {
            val document = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4 size
            val page = document.startPage(pageInfo)
            
            val canvas = page.canvas
            val paint = Paint().apply {
                color = Color.BLACK
                textSize = 24f
            }
            
            canvas.drawText("Canvas PDF Export Demo", 50f, 50f, paint)
            canvas.drawText("Input HTML: ${html.name}", 50f, 100f, paint)
            canvas.drawText("Note: Manual canvas drawing requires a full HTML parser.", 50f, 150f, paint)
            
            document.finishPage(page)
            
            val outputFile = File(outputPath)
            document.writeTo(FileOutputStream(outputFile))
            document.close()
            
            Result.success(outputFile)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
