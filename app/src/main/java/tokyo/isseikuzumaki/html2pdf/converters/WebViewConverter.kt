package tokyo.isseikuzumaki.html2pdf.converters

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.graphics.Color
import android.os.Bundle
import android.os.CancellationSignal
import android.os.Handler
import android.os.Looper
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.view.View
import android.view.ViewGroup
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import tokyo.isseikuzumaki.html2pdf.IHtmlPdfConvert
import java.io.File
import java.io.FileNotFoundException
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference

class WebViewConverter(private val context: Context) : IHtmlPdfConvert {

    private fun getActivity(context: Context): Activity? {
        var ctx = context
        while (ctx is ContextWrapper) {
            if (ctx is Activity) return ctx
            ctx = ctx.baseContext
        }
        return null
    }

    override fun print(html: File, outputPath: String): Result<File> {
        if (!html.exists()) return Result.failure(FileNotFoundException("HTML file not found: ${html.absolutePath}"))

        val activity = getActivity(context)
            ?: return Result.failure(IllegalStateException("WebViewConverter requires an Activity context"))

        val outputFile = File(outputPath)
        outputFile.parentFile?.mkdirs()

        val latch = CountDownLatch(1)
        val errorRef = AtomicReference<Exception?>(null)
        val webViewRef = AtomicReference<WebView?>(null)

        val handler = Handler(Looper.getMainLooper())
        handler.post {
            try {
                WebView.enableSlowWholeDocumentDraw()

                val webView = WebView(context)
                webViewRef.set(webView)

                webView.settings.javaScriptEnabled = true
                webView.settings.loadWithOverviewMode = true
                webView.settings.useWideViewPort = true
                webView.settings.setSupportZoom(false)
                webView.settings.builtInZoomControls = false

                // Create an invisible container and add WebView to it
                val container = FrameLayout(context).apply {
                    // Position off-screen but still rendered
                    visibility = View.INVISIBLE
                }

                val rootView = activity.window.decorView.findViewById<ViewGroup>(android.R.id.content)
                rootView.addView(container, ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                ))

                // Add WebView to container with A4 dimensions
                container.addView(webView, FrameLayout.LayoutParams(595, 842))

                // Set background to ensure proper rendering
                webView.setBackgroundColor(Color.WHITE)

                webView.webViewClient = object : WebViewClient() {
                    override fun onPageFinished(view: WebView?, url: String?) {
                        // Give it time to settle rendering
                        webView.postDelayed({
                            generatePdfFromWebView(webView, outputFile, latch, errorRef) {
                                // Cleanup: remove WebView from hierarchy
                                handler.post {
                                    rootView.removeView(container)
                                    webView.destroy()
                                }
                            }
                        }, 1000)
                    }

                    override fun onReceivedError(
                        view: WebView?,
                        errorCode: Int,
                        description: String?,
                        failingUrl: String?
                    ) {
                        errorRef.set(Exception("WebView error: $description"))
                        handler.post {
                            rootView.removeView(container)
                            webView.destroy()
                        }
                        latch.countDown()
                    }
                }

                // Load HTML content
                val htmlContent = html.readText()
                webView.loadDataWithBaseURL(
                    "file://${html.parentFile?.absolutePath}/",
                    htmlContent,
                    "text/html",
                    "UTF-8",
                    null
                )
            } catch (e: Exception) {
                errorRef.set(e)
                latch.countDown()
            }
        }

        // Wait for PDF generation to complete (timeout after 30 seconds)
        val completed = latch.await(30, TimeUnit.SECONDS)

        return when {
            !completed -> Result.failure(Exception("PDF generation timed out"))
            errorRef.get() != null -> Result.failure(errorRef.get()!!)
            outputFile.exists() && outputFile.length() > 0 -> Result.success(outputFile)
            else -> Result.failure(Exception("PDF file was not created"))
        }
    }

    private fun generatePdfFromWebView(
        webView: WebView,
        output: File,
        latch: CountDownLatch,
        errorRef: AtomicReference<Exception?>,
        onComplete: () -> Unit
    ) {
        try {
            val printAdapter = webView.createPrintDocumentAdapter("HTMLtoPDF")
            val printAttributes = PrintAttributes.Builder()
                .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
                .setResolution(PrintAttributes.Resolution("pdf", "pdf", 300, 300))
                .setMinMargins(PrintAttributes.Margins.NO_MARGINS)
                .build()

            // Call onStart first as required by PrintDocumentAdapter lifecycle
            printAdapter.onStart()

            printAdapter.onLayout(
                null,
                printAttributes,
                CancellationSignal(),
                object : android.print.LayoutResultCallbackWrapper() {
                    override fun onLayoutFinished(info: android.print.PrintDocumentInfo?, changed: Boolean) {
                        try {
                            val pfd = ParcelFileDescriptor.open(
                                output,
                                ParcelFileDescriptor.MODE_READ_WRITE or ParcelFileDescriptor.MODE_CREATE or ParcelFileDescriptor.MODE_TRUNCATE
                            )
                            printAdapter.onWrite(
                                arrayOf(PageRange.ALL_PAGES),
                                pfd,
                                CancellationSignal(),
                                object : android.print.WriteResultCallbackWrapper() {
                                    override fun onWriteFinished(pages: Array<out PageRange>?) {
                                        try {
                                            pfd.close()
                                        } catch (_: Exception) {
                                            // Ignore close exception
                                        }
                                        printAdapter.onFinish()
                                        onComplete()
                                        latch.countDown()
                                    }

                                    override fun onWriteFailed(error: CharSequence?) {
                                        errorRef.set(Exception("PDF write failed: $error"))
                                        try {
                                            pfd.close()
                                        } catch (_: Exception) {
                                            // Ignore close exception
                                        }
                                        printAdapter.onFinish()
                                        onComplete()
                                        latch.countDown()
                                    }
                                }
                            )
                        } catch (e: Exception) {
                            errorRef.set(e)
                            printAdapter.onFinish()
                            onComplete()
                            latch.countDown()
                        }
                    }

                    override fun onLayoutFailed(error: CharSequence?) {
                        errorRef.set(Exception("PDF layout failed: $error"))
                        printAdapter.onFinish()
                        onComplete()
                        latch.countDown()
                    }
                },
                Bundle()
            )
        } catch (e: Exception) {
            errorRef.set(e)
            onComplete()
            latch.countDown()
        }
    }
}
