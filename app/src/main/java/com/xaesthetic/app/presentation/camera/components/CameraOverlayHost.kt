package com.xaesthetic.app.presentation.camera.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.xaesthetic.app.presentation.camera.CameraOverlay
import com.xaesthetic.app.presentation.camera.CameraUiEvent
import com.xaesthetic.app.presentation.camera.CameraUiState

@Composable
fun CameraOverlayHost(
    state: CameraUiState,
    onEvent: (CameraUiEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxSize()) {
        when (state.activeOverlay) {
            CameraOverlay.GridSelector -> {
                CameraGridSelectorDialog(
                    selected = state.compositionGuide,
                    onSelected = { onEvent(CameraUiEvent.CompositionGuideSelected(it)) },
                    onDismiss = { onEvent(CameraUiEvent.OverlayDismissed) },
                )
            }
            CameraOverlay.CameraSettings -> {
                CameraSettingsPopup(
                    horizonEnabled = state.horizonEnabled,
                    onHorizonToggled = { onEvent(CameraUiEvent.HorizonToggled(it)) },
                    onDismiss = { onEvent(CameraUiEvent.OverlayDismissed) },
                )
            }
            CameraOverlay.StyleSelector -> {
                CameraStyleSelectorDialog(
                    selected = state.captureStyle,
                    onSelected = { onEvent(CameraUiEvent.CaptureStyleSelected(it)) },
                    onDismiss = { onEvent(CameraUiEvent.OverlayDismissed) },
                )
            }
            CameraOverlay.RatioPicker,
            CameraOverlay.TimerPicker,
            null -> Unit
        }
    }
}
