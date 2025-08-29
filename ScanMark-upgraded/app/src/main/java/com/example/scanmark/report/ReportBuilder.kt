package com.example.scanmark.report

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import com.example.scanmark.data.ScanResult
import java.io.File
import java.io.FileOutputStream

object ReportBuilder {
    fun buildSummaryPdf(context: Context, examId: String, results: List<ScanResult>, outFile: File): File {
        val doc = PdfDocument()
        val page = doc.startPage(PdfDocument.PageInfo.Builder(595,842,1).create())
        val c: Canvas = page.canvas
        val title = Paint().apply { textSize = 18f; isFakeBoldText = true }
        val text = Paint().apply { textSize = 12f }
        c.drawText("Exam Summary: $examId", 40f, 40f, title)
        var y = 70f
        c.drawText("Total checked: ${results.size}", 40f, y, text); y += 16f
        val passCount = results.count { it.pass }
        c.drawText("Total pass: $passCount", 40f, y, text); y += 24f
        c.drawText("Top 10:", 40f, y, text); y += 16f
        results.sortedByDescending { it.correct }.take(10).forEach {
            c.drawText("${it.studentId}  ${it.correct}/${it.total}", 60f, y, text); y += 14f
        }
        doc.finishPage(page)
        outFile.parentFile?.mkdirs()
        FileOutputStream(outFile).use { doc.writeTo(it) }
        doc.close()
        return outFile
    }

    fun buildCsv(results: List<ScanResult>): String {
        val sb = StringBuilder()
        sb.append("studentId,correct,wrong,blank,total,pass\n")
        for (r in results) {
            sb.append("${r.studentId},${r.correct},${r.wrong},${r.blank},${r.total},${r.pass}\n")
        }
        return sb.toString()
    }
}
