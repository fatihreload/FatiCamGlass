package com.hinnka.mycamera.ui.camera

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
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

/**
 * Simulasi hasil mode potret: bingkai pratinjau berukuran kecil diproses berulang dengan
 * pemroses blur yang sama dengan foto akhir. Ketuk untuk memperbesar atau memperkecil.
 */
@Composable
fun PortraitBokehPreview(viewModel: CameraViewModel, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val state by viewModel.state.collectAsState()
    val latest by rememberUpdatedState(state)
    var result by remember { mutableStateOf<Bitmap?>(null) }
    var large by rememberSaveable { mutableStateOf(false) }
    var message by remember { mutableStateOf("Menyiapkan efek potret…") }

    LaunchedEffect(viewModel) {
        if (!DepthModelManager.isInstalled(context)) {
            message = "Unduh dulu model kedalaman di Pengaturan"
            return@LaunchedEffect
        }
        val processor = ContentRepository.getInstance(context).depthBokehProcessor
        while (true) {
            val view = viewModel.glSurfaceView
            // Jangan berebut prosesor saat foto sedang diambil.
            if (view != null && !latest.isCapturing) {
                val frame = withTimeoutOrNull(2_000) {
                    suspendCancellableCoroutine<Bitmap> { continuation ->
                        view.capturePreviewFrame(512) { bitmap ->
                            if (continuation.isActive) continuation.resume(bitmap)
                        }
                    }
                }
                if (frame != null) {
                    try {
                        result = withContext(Dispatchers.Default) {
                            processor.applyHighQualityBokeh(
                                context = context,
                                photoId = null,
                                originalImage = frame,
                                focusX = latest.focusPoint?.first,
                                focusY = latest.focusPoint?.second,
                                aperture = latest.virtualAperture,
                            )
                        }
                    } catch (cancelled: CancellationException) {
                        throw cancelled
                    } catch (error: Exception) {
                        PLog.w("PortraitBokehPreview", "Gagal membuat pratinjau potret", error)
                        message = "Pratinjau potret tidak tersedia"
                        result = null
                    }
                }
            }
            delay(250)
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth(if (large) 0.8f else 0.36f)
            .clip(RoundedCornerShape(12.dp))
            .background(Color.Black.copy(alpha = 0.55f))
            .clickable { large = !large }
            .padding(4.dp)
    ) {
        val bitmap = result
        if (bitmap != null) {
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = "Pratinjau efek potret",
                contentScale = ContentScale.FillWidth,
                modifier = Modifier.fillMaxWidth(),
            )
            Text("Pratinjau potret", color = Color.White, fontSize = 11.sp)
        } else {
            Text(message, color = Color.White, fontSize = 11.sp)
        }
    }
}
