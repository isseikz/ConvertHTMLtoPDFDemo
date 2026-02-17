package tokyo.isseikuzumaki.html2pdf

import android.content.Context
import android.os.Environment
import java.io.File

object FileUtil {
    fun getOutputPdfFile(context: Context, fileName: String): File {
        val directory = context.cacheDir
        return File(directory, fileName)
    }

    fun isValidHtmlFile(file: File): Boolean {
        return file.exists() && file.extension.lowercase() == "html"
    }

    fun canWriteToFile(file: File): Boolean {
        return try {
            if (!file.exists()) {
                file.createNewFile()
                file.delete()
            }
            true
        } catch (e: Exception) {
            false
        }
    }

    fun copyAssetToFile(context: Context, assetName: String): File {
        val file = File(context.cacheDir, assetName)
        context.assets.open(assetName).use { input ->
            file.outputStream().use { output ->
                input.copyTo(output)
            }
        }
        return file
    }
}
