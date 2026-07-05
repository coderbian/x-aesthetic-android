package com.xaesthetic.app.presentation.camera.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.Photo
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
import com.xaesthetic.app.presentation.camera.ZoomLevel
import com.xaesthetic.app.presentation.design.XAestheticSpacing
import com.xaesthetic.app.presentation.design.cameraColors

@Composable
fun CameraBottomControls(
    state: CameraUiState,
    onEvent: (CameraUiEvent) -> Unit,
    onCapture: () -> Unit,
    modifier: Modifier = Modifier,
    captureEnabled: Boolean,
) {
    val colors = cameraColors

    Column(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(bottom = XAestheticSpacing.spaceMd),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(XAestheticSpacing.spaceLg),
    ) {
        ZoomSelector(
            selected = state.zoomLevel,
            onSelected = { onEvent(CameraUiEvent.ZoomSelected(it)) },
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = XAestheticSpacing.spaceXl),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, colors.divider, RoundedCornerShape(12.dp))
                    .clickable { onEvent(CameraUiEvent.GalleryClicked) },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Default.Photo,
                    contentDescription = "Gallery",
                    tint = colors.textSecondary,
                )
            }

            CameraCaptureButton(
                onClick = onCapture,
                enabled = captureEnabled,
            )

            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(colors.surfaceSoft)
                    .clickable { onEvent(CameraUiEvent.FlipCameraClicked) },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Default.Cameraswitch,
                    contentDescription = "Switch camera",
                    tint = colors.textPrimary,
                )
            }
        }

        ModeSelector(
            selected = state.cameraMode,
            onSelected = { onEvent(CameraUiEvent.ModeSelected(it)) },
        )
    }
}

@Composable
private fun ZoomSelector(
    selected: ZoomLevel,
    onSelected: (ZoomLevel) -> Unit,
) {
    val colors = cameraColors

    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(colors.surfaceSoft)
            .padding(horizontal = XAestheticSpacing.spaceLg, vertical = XAestheticSpacing.spaceSm),
        horizontalArrangement = Arrangement.spacedBy(XAestheticSpacing.spaceLg),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ZoomLevel.entries.forEach { level ->
            val isSelected = level == selected
            Text(
                text = level.label,
                color = if (isSelected) colors.active else colors.textSecondary,
                fontSize = if (isSelected) 14.sp else 12.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                modifier = Modifier.clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                ) { onSelected(level) },
            )
        }
    }
}

@Composable
private fun ModeSelector(
    selected: CameraMode,
    onSelected: (CameraMode) -> Unit,
) {
    val colors = cameraColors

    Row(
        horizontalArrangement = Arrangement.spacedBy(XAestheticSpacing.spaceXl),
        verticalAlignment = Alignment.CenterVertically,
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
                    text = mode.label.uppercase(),
                    color = if (isSelected) colors.active else colors.textSecondary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                )
                if (isSelected) {
                    Box(
                        modifier = Modifier
                            .padding(top = 4.dp)
                            .size(4.dp)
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
