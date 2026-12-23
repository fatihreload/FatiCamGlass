package com.hinnka.mycamera.ui.camera

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.hinnka.mycamera.viewmodel.CameraViewModel

private const val NIGHT_FRAME_COUNT = 12

/** Night mode: raises multi-frame denoise and restores the old settings when turned off. */
internal object NightMode {
    private var previous by mutableStateOf<Pair<Boolean, Int>?>(null)
    val enabled: Boolean get() = previous != null

    fun toggle(viewModel: CameraViewModel) {
        val saved = previous
        if (saved == null) {
            val prefs = viewModel.userPreferences.value
            previous = prefs.useJpgMax to prefs.jpgMultiFrameDenoiseFrameCount
            viewModel.setJpgMultiFrameDenoiseFrameCount(NIGHT_FRAME_COUNT)
            viewModel.setUseJpgMax(true)
        } else {
            viewModel.setJpgMultiFrameDenoiseFrameCount(saved.second)
            viewModel.setUseJpgMax(saved.first)
            previous = null
        }
    }
}
