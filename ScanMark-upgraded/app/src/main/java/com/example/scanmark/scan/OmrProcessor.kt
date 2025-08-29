package com.example.scanmark.scan

import android.graphics.Bitmap
import android.graphics.Color
import kotlin.math.max

data class OmrDetection(
    val examId: String,
    val studentId: String?,
    val selections: Map<Int, Int?>, // Q -> option index (0-based), null if blank/ambiguous
    val confidences: Map<Int, Float>,
    val anomalies: List<String>
)

object OmrProcessor {
    // NOTE: This is a simple sampler for demo. For production, replace with OpenCV pipeline.
    fun process(bitmap: Bitmap, questions: Int = 20, options: Int = 4, cols: Int = 2): OmrDetection {
        val bw = threshold(bitmap, 140)
        val anomalies = mutableListOf<String>()
        val selections = mutableMapOf<Int, Int?>()
        val conf = mutableMapOf<Int, Float>()

        val colCount = cols.coerceIn(1,3)
        val perCol = (questions + colCount - 1) / colCount
        val margin = 40
        val gridWidth = bw.width - 2*margin
        val gridHeight = bw.height - 2*margin
        val colWidth = gridWidth / colCount
        val rowHeight = max(20, gridHeight / perCol)

        var qIdx = 1
        for (c in 0 until colCount) {
            for (r in 0 until perCol) {
                if (qIdx > questions) break
                val yCenter = margin + r*rowHeight + rowHeight/2
                var best = -1; var bestDark = 0f; var sumDark = 0f
                for (o in 0 until options) {
                    val xCenter = margin + c*colWidth + 90 + o*45
                    val d = sampleDarkness(bw, xCenter, yCenter, 10)
                    sumDark += d
                    if (d > bestDark) { bestDark = d; best = o }
                }
                val avg = sumDark / options
                val filled = bestDark > (avg * 1.6f) && bestDark > 0.15f
                selections[qIdx] = if (filled) best else null
                conf[qIdx] = if (filled) bestDark else 0f
                if (!filled) anomalies.add("Q$qIdx blank/ambiguous")
                qIdx++
            }
        }
        return OmrDetection(
            examId = "UNKNOWN",
            studentId = null,
            selections = selections,
            confidences = conf,
            anomalies = anomalies
        )
    }

    private fun threshold(src: Bitmap, t: Int): Bitmap {
        val out = Bitmap.createBitmap(src.width, src.height, Bitmap.Config.ARGB_8888)
        val w = src.width; val h = src.height
        for (y in 0 until h) for (x in 0 until w) {
            val c = src.getPixel(x,y)
            val r = (c shr 16) and 0xFF
            val g = (c shr 8) and 0xFF
            val b = c and 0xFF
            val Y = (0.299*r + 0.587*g + 0.114*b).toInt()
            val v = if (Y < t) 0 else 255
            out.setPixel(x,y, Color.rgb(v,v,v))
        }
        return out
    }

    private fun sampleDarkness(bw: Bitmap, cx: Int, cy: Int, rad: Int): Float {
        val x0 = (cx - rad).coerceAtLeast(0)
        val y0 = (cy - rad).coerceAtLeast(0)
        val x1 = (cx + rad).coerceAtMost(bw.width-1)
        val y1 = (cy + rad).coerceAtMost(bw.height-1)
        var dark = 0; var total = 0
        for (y in y0..y1) for (x in x0..x1) {
            total++
            val v = bw.getPixel(x,y) and 0xFF
            if (v < 128) dark++
        }
        return dark.toFloat() / total
    }
}
