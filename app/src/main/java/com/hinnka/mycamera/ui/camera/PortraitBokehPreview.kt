package com.hinnka.mycamera.ui.camera

import android.graphics.Bitmap
import android.os.SystemClock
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

// Disimpan di luar komposisi agar blur tidak hilang bila tampilan dibuat ulang sesaat.
private var lastBlur: Bitmap? = null
private var lastBlurAt = 0L

/**
 * Menampilkan hasil mode potret di layar pratinjau utama. Gambar blur selalu tampil dan
 * diganti di tempat setiap kali hasil baru selesai, tanpa kembali ke gambar tajam.
 */
@Composable
fun PortraitBokehPreview(viewModel: CameraViewModel, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val state by viewModel.state.collectAsState()
    val latest by rememberUpdatedState(state)
    var result by remember {
        mutableStateOf(lastBlur.takeIf { SystemClock.elapsedRealtime() - lastBlurAt < 3_000 })
    }
    var message by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(viewModel) {
        if (!DepthModelManager.isInstalled(context)) {
            message = "Unduh dulu model kedalaman"
            return@LaunchedEffect
        }
        val processor = ContentRepository.getInstance(context).depthBokehProcessor
        while (true) {
            delay(100)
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
            val focus = latest.focusPoint

            try {
                result = withContext(Dispatchers.Default) {
                    processor.applyHighQualityBokeh(
                        context = context,
                        photoId = null,
                        originalImage = frame,
                        focusX = focus?.first,
                        focusY = focus?.second,
                        aperture = latest.virtualAperture,
                    )
                }
                lastBlur = result
                lastBlurAt = SystemClock.elapsedRealtime()
                message = null
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                PLog.w("PortraitBokehPreview", "Gagal membuat pratinjau potret", error)
                delay(1_000)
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
