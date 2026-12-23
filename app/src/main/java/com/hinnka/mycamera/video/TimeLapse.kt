package com.hinnka.mycamera.video

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue

/** Selected time-lapse speed. 1 means a normal recording. */
object TimeLapse {
    val speeds = listOf(1, 2, 5, 10, 15, 30, 60)
    /** Half-speed slow motion: 50/60 fps frames played back over twice the time. */
    const val SLOW_MOTION = -2
    var speed by mutableIntStateOf(1)
}
