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

@Composable
fun TimeLapseSelector(isRecording: Boolean, modifier: Modifier = Modifier) {
    Row(
        modifier
            .iosGlass(CircleShape, Color.Black.copy(alpha = 0.25f))
            .clip(CircleShape)
            .horizontalScroll(rememberScrollState())
            .padding(3.dp)
    ) {
        TimeLapse.speeds.forEach { speed ->
            val selected = speed == TimeLapse.speed
            Text(
                text = if (speed == 1) "Normal" else "${speed}×",
                color = if (selected) Color(0xFFFFD60A) else Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(if (selected) Color.White.copy(alpha = 0.18f) else Color.Transparent)
                    // Speed is fixed once recording starts.
                    .clickable(enabled = !isRecording) { TimeLapse.speed = speed }
                    .padding(horizontal = 10.dp, vertical = 8.dp),
            )
        }
    }
}
