package com.hinnka.mycamera.ui.camera

import android.widget.Toast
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hinnka.mycamera.ml.DepthModelManager
import com.hinnka.mycamera.ui.components.iosGlass
import com.hinnka.mycamera.viewmodel.CameraViewModel
import kotlin.math.abs

/** Portrait switch built on the app's virtual aperture (background blur added to the photo). */
@Composable
fun PortraitSelector(viewModel: CameraViewModel, enabled: Boolean, aperture: Float, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    Row(modifier.iosGlass(CircleShape, Color.Black.copy(alpha = 0.25f)).padding(3.dp)) {
        PortraitChip("Potret", enabled) {
            when {
                enabled -> viewModel.setDefaultVirtualAperture(0f)
                DepthModelManager.isInstalled(context) -> viewModel.setDefaultVirtualAperture(2f)
                else -> Toast.makeText(
                    context,
                    "Unduh dulu model kedalaman: Pengaturan > Virtual Aperture",
                    Toast.LENGTH_LONG,
                ).show()
            }
        }
        if (enabled) {
            listOf(1.4f, 2f, 2.8f, 4f).forEach { value ->
                PortraitChip("f/${value.toString().removeSuffix(".0")}", abs(aperture - value) < 0.05f) {
                    viewModel.setDefaultVirtualAperture(value)
                }
            }
        }
    }
}

@Composable
private fun PortraitChip(text: String, selected: Boolean, onClick: () -> Unit) {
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
