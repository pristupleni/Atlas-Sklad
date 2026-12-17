package com.atlassklad.app.util

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.print.PrintAttributes
import android.print.PrintManager
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream

object PdfUtil {

    fun createPdfDocument(title: String, content: String): PdfDocument {
        val pdfDocument = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4 dimensions
        val page = pdfDocument.startPage(pageInfo)
        val canvas = page.canvas

        val paintTitle = Paint().apply {
            color = Color.BLACK
            textSize = 22f
            isFakeBoldText = true
        }

        val paintSub = Paint().apply {
            color = Color.DKGRAY
            textSize = 14f
        }

        val paintText = Paint().apply {
            color = Color.BLACK
            textSize = 12f
        }

        // Header
        canvas.drawText("АтласСклад — $title", 40f, 60f, paintTitle)
        canvas.drawText("Сгенерировано в приложении АтласСклад", 40f, 90f, paintSub)
        canvas.drawLine(40f, 105f, 555f, 105f, paintSub)

        // Content body
        var y = 140f
        val lines = content.split("\n")
        lines.forEach { line ->
            if (y > 780f) return@forEach
            canvas.drawText(line, 40f, y, paintText)
            y += 22f
        }

        // Footer
        canvas.drawLine(40f, 800f, 555f, 800f, paintSub)
        canvas.drawText("АтласСклад © 2025 | Управление складом и торгами", 40f, 820f, paintSub)

        pdfDocument.finishPage(page)
        return pdfDocument
    }

    fun savePdfToFile(context: Context, fileName: String, pdfDocument: PdfDocument): File {
        val file = File(context.cacheDir, fileName)
        val fos = FileOutputStream(file)
        pdfDocument.writeTo(fos)
        fos.close()
        pdfDocument.close()
        return file
    }

    fun printOrSharePdf(context: Context, title: String, content: String) {
        try {
            val pdfDoc = createPdfDocument(title, content)
            val file = savePdfToFile(context, "${title.replace(" ", "_")}.pdf", pdfDoc)

            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, title)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(shareIntent, "Поделиться / Распечатать $title"))
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun printPdfDirectly(context: Context, title: String, content: String) {
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
        val printAdapter = object : android.print.PrintDocumentAdapter() {
            override fun onLayout(
                oldAttributes: PrintAttributes?,
                newAttributes: PrintAttributes?,
                cancellationSignal: android.os.CancellationSignal?,
                callback: LayoutResultCallback?,
                extras: android.os.Bundle?
            ) {
                if (cancellationSignal?.isCanceled == true) {
                    callback?.onLayoutCancelled()
                    return
                }
                val info = android.print.PrintDocumentInfo.Builder("$title.pdf")
                    .setContentType(android.print.PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                    .setPageCount(1)
                    .build()
                callback?.onLayoutFinished(info, true)
            }

            override fun onWrite(
                pages: Array<out android.print.PageRange>?,
                destination: android.os.ParcelFileDescriptor?,
                cancellationSignal: android.os.CancellationSignal?,
                callback: WriteResultCallback?
            ) {
                try {
                    val pdfDoc = createPdfDocument(title, content)
                    val fos = FileOutputStream(destination?.fileDescriptor)
                    pdfDoc.writeTo(fos)
                    pdfDoc.close()
                    fos.close()
                    callback?.onWriteFinished(arrayOf(android.print.PageRange.ALL_PAGES))
                } catch (e: Exception) {
                    callback?.onWriteFailed(e.message)
                }
            }
        }
        printManager.print(title, printAdapter, null)
    }
}
