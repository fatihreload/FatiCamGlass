package com.hinnka.mycamera.model

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** XPAN black and white choice. It never changes the stored LUT recipe. */
object XpanOptions {
    var blackAndWhite by mutableStateOf(false)
}

fun ColorRecipeParams.forXpan(isXpan: Boolean): ColorRecipeParams =
    if (isXpan && XpanOptions.blackAndWhite) copy(saturation = 0f) else this
