package com.hinnka.mycamera.ui.camera

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hinnka.mycamera.ui.components.iosGlass
import com.hinnka.mycamera.video.TimeLapse
import com.hinnka.mycamera.video.VideoFpsPreset

@Composable
fun TimeLapseSelector(
    isRecording: Boolean,
    slowMotionFps: VideoFpsPreset?,
    currentFps: VideoFpsPreset,
    onFpsChange: (VideoFpsPreset) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier
            .iosGlass(CircleShape, Color.Black.copy(alpha = 0.25f))
            .clip(CircleShape)
            .horizontalScroll(rememberScrollState())
            .padding(3.dp)
    ) {
        val speeds = if (slowMotionFps == null) TimeLapse.speeds else listOf(TimeLapse.SLOW_MOTION) + TimeLapse.speeds
        speeds.forEach { speed ->
            val isSlow = speed == TimeLapse.SLOW_MOTION
            // Slow motion only counts while the high frame rate is still set.
            val selected = speed == TimeLapse.speed && (!isSlow || currentFps.fps >= 50)
            Text(
                text = when {
                    isSlow -> "Lambat 2×"
                    speed == 1 -> "Normal"
                    else -> "${speed}×"
                },
                color = if (selected) Color(0xFFFFD60A) else Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(if (selected) Color.White.copy(alpha = 0.18f) else Color.Transparent)
                    // Speed is fixed once recording starts.
                    .clickable(enabled = !isRecording) {
                        if (isSlow && slowMotionFps != null) onFpsChange(slowMotionFps)
                        TimeLapse.speed = speed
                    }
                    .padding(horizontal = 10.dp, vertical = 8.dp),
            )
        }
    }
}
