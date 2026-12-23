package com.hinnka.mycamera.ui.camera

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hinnka.mycamera.camera.CameraState
import com.hinnka.mycamera.ui.components.iosGlass
import com.hinnka.mycamera.video.VideoAspectRatio
import com.hinnka.mycamera.video.VideoFpsPreset
import com.hinnka.mycamera.viewmodel.CameraViewModel

/** Video settings that were active before cinematic mode. */
private var beforeCinematic: Pair<VideoFpsPreset, VideoAspectRatio>? = null

/** Cinematic look: 21:9 at 24 fps. Active state follows the real video settings. */
@Composable
fun CinematicChip(viewModel: CameraViewModel, state: CameraState, modifier: Modifier = Modifier) {
    val config = state.videoConfig
    val active = config.aspectRatio == VideoAspectRatio.RATIO_21_9 && config.fps == VideoFpsPreset.FPS_24
    val supports24 = VideoFpsPreset.FPS_24 in state.videoCapabilities.availableFps
    if (!supports24 || VideoAspectRatio.RATIO_21_9 !in state.videoCapabilities.availableAspectRatios) return
    Text(
        text = if (active) "Sinematik 21:9 · 24fps" else "Sinematik",
        color = if (active) Color(0xFFFFD60A) else Color.White,
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = modifier
            .iosGlass(CircleShape, Color.Black.copy(alpha = 0.25f))
            .clip(CircleShape)
            .clickable(enabled = !state.videoRecordingState.isRecording) {
                if (active) {
                    val (fps, ratio) = beforeCinematic ?: (VideoFpsPreset.FPS_30 to VideoAspectRatio.RATIO_16_9)
                    viewModel.setVideoFps(fps)
                    viewModel.setVideoAspectRatio(ratio)
                } else {
                    beforeCinematic = config.fps to config.aspectRatio
                    viewModel.setVideoFps(VideoFpsPreset.FPS_24)
                    viewModel.setVideoAspectRatio(VideoAspectRatio.RATIO_21_9)
                }
            }
            .padding(horizontal = 14.dp, vertical = 8.dp),
    )
}
