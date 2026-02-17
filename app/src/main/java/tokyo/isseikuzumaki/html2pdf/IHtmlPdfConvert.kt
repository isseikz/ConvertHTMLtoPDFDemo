package tokyo.isseikuzumaki.html2pdf

import java.io.File

interface IHtmlPdfConvert {
    fun print(html: File, outputPath: String): Result<File>
}
