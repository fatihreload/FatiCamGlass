package com.hinnka.mycamera.ui.camera

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.sp
import com.hinnka.mycamera.data.ContentRepository
import com.hinnka.mycamera.ml.DepthModelManager
import com.hinnka.mycamera.utils.PLog
import com.hinnka.mycamera.viewmodel.CameraViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume
import kotlin.math.abs

/**
 * Menampilkan hasil mode potret di layar pratinjau utama. Saat kamera bergerak, pratinjau
 * langsung yang terlihat; saat diam, efek blur (pemroses yang sama dengan foto akhir) muncul.
 */
@Composable
fun PortraitBokehPreview(viewModel: CameraViewModel, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val state by viewModel.state.collectAsState()
    val latest by rememberUpdatedState(state)
    var result by remember { mutableStateOf<Bitmap?>(null) }
    var message by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(viewModel) {
        if (!DepthModelManager.isInstalled(context)) {
            message = "Unduh dulu model kedalaman"
            return@LaunchedEffect
        }
        val processor = ContentRepository.getInstance(context).depthBokehProcessor
        var previous: IntArray? = null
        var rendered: IntArray? = null
        var renderedSettings: Any? = null
        while (true) {
            delay(200)
            val view = viewModel.glSurfaceView ?: continue
            // Jangan berebut prosesor saat foto sedang diambil.
            if (latest.isCapturing) continue
            val frame = withTimeoutOrNull(2_000) {
                suspendCancellableCoroutine<Bitmap> { continuation ->
                    view.capturePreviewFrame(720) { bitmap ->
                        if (continuation.isActive) continuation.resume(bitmap)
                    }
                }
            } ?: continue

            val signature = motionSignature(frame)
            val still = previous?.let { !hasMoved(it, signature) } ?: false
            previous = signature
            val settings = latest.virtualAperture to latest.focusPoint
            val outdated = settings != renderedSettings ||
                rendered?.let { hasMoved(it, signature) } != false
            if (outdated) result = null
            if (!still || !outdated) continue

            try {
                result = withContext(Dispatchers.Default) {
                    processor.applyHighQualityBokeh(
                        context = context,
                        photoId = null,
                        originalImage = frame,
                        focusX = settings.second?.first,
                        focusY = settings.second?.second,
                        aperture = settings.first,
                    )
                }
                rendered = signature
                renderedSettings = settings
                message = null
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                PLog.w("PortraitBokehPreview", "Gagal membuat pratinjau potret", error)
                message = "Pratinjau potret tidak tersedia"
            }
        }
    }

    Box(modifier) {
        result?.let { bitmap ->
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = "Pratinjau efek potret",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
        message?.let {
            Text(it, color = Color.White, fontSize = 12.sp, modifier = Modifier.align(Alignment.Center))
        }
    }
}

/** Ringkasan kecil kecerahan bingkai untuk mendeteksi gerakan. */
private fun motionSignature(frame: Bitmap): IntArray {
    val size = 24
    val small = Bitmap.createScaledBitmap(frame, size, size, true)
    val pixels = IntArray(size * size)
    small.getPixels(pixels, 0, size, 0, 0, size, size)
    return IntArray(pixels.size) { index ->
        val pixel = pixels[index]
        (((pixel shr 16) and 0xFF) + ((pixel shr 8) and 0xFF) + (pixel and 0xFF)) / 3
    }
}

private fun hasMoved(before: IntArray, after: IntArray): Boolean =
    before.indices.sumOf { abs(before[it] - after[it]) } > before.size * 7
