package com.example.scanmark.util

import android.graphics.*
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.MultiFormatWriter
import com.google.zxing.common.BitMatrix

fun generateQrBitmap(text: String, size: Int = 128): Bitmap {
    val hints = mapOf(EncodeHintType.MARGIN to 1)
    val matrix: BitMatrix = MultiFormatWriter().encode(text, BarcodeFormat.QR_CODE, size, size, hints)
    val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    for (x in 0 until size) {
        for (y in 0 until size) {
            bmp.setPixel(x, y, if (matrix[x, y]) Color.BLACK else Color.WHITE)
        }
    }
    return bmp
}

fun Bitmap.toGray(): Bitmap {
    val out = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val c = Canvas(out)
    val cm = ColorMatrix()
    cm.setSaturation(0f)
    val p = Paint()
    p.colorFilter = ColorMatrixColorFilter(cm)
    c.drawBitmap(this, 0f, 0f, p)
    return out
}

fun Bitmap.threshold(thresh: Int = 140): Bitmap {
    val out = copy(Bitmap.Config.ARGB_8888, true)
    val w = width; val h = height
    val pixels = IntArray(w*h)
    out.getPixels(pixels,0,w,0,0,w,h)
    for (i in pixels.indices) {
        val c = pixels[i]
        val r = (c shr 16) and 0xFF
        val g = (c shr 8) and 0xFF
        val b = c and 0xFF
        val y = (0.299*r + 0.587*g + 0.114*b).toInt()
        pixels[i] = if (y < thresh) Color.BLACK else Color.WHITE
    }
    out.setPixels(pixels,0,w,0,0,w,h)
    return out
}
