package com.hinnka.mycamera.ui.camera

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hinnka.mycamera.ui.components.iosGlass
import com.hinnka.mycamera.viewmodel.CameraViewModel

private const val NIGHT_FRAME_COUNT = 12

/** Remembers the settings that night mode replaced so they can be restored. */
private object NightModeState {
    var previous by mutableStateOf<Pair<Boolean, Int>?>(null)
}

@Composable
fun NightModeChip(viewModel: CameraViewModel, modifier: Modifier = Modifier) {
    val previous = NightModeState.previous
    val enabled = previous != null
    val color = if (enabled) Color(0xFFFFD60A) else Color.White
    Text(
        text = if (enabled) "☾ Malam aktif" else "☾ Malam",
        color = color,
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = modifier
            .iosGlass(CircleShape, Color.Black.copy(alpha = 0.25f))
            .clip(CircleShape)
            .clickable {
                if (previous == null) {
                    val prefs = viewModel.userPreferences.value
                    NightModeState.previous = prefs.useJpgMax to prefs.jpgMultiFrameDenoiseFrameCount
                    viewModel.setJpgMultiFrameDenoiseFrameCount(NIGHT_FRAME_COUNT)
                    viewModel.setUseJpgMax(true)
                } else {
                    viewModel.setJpgMultiFrameDenoiseFrameCount(previous.second)
                    viewModel.setUseJpgMax(previous.first)
                    NightModeState.previous = null
                }
            }
            .padding(horizontal = 14.dp, vertical = 8.dp),
    )
}
