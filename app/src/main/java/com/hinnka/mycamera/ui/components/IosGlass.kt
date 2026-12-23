package com.hinnka.mycamera.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

/** Lightweight iOS 26 style glass for small controls: body tint, top sheen and specular rim. */
fun Modifier.iosGlass(shape: Shape, base: Color): Modifier = this
    .background(base, shape)
    .background(
        Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.16f), Color.White.copy(alpha = 0.04f))),
        shape,
    )
    .border(3.dp, MirrorRimBrush, shape)

/** Alternating hard highlights and shade around the rim, like polished mirror edge. */
val MirrorRimBrush: Brush = Brush.sweepGradient(
    0.00f to Color(0xFF8A93A6),
    0.10f to Color.White,
    0.16f to Color(0xFF59606E),
    0.34f to Color(0xFFDDE8FF),
    0.40f to Color.White,
    0.48f to Color(0xFF6B7280),
    0.62f to Color.White,
    0.68f to Color(0xFF4B5261),
    0.86f to Color(0xFFFFF4E0),
    0.91f to Color.White,
    1.00f to Color(0xFF8A93A6),
)
