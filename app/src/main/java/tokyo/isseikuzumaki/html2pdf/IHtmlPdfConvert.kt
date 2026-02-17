package tokyo.isseikuzumaki.html2pdf

interface IHtmlPdfConvert {
    fun print(html: String, outputPath: String): Result<Unit>
}
