package com.xaesthetic.app.presentation.camera.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xaesthetic.app.presentation.camera.CameraMode
import com.xaesthetic.app.presentation.camera.CameraUiEvent
import com.xaesthetic.app.presentation.camera.CameraUiState
import com.xaesthetic.app.presentation.design.XAestheticSpacing
import com.xaesthetic.app.presentation.design.cameraColors

@Composable
fun CameraBottomControls(
    state: CameraUiState,
    onEvent: (CameraUiEvent) -> Unit,
    onCapture: () -> Unit,
    modifier: Modifier = Modifier,
    captureEnabled: Boolean,
    onModeSelectorPositioned: (Float) -> Unit = {},
) {
    val colors = cameraColors
    val controlsEnabled = captureEnabled && state.countdownRemaining == null
    val switchCameraEnabled = when (state.lensFacing) {
        com.xaesthetic.app.domain.CameraLensFacing.Back -> state.cameraCapabilities.frontCameraSupported
        com.xaesthetic.app.domain.CameraLensFacing.Front -> state.cameraCapabilities.backCameraSupported
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(bottom = XAestheticSpacing.spaceSm),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(XAestheticSpacing.spaceSm),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = XAestheticSpacing.spaceXl),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(
                        onClick = { onEvent(CameraUiEvent.GalleryClicked) },
                    ),
            ) {
                CameraGalleryThumbnail(photoPath = state.lastCapturedPhotoPath)
            }

            CameraCaptureButton(
                onClick = onCapture,
                enabled = controlsEnabled || state.countdownRemaining != null,
            )

            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(
                        if (switchCameraEnabled) colors.surfaceSoft else colors.surfaceSoft.copy(alpha = 0.45f),
                    )
                    .clickable(enabled = switchCameraEnabled) { onEvent(CameraUiEvent.FlipCameraClicked) },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Default.Cameraswitch,
                    contentDescription = "Switch camera",
                    tint = if (switchCameraEnabled) colors.textPrimary else colors.textDisabled,
                    modifier = Modifier.size(24.dp),
                )
            }
        }

        ModeSelector(
            selected = state.cameraMode,
            onSelected = { onEvent(CameraUiEvent.ModeSelected(it)) },
            onPositioned = onModeSelectorPositioned,
        )
    }
}

@Composable
private fun ModeSelector(
    selected: CameraMode,
    onSelected: (CameraMode) -> Unit,
    onPositioned: (Float) -> Unit = {},
) {
    val colors = cameraColors

    Row(
        horizontalArrangement = Arrangement.spacedBy(XAestheticSpacing.spaceLg),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .padding(top = 2.dp, bottom = 4.dp)
            .onGloballyPositioned { onPositioned(it.positionInWindow().y) },
    ) {
        CameraMode.entries.forEach { mode ->
            val isSelected = mode == selected
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                ) { onSelected(mode) },
            ) {
                Text(
                    text = mode.label,
                    color = if (isSelected) colors.active else colors.textSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                )
                if (isSelected) {
                    Box(
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(3.dp)
                            .clip(CircleShape)
                            .background(colors.active),
                    )
                }
            }
        }
    }
}

@Composable
fun CameraCaptureButton(
    onClick: () -> Unit,
    enabled: Boolean,
    modifier: Modifier = Modifier,
) {
    val colors = cameraColors

    Box(
        modifier = modifier
            .size(80.dp)
            .clip(CircleShape)
            .border(4.dp, colors.textPrimary.copy(alpha = 0.25f), CircleShape)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(if (enabled) colors.textPrimary else colors.textDisabled),
        )
    }
}
