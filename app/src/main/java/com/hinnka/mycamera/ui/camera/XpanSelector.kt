package com.hinnka.mycamera.ui.camera

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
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
import com.hinnka.mycamera.model.XpanOptions
import com.hinnka.mycamera.ui.components.iosGlass
import kotlin.math.abs

@Composable
fun XpanSelector(mainFocal: Float, zoom: Float, onZoom: (Float) -> Unit, modifier: Modifier = Modifier) {
    Row(modifier.iosGlass(CircleShape, Color.Black.copy(alpha = 0.25f)).padding(3.dp)) {
        XpanChip("B&W", XpanOptions.blackAndWhite) { XpanOptions.blackAndWhite = true }
        XpanChip("Warna", !XpanOptions.blackAndWhite) { XpanOptions.blackAndWhite = false }
        if (mainFocal > 0f) {
            listOf(30, 45, 90).forEach { focal ->
                val target = focal / mainFocal
                XpanChip("${focal}mm", abs(zoom - target) < 0.03f) { onZoom(target) }
            }
        }
    }
}

@Composable
private fun XpanChip(text: String, selected: Boolean, onClick: () -> Unit) {
    Text(
        text = text,
        color = if (selected) Color(0xFFFFD60A) else Color.White,
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier
            .clip(CircleShape)
            .background(if (selected) Color.White.copy(alpha = 0.18f) else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp),
    )
}
