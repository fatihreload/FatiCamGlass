package com.hinnka.mycamera.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import com.hinnka.mycamera.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Animasi hanya diputar sekali setiap aplikasi dimulai dari awal.
private var launchAnimationShown = false

/** Ikon muncul membesar dengan lembut, lalu layar pembuka memudar ke kamera. */
@Composable
fun LaunchAnimation() {
    var visible by remember { mutableStateOf(!launchAnimationShown) }
    if (!visible) return

    val context = LocalContext.current
    val icon = remember {
        context.packageManager.getApplicationIcon(context.applicationInfo)
            .toBitmap(288, 288)
            .asImageBitmap()
    }
    val scale = remember { Animatable(0.6f) }
    val content = remember { Animatable(0f) }
    val cover = remember { Animatable(1f) }

    LaunchedEffect(Unit) {
        launchAnimationShown = true
        launch {
            scale.animateTo(1f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessLow))
        }
        content.animateTo(1f, tween(450))
        delay(550)
        cover.animateTo(0f, tween(350, easing = FastOutSlowInEasing))
        visible = false
    }

    Box(
        Modifier
            .fillMaxSize()
            .graphicsLayer { alpha = cover.value }
            .background(Color.Black),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.graphicsLayer {
                alpha = content.value
                scaleX = scale.value
                scaleY = scale.value
            },
        ) {
            Image(bitmap = icon, contentDescription = null, modifier = Modifier.size(104.dp))
            Text(
                text = stringResource(R.string.app_name),
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(top = 16.dp),
            )
        }
    }
}
