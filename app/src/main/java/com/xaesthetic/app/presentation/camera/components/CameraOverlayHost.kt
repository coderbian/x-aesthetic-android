package com.xaesthetic.app.presentation.camera.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.xaesthetic.app.presentation.camera.AspectRatio
import com.xaesthetic.app.presentation.camera.CameraOverlay
import com.xaesthetic.app.presentation.camera.CameraUiEvent
import com.xaesthetic.app.presentation.camera.CameraUiState
import com.xaesthetic.app.presentation.camera.CompositionGuide
import com.xaesthetic.app.presentation.camera.TimerMode

@Composable
fun CameraOverlayHost(
    state: CameraUiState,
    onEvent: (CameraUiEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxSize()) {
        if (state.activeOverlay != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.25f))
                    .clickable { onEvent(CameraUiEvent.OverlayDismissed) },
            )
        }

        when (state.activeOverlay) {
            CameraOverlay.RatioPicker -> {
                CameraRatioPickerBar(
                    selected = state.aspectRatio,
                    onSelected = { onEvent(CameraUiEvent.AspectRatioSelected(it)) },
                    modifier = Modifier.align(Alignment.TopCenter),
                )
            }
            CameraOverlay.TimerPicker -> {
                CameraTimerPickerBar(
                    selected = state.timerMode,
                    onSelected = { onEvent(CameraUiEvent.TimerModeSelected(it)) },
                    modifier = Modifier.align(Alignment.TopCenter),
                )
            }
            CameraOverlay.GridSelector -> {
                CameraGridSelectorDialog(
                    selected = state.compositionGuide,
                    onSelected = { onEvent(CameraUiEvent.CompositionGuideSelected(it)) },
                    onDismiss = { onEvent(CameraUiEvent.OverlayDismissed) },
                )
            }
            CameraOverlay.AiGuideSettings -> {
                CameraAiGuideSettingsDialog(
                    selected = state.aiCoachIntensity,
                    onSelected = { onEvent(CameraUiEvent.AiCoachIntensitySelected(it)) },
                    onDismiss = { onEvent(CameraUiEvent.OverlayDismissed) },
                )
            }
            CameraOverlay.CameraSettings -> {
                CameraSettingsPopup(
                    horizonEnabled = state.horizonEnabled,
                    compositionGuide = state.compositionGuide,
                    aiCoachIntensity = state.aiCoachIntensity,
                    onHorizonToggled = { onEvent(CameraUiEvent.HorizonToggled(it)) },
                    onGridTypeClicked = { onEvent(CameraUiEvent.TrayGridClicked) },
                    onAiIntensitySelected = { onEvent(CameraUiEvent.AiCoachIntensitySelected(it)) },
                    onDismiss = { onEvent(CameraUiEvent.OverlayDismissed) },
                )
            }
            null -> Unit
        }
    }
}

@Composable
fun CameraOptionBar(
    options: List<String>,
    selectedLabel: String,
    onSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val selectedIndex = options.indexOf(selectedLabel).coerceAtLeast(0)
    CameraFloatingBar(modifier = modifier) {
        CameraLabeledSegmentedControl(
            options = options,
            selectedIndex = selectedIndex,
            onSelected = onSelected,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
fun CameraRatioPickerBar(
    selected: AspectRatio,
    onSelected: (AspectRatio) -> Unit,
    modifier: Modifier = Modifier,
) {
    val options = AspectRatio.entries
    CameraFloatingBar(modifier = modifier) {
        CameraLabeledSegmentedControl(
            options = options.map { it.label },
            selectedIndex = options.indexOf(selected),
            onSelected = { index -> onSelected(options[index]) },
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Composable
fun CameraTimerPickerBar(
    selected: TimerMode,
    onSelected: (TimerMode) -> Unit,
    modifier: Modifier = Modifier,
) {
    val options = TimerMode.entries
    CameraFloatingBar(modifier = modifier) {
        CameraLabeledSegmentedControl(
            options = options.map { it.label },
            selectedIndex = options.indexOf(selected),
            onSelected = { index -> onSelected(options[index]) },
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
