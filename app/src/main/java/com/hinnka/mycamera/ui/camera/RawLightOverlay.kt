package com.hinnka.mycamera.ui.camera

import androidx.activity.compose.BackHandler
import androidx.compose.ui.unit.sp
import androidx.compose.material3.Slider
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.hinnka.mycamera.R
import com.hinnka.mycamera.raw.MeteringSystem
import com.hinnka.mycamera.ui.prefs.rememberUserPreferencesRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.drop

private data class RawLight(
    val exposure: Float,
    val highlights: Float,
    val shadows: Float,
    val blacks: Float,
    val whites: Float,
)

/** Tombol "Cahaya" beserta panel slidernya, tanpa menutupi seluruh pratinjau. */
@Composable
fun RawLightOverlay(rawEnabled: Boolean) {
    var open by rememberSaveable { mutableStateOf(false) }

    // Tanpa mode RAW pengaturan ini tidak berpengaruh, jadi tidak perlu ditampilkan.
    if (!rawEnabled) return

    Box(Modifier.fillMaxSize()) {
        if (!open) {
            OverlayButton(
                text = stringResource(R.string.recipe_tab_light),
                onClick = { open = true },
                modifier = Modifier.align(Alignment.CenterEnd).padding(end = 8.dp),
            )
        } else {
            BackHandler { open = false }
            Column(
                Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    // Di atas tombol rana, supaya tetap bisa memotret sambil mengatur.
                    .padding(start = 12.dp, end = 12.dp, bottom = 200.dp)
                    .fillMaxWidth()
                    .background(Color.Black.copy(alpha = 0.55f), RoundedCornerShape(16.dp))
                    .pointerInput(Unit) { detectTapGestures { } }
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            ) {
                RawLightControls(onClose = { open = false })
            }
        }
    }
}

@Composable
private fun OverlayButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    TextButton(
        onClick = onClick,
        modifier = modifier,
        colors = ButtonDefaults.textButtonColors(
            containerColor = Color.Black.copy(alpha = 0.45f),
            contentColor = Color.White,
        ),
    ) {
        Text(text)
    }
}

@Composable
private fun RawLightControls(onClose: () -> Unit) {
    val repository = rememberUserPreferencesRepository()
    var values by remember {
        val prefs = repository.current
        mutableStateOf(
            RawLight(
                exposure = prefs.rawExposureCompensation,
                highlights = prefs.rawHighlightsAdjustment,
                shadows = prefs.rawShadowsAdjustment,
                blacks = prefs.rawBlackPointCorrection,
                whites = prefs.rawWhitePointCorrection,
            )
        )
    }

    fun save(light: RawLight) = repository.updateAsync {
        rawExposureCompensation = light.exposure
        rawHighlightsAdjustment = light.highlights
        rawShadowsAdjustment = light.shadows
        rawBlackPointCorrection = light.blacks
        rawWhitePointCorrection = light.whites
    }

    // Simpan selagi slider digeser (dibatasi) agar pratinjau ikut berubah.
    LaunchedEffect(Unit) {
        snapshotFlow { values }.drop(1).conflate().collect { light ->
            repository.update {
                rawExposureCompensation = light.exposure
                rawHighlightsAdjustment = light.highlights
                rawShadowsAdjustment = light.shadows
                rawBlackPointCorrection = light.blacks
                rawWhitePointCorrection = light.whites
            }
            delay(80)
        }
    }

    var selected by rememberSaveable { mutableStateOf(0) }
    val labels = listOf(
        R.string.settings_raw_exposure_compensation,
        R.string.settings_raw_highlights_adjustment,
        R.string.settings_raw_shadows_adjustment,
        R.string.settings_raw_blacks_adjustment,
        R.string.settings_raw_whites_adjustment,
    )
    val current = listOf(
        values.exposure, values.highlights, values.shadows, values.blacks, values.whites
    )[selected]

    fun change(value: Float) {
        values = when (selected) {
            0 -> values.copy(exposure = value)
            1 -> values.copy(highlights = value)
            2 -> values.copy(shadows = value)
            3 -> values.copy(blacks = value)
            else -> values.copy(whites = value)
        }
    }

    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Row(Modifier.weight(1f).horizontalScroll(rememberScrollState())) {
            labels.forEachIndexed { index, label ->
                Text(
                    text = stringResource(label),
                    color = if (index == selected) Color(0xFFFFD60A) else Color.White,
                    fontSize = 12.sp,
                    modifier = Modifier.clickable { selected = index }.padding(8.dp),
                )
            }
        }
        Text(
            text = "✕",
            color = Color.White,
            modifier = Modifier.clickable(onClick = onClose).padding(8.dp),
        )
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Slider(
            value = current,
            onValueChange = ::change,
            onValueChangeFinished = { save(values) },
            valueRange = if (selected == 0) {
                MeteringSystem.RAW_EXPOSURE_MIN_EV..MeteringSystem.RAW_EXPOSURE_MAX_EV
            } else {
                -1f..1f
            },
            modifier = Modifier.weight(1f),
        )
        // Ketuk angka untuk kembali ke 0.
        Text(
            text = String.format("%.2f", current),
            color = Color.White,
            fontSize = 12.sp,
            modifier = Modifier
                .clickable { change(0f); save(values) }
                .padding(start = 8.dp, top = 8.dp, bottom = 8.dp),
        )
    }
}
