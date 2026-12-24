package com.hinnka.mycamera.ui.camera

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import com.hinnka.mycamera.camera.RawPreviewStream
import com.hinnka.mycamera.ui.components.RawLightAdjustmentSliders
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

    BoxWithConstraints(Modifier.fillMaxSize()) {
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
                    .fillMaxWidth()
                    .heightIn(max = maxHeight * 0.45f)
                    .background(
                        Color.Black.copy(alpha = 0.45f),
                        RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                    )
                    // Cegah sentuhan di panel tembus ke pratinjau.
                    .pointerInput(Unit) { detectTapGestures { } }
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                RawLightControls(rawEnabled = rawEnabled, onClose = { open = false })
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
private fun RawLightControls(rawEnabled: Boolean, onClose: () -> Unit) {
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

    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(stringResource(R.string.recipe_tab_light), color = Color.White)
        OverlayButton(text = stringResource(R.string.close), onClick = onClose)
    }

    if (!rawEnabled) {
        Text("Aktifkan mode RAW agar pengaturan Cahaya berlaku.", color = Color.White)
        return
    }

    Column(Modifier.verticalScroll(rememberScrollState())) {
        if (repository.current.rawPreviewStream != RawPreviewStream.RAW) {
            Text(
                "Jika perubahan selain eksposur tidak terlihat, pilih Aliran pratinjau: RAW di pengaturan.",
                color = Color.White.copy(alpha = 0.7f),
            )
        }
        RawLightAdjustmentSliders(
            rawExposureCompensation = values.exposure,
            rawHighlightsAdjustment = values.highlights,
            rawShadowsAdjustment = values.shadows,
            rawBlackPointCorrection = values.blacks,
            rawWhitePointCorrection = values.whites,
            onRawExposureCompensationChange = { values = values.copy(exposure = it) },
            onRawHighlightsAdjustmentChange = { values = values.copy(highlights = it) },
            onRawShadowsAdjustmentChange = { values = values.copy(shadows = it) },
            onRawBlackPointCorrectionChange = { values = values.copy(blacks = it) },
            onRawWhitePointCorrectionChange = { values = values.copy(whites = it) },
            onAdjustmentStart = {},
            onAdjustmentEnd = { save(values) },
        )
    }
}
