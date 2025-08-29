package com.example.scanmark.scan

import android.annotation.SuppressLint
import android.util.Size
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.common.InputImage
import android.graphics.Bitmap
import android.graphics.ImageFormat
import android.graphics.Matrix
import android.util.Log
import androidx.camera.view.PreviewView
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import java.util.concurrent.Executors

@Composable
fun CameraScreen() {
    val ctx = LocalContext.current
    var lastQr by remember { mutableStateOf<String?>(null) }
    var status by remember { mutableStateOf("Point at OMR QR...") }
    val imageCapture = remember { ImageCapture.Builder().build() }
    val analyzerExecutor = remember { Executors.newSingleThreadExecutor() }

    Column(Modifier.fillMaxSize()) {
        Box(Modifier.weight(1f)) {
            CameraPreview(
                onImageAnalysis = { proxy ->
                    val mediaImage = proxy.image ?: return@CameraPreview
                    val image = InputImage.fromMediaImage(mediaImage, proxy.imageInfo.rotationDegrees)
                    val scanner = BarcodeScanning.getClient()
                    scanner.process(image).addOnSuccessListener { barcodes ->
                        val qr = barcodes.firstOrNull()?.rawValue
                        if (qr != null) {
                            lastQr = qr
                            status = "QR detected! Ready to capture."
                        }
                    }.addOnFailureListener {
                        // ignore
                    }.addOnCompleteListener { proxy.close() }
                },
                imageCapture = imageCapture
            )
            Text(
                text = status,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(8.dp)
            )
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            Button(onClick = {
                status = "Capturing..."
                imageCapture.takePicture(
                    ContextCompat.getMainExecutor(ctx),
                    object : ImageCapture.OnImageCapturedCallback() {
                        override fun onCaptureSuccess(image: androidx.camera.core.ImageProxy) {
                            val bmp = imageProxyToBitmap(image)
                            image.close()
                            if (bmp != null) {
                                val detection = OmrProcessor.process(bmp)
                                status = "Captured. Answers: ${detection.selections.size}, anomalies: ${detection.anomalies.joinToString()}"
                            } else status = "Failed to capture bitmap"
                        }
                        override fun onError(exception: ImageCaptureException) {
                            status = "Capture error: ${exception.message}"
                        }
                    }
                )
            }) { Text("Capture") }
            TextButton(onClick = { lastQr = null; status = "Point at OMR QR..." }) { Text("Reset QR") }
        }
    }
}

@SuppressLint("UnsafeOptInUsageError")
@Composable
private fun CameraPreview(onImageAnalysis: (androidx.camera.core.ImageProxy) -> Unit, imageCapture: ImageCapture) {
    val ctx = LocalContext.current
    AndroidView(factory = { context ->
        val cameraProvider = ProcessCameraProvider.getInstance(context).get()
        val previewView = PreviewView(context)
        val preview = Preview.Builder().build().also {
            it.setSurfaceProvider(previewView.surfaceProvider)
        }
        val analysis = ImageAnalysis.Builder()
            .setTargetResolution(Size(1280, 720))
            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
            .build()
        analysis.setAnalyzer(ContextCompat.getMainExecutor(context)) { proxy -> onImageAnalysis(proxy) }
        val selector = CameraSelector.DEFAULT_BACK_CAMERA
        try {
            cameraProvider.unbindAll()
            cameraProvider.bindToLifecycle(
                context as androidx.lifecycle.LifecycleOwner,
                selector, preview, analysis, imageCapture
            )
        } catch (e: Exception) {
            Log.e("CameraPreview", "Binding failed", e)
        }
        previewView
    }, modifier = Modifier.fillMaxSize())
}

private fun imageProxyToBitmap(image: androidx.camera.core.ImageProxy): Bitmap? {
    // Simplified: use the Y plane as grayscale bitmap
    if (image.format != ImageFormat.YUV_420_888) return null
    val yBuffer = image.planes[0].buffer
    val ySize = yBuffer.remaining()
    val yBytes = ByteArray(ySize)
    yBuffer.get(yBytes)
    val w = image.width
    val h = image.height
    val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    var i = 0
    for (y in 0 until h) {
        for (x in 0 until w) {
            val Y = yBytes[i].toInt() and 0xFF
            val v = if (Y < 140) 0 else 255
            bmp.setPixel(x, y, android.graphics.Color.rgb(v, v, v))
            i += 1
        }
    }
    // rotate to upright if needed
    val matrix = Matrix()
    matrix.postRotate(image.imageInfo.rotationDegrees.toFloat())
    return Bitmap.createBitmap(bmp, 0, 0, bmp.width, bmp.height, matrix, true)
}
