package com.example.scanmark.omr

import android.content.Context
import android.graphics.*
import android.graphics.pdf.PdfDocument
import com.example.scanmark.util.generateQrBitmap
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Serializable
data class OmrQrPayload(
    val examId: String,
    val subject: String? = null,
    val questions: Int,
    val options: Int,
    val labelSet: String,
    val maxColumns: Int,
    val version: Int = 1
)

object OmrPdfGenerator {
    fun generate(context: Context, prefs: OmrPreferences, outFile: File, examId: String = "EXAM-${System.currentTimeMillis()}"): File {
        val doc = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4 @ 72dpi
        val page = doc.startPage(pageInfo)
        val c: Canvas = page.canvas

        val title = Paint().apply { textSize = 18f; isFakeBoldText = true }
        val text = Paint().apply { textSize = 12f }
        var y = 40f

        // Header
        prefs.instituteName?.let { c.drawText(it, 40f, y, title); y += 20f }
        val line2 = listOfNotNull(prefs.examName, prefs.className, prefs.subjectName).joinToString(" • ")
        if (line2.isNotBlank()) { c.drawText(line2, 40f, y, text); y += 16f }
        val line3 = buildString {
            prefs.timeText?.let { append("Time: ").append(it) }
            val tm = prefs.totalMarksComputed()
            if (isNotEmpty()) append("   ")
            append("Total: ").append(tm.toInt())
            if (prefs.showDate) {
                append("   Date: ")
                append(SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()))
            }
        }
        c.drawText(line3, 40f, y, text)

        // QR at top-right
        val payload = OmrQrPayload(
            examId = examId,
            subject = prefs.subjectName,
            questions = prefs.questions,
            options = prefs.optionsPerQuestion,
            labelSet = prefs.labelSet.name,
            maxColumns = prefs.maxColumns,
        )
        val json = Json.encodeToString(payload)
        val qr = generateQrBitmap(json, size = 120)
        c.drawBitmap(qr, 595 - 40 - qr.width.toFloat(), 40f, null)
        y += 26f

        // Notes
        prefs.examNote?.let {
            drawMultiline(c, it, 40f, y, 515f, text)
            y += 50f
        } ?: run { y += 10f }

        // Bubble grid
        val cols = prefs.maxColumns.coerceIn(1,3)
        val perCol = (prefs.questions + cols - 1) / cols
        var q = 1
        val labelList = prefs.labelSet.labels(prefs.optionsPerQuestion)
        repeat(cols) { col ->
            val colWidth = 515f / cols
            val xBase = 40f + col * colWidth
            var yRow = y
            repeat(perCol) {
                if (q <= prefs.questions) {
                    c.drawText("Q$q:", xBase, yRow, text)
                    var x = xBase + 35f
                    labelList.forEach { lab ->
                        c.drawText("($lab) ○", x, yRow, text)
                        x += 45f
                    }
                    yRow += 14f
                    q++
                }
            }
        }

        // Footer
        val yFooter = 800f
        c.drawText("Invigilator: " + (prefs.invigilatorName ?: "____________"), 40f, yFooter, text)
        if (prefs.showObtainedMarksBox) {
            c.drawText("Obtained Marks: ________", 300f, yFooter, text)
        }
        prefs.footerNote?.let { c.drawText(it, 40f, yFooter - 16f, text) }

        doc.finishPage(page)
        outFile.parentFile?.mkdirs()
        FileOutputStream(outFile).use { doc.writeTo(it) }
        doc.close()
        return outFile
    }

    private fun drawMultiline(c: Canvas, text: String, x: Float, y: Float, width: Float, paint: Paint) {
        var yy = y
        val words = text.split(" ")
        val line = StringBuilder()
        for (w in words) {
            val test = (line.toString() + w + " ").trim()
            if (paint.measureText(test) > width) {
                c.drawText(line.toString(), x, yy, paint)
                line.clear()
                line.append(w).append(" ")
                yy += 14f
            } else {
                line.append(w).append(" ")
            }
        }
        if (line.isNotEmpty()) c.drawText(line.toString(), x, yy, paint)
    }
}
